package com.sc.user.export.controller;

import com.sc.user.export.dto.ResponseDto;
import com.sc.user.export.model.UserExportBatch;
import com.sc.user.export.service.UserExportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/export")
public class UserExportController {

    private final UserExportService userExportService;

    public UserExportController(UserExportService userExportService) {
        this.userExportService = userExportService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    @PostMapping("/initiateUserExportBatch")
    public ResponseEntity<ResponseDto<Void>> initiateUserExportBatch() {
        ResponseDto<Void> responseDto = userExportService.startUserExport();
        return ResponseEntity.ok(responseDto);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/batches")
    public ResponseEntity<ResponseDto<List<UserExportBatch>>> getAllBatches() {
        log.info("API request: GET /api/export/batches");

        List<UserExportBatch> batches = userExportService.getAllBatches();

        return ResponseEntity.ok(
                ResponseDto.<List<UserExportBatch>>builder()
                        .code(HttpStatus.OK.toString())
                        .message("Batches fetched successfully")
                        .data(batches)
                        .build()
        );
    }

    @PreAuthorize("hasRole('ROLE_MANAGER')")
    @GetMapping("/batches/{id}/download")
    public ResponseEntity<Void> downloadBatchFile(@PathVariable Long id) {

        UserExportBatch batch = userExportService.getBatchById(id);

        if (batch.getBlobUrl() == null || batch.getBlobUrl().isBlank()) {
            log.error("Blob URL not available for batchId = {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        log.info("Redirecting to blob URL for batchId = {}: {}", id, batch.getBlobUrl());
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(batch.getBlobUrl()))
                .build();
    }

}
