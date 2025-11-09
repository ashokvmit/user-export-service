package com.sc.user.export.service;

import com.sc.user.export.dto.ResponseDto;
import com.sc.user.export.enums.BatchStatus;
import com.sc.user.export.exception.ResourceNotFoundException;
import com.sc.user.export.model.User;
import com.sc.user.export.model.UserExportBatch;
import com.sc.user.export.repository.UserExportBatchRepository;
import com.sc.user.export.repository.UserRepository;
import com.sc.user.export.service.impl.UserExportServiceImpl;
import com.sc.user.export.util.AzureFileUploadUtil;
import com.sc.user.export.util.JsonFileGeneratorUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class UserExportServiceImplTest {

    @Mock
    private UserExportBatchRepository batchRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AzureFileUploadUtil azureBlobStorageUtil;

    @InjectMocks
    private UserExportServiceImpl userExportService;

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        userExportService = new UserExportServiceImpl(batchRepository, userRepository, azureBlobStorageUtil);

        ReflectionTestUtils.setField(userExportService, "batchSize", 2);
        ReflectionTestUtils.setField(userExportService, "threadPoolSize", 2);
        userExportService.init();

        user1 = new User();
        user1.setUserId(1L);
        user2 = new User();
        user2.setUserId(2L);
    }

    /**
     * startUserExport() with multiple batches
     */
    @Test
    void testStartUserExport_Success() {
        when(batchRepository.save(any(UserExportBatch.class)))
                .thenAnswer(invocation -> {
                    UserExportBatch b = invocation.getArgument(0);
                    if (b.getBatchId() == null) b.setBatchId(1L);
                    return b;
                });

        when(userRepository.count()).thenReturn(4L);
        when(userRepository.findAll(any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(user1, user2)));

        try (MockedStatic<JsonFileGeneratorUtil> mockJson = mockStatic(JsonFileGeneratorUtil.class)) {
            mockJson.when(() -> JsonFileGeneratorUtil.generateUserJsonStream(anyList()))
                    .thenReturn(new ByteArrayInputStream("{}".getBytes()));

            when(azureBlobStorageUtil.uploadStream(any(InputStream.class), anyString(), anyString(), anyLong()))
                    .thenReturn("https://mock.azure/blob.json");

            ResponseDto<Void> response = userExportService.startUserExport();

            assertNotNull(response);
            assertEquals(HttpStatus.OK.toString(), response.getCode());
            assertEquals("All user export batches completed successfully", response.getMessage());
            verify(batchRepository, atLeastOnce()).save(any(UserExportBatch.class));
        }
    }

    /**
     * startUserExport() failure scenario
     */
    @Test
    void testStartUserExport_Failure() {
        when(batchRepository.save(any(UserExportBatch.class)))
                .thenAnswer(invocation -> {
                    UserExportBatch b = invocation.getArgument(0);
                    b.setBatchId(1L);
                    return b;
                });

        when(userRepository.count()).thenThrow(new RuntimeException("DB Error"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> userExportService.startUserExport());
        assertTrue(ex.getMessage().contains("User export failed"));
        verify(batchRepository, atLeastOnce()).save(any(UserExportBatch.class));
    }

    /**
     * getAllBatches() returns data
     */
    @Test
    void testGetAllBatches_Success() {
        List<UserExportBatch> mockList = List.of(
                UserExportBatch.builder().batchId(1L).status(BatchStatus.COMPLETED).build()
        );

        when(batchRepository.findAll()).thenReturn(mockList);

        List<UserExportBatch> result = userExportService.getAllBatches();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(BatchStatus.COMPLETED, result.get(0).getStatus());
        verify(batchRepository, times(1)).findAll();
    }

    /**
     * getAllBatches() returns empty list
     */
    @Test
    void testGetAllBatches_Empty() {
        when(batchRepository.findAll()).thenReturn(Collections.emptyList());

        List<UserExportBatch> result = userExportService.getAllBatches();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(batchRepository, times(1)).findAll();
    }

    /**
     * getBatchById() found and not found
     */
    @Test
    void testGetBatchById_Success() {
        UserExportBatch batch = UserExportBatch.builder()
                .batchId(10L)
                .status(BatchStatus.COMPLETED)
                .build();

        when(batchRepository.findById(10L)).thenReturn(Optional.of(batch));

        UserExportBatch result = userExportService.getBatchById(10L);

        assertNotNull(result);
        assertEquals(10L, result.getBatchId());
        verify(batchRepository, times(1)).findById(10L);
    }

    @Test
    void testGetBatchById_NotFound() {
        when(batchRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userExportService.getBatchById(5L));
        verify(batchRepository, times(1)).findById(5L);
    }
}
