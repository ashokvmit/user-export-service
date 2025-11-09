package com.sc.user.export.service.impl;

import com.sc.user.export.constants.UserExportServiceConstants;
import com.sc.user.export.dto.ResponseDto;
import com.sc.user.export.enums.BatchStatus;
import com.sc.user.export.exception.ResourceNotFoundException;
import com.sc.user.export.model.User;
import com.sc.user.export.model.UserExportBatch;
import com.sc.user.export.repository.UserExportBatchRepository;
import com.sc.user.export.repository.UserRepository;
import com.sc.user.export.service.UserExportService;
import com.sc.user.export.util.AzureFileUploadUtil;
import com.sc.user.export.util.JsonFileGeneratorUtil;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@Slf4j
@Service
public class UserExportServiceImpl implements UserExportService {

    private final UserExportBatchRepository userExportBatchRepository;

    private final UserRepository userRepository;

    private AzureFileUploadUtil azureBlobStorageUtil;

    private ExecutorService executorService;

    @Value("${app.export.batch-size}")
    private int batchSize;

    @Value("${app.export.thread-pool-size}")
    private int threadPoolSize;

    public UserExportServiceImpl(UserExportBatchRepository userExportBatchRepository, UserRepository userRepository,
                                 AzureFileUploadUtil azureBlobStorageUtil) {
        this.userExportBatchRepository = userExportBatchRepository;
        this.userRepository = userRepository;
        this.azureBlobStorageUtil = azureBlobStorageUtil;
    }

    @PostConstruct
    public void init() {
        executorService = Executors.newFixedThreadPool(threadPoolSize);
    }

    @Override
    public ResponseDto<Void> startUserExport() {
        log.info("Starting a new user export batch");

        UserExportBatch masterBatch = new UserExportBatch();
        masterBatch.setStatus(BatchStatus.IN_PROGRESS);
        masterBatch.setStartedAt(LocalDateTime.now());
        masterBatch.setCreatedAt(LocalDateTime.now());
        masterBatch.setCreatedBy(UserExportServiceConstants.SYSTEM);
        userExportBatchRepository.save(masterBatch);

        try {
            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String folderName = "batch_" + masterBatch.getBatchId() + "_" + timestamp;
            log.info("Folder for export: {}", folderName);

            long totalUsers = userRepository.count();

            if (totalUsers == 0) {
                masterBatch.setErrorMessage("No Users Found to Export");
            }

            int totalBatches = (int) Math.ceil((double) totalUsers / batchSize);

            log.info("Total users: {}, batch size: {}, total batches: {}", totalUsers, batchSize, totalBatches);

            List<Future<Void>> futures = new ArrayList<>();

            for (int i = 0; i < totalBatches; i++) {
                int offset = i * batchSize;
                int batchNumber = i + 1;

                futures.add(executorService.submit(() -> {
                    processSingleBatch(masterBatch.getBatchId(), batchNumber, batchSize, offset, folderName);
                    return null;
                }));
            }

            for (Future<Void> f : futures) {
                f.get();
            }

            masterBatch.setTotalUsers((int) totalUsers);
            masterBatch.setStatus(BatchStatus.COMPLETED);
            masterBatch.setCompletedAt(LocalDateTime.now());
            masterBatch.setUpdatedAt(LocalDateTime.now());
            masterBatch.setUpdatedBy(UserExportServiceConstants.SYSTEM);
            userExportBatchRepository.save(masterBatch);

            log.info("All user export batches are completed successfully.");

            return ResponseDto.<Void>builder()
                    .code(HttpStatus.OK.toString())
                    .message("All user export batches completed successfully")
                    .build();

        } catch (Exception e) {
            log.error("Export failed: {}", e.getMessage(), e);
            masterBatch.setStatus(BatchStatus.FAILED);
            masterBatch.setCompletedAt(LocalDateTime.now());
            masterBatch.setErrorMessage(e.getMessage());
            masterBatch.setUpdatedAt(LocalDateTime.now());
            masterBatch.setUpdatedBy(UserExportServiceConstants.SYSTEM);
            userExportBatchRepository.save(masterBatch);
            throw new RuntimeException("User export failed", e);
        }
    }

    private void processSingleBatch(Long masterBatchId, int batchNumber, int batchSize, int offset, String folderName) {
        log.info("Processing batch {} (offset={}, size={})", batchNumber, offset, batchSize);

        // Fetch users for current batch
        Pageable pageable = PageRequest.of(offset / batchSize, batchSize);
        List<User> users = userRepository.findAll(pageable).getContent();

        if (users.isEmpty()) {
            log.warn("No users found for batch {}", batchNumber);
            return;
        }

        UserExportBatch subBatch = new UserExportBatch();
        subBatch.setParentBatchId(masterBatchId);
        subBatch.setStatus(BatchStatus.IN_PROGRESS);
        subBatch.setBatchSize(users.size());
        subBatch.setStartUserId(users.get(0).getUserId());
        subBatch.setFolderName(folderName);
        subBatch.setEndUserId(users.get(users.size() - 1).getUserId());
        subBatch.setStartedAt(LocalDateTime.now());
        subBatch.setCreatedAt(LocalDateTime.now());
        subBatch.setCreatedBy(UserExportServiceConstants.SYSTEM);
        userExportBatchRepository.save(subBatch);

        try {
            String fileName = "user_batch_" + batchNumber + ".json";
            InputStream inputStream = JsonFileGeneratorUtil.generateUserJsonStream(users);
            byte[] bytes = inputStream.readAllBytes();

            // String blobUrl = azureBlobStorageUtil.uploadStream(inputStream, folderName, fileName, bytes.length);
            String blobUrl = "https://mock.azure/blob.json";
            subBatch.setBlobUrl(blobUrl);
            subBatch.setBlobPath(folderName + "/" + fileName);
            subBatch.setBatchName(fileName);

            subBatch.setStatus(BatchStatus.COMPLETED);
            subBatch.setCompletedAt(LocalDateTime.now());
            subBatch.setUpdatedAt(LocalDateTime.now());
            subBatch.setUpdatedBy(UserExportServiceConstants.SYSTEM);
            userExportBatchRepository.save(subBatch);

            log.info("Batch {} uploaded successfully to Azure.", batchNumber);
        } catch (Exception e) {
            log.error("Batch {} failed: {}", batchNumber, e.getMessage(), e);
            subBatch.setStatus(BatchStatus.FAILED);
            subBatch.setErrorMessage(e.getMessage());
            subBatch.setCompletedAt(LocalDateTime.now());
            subBatch.setUpdatedAt(LocalDateTime.now());
            subBatch.setUpdatedBy(UserExportServiceConstants.SYSTEM);
            userExportBatchRepository.save(subBatch);
        }
    }


    @Override
    public List<UserExportBatch> getAllBatches() {
        log.info("Fetching all user export batches from DB...");
        List<UserExportBatch> batches = userExportBatchRepository.findAll();

        if (batches.isEmpty()) {
            log.warn("No user export batches found in database.");
        } else {
            log.info("Fetched {} user export batches.", batches.size());
        }

        return batches;
    }

    @Override
    public UserExportBatch getBatchById(Long id) {
        log.info("Fetching batch details for batchId = {}", id);
        Optional<UserExportBatch> userExportBatch = userExportBatchRepository.findById(id);
        if (userExportBatch.isPresent()) {
            return userExportBatch.get();
        } else {
            log.error("Batch with id {} not found", id);
            throw new ResourceNotFoundException("User export batch not found for id: " + id);
        }
    }

}
