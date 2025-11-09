package com.sc.user.export.controller;

import com.sc.user.export.dto.ResponseDto;
import com.sc.user.export.enums.BatchStatus;
import com.sc.user.export.model.UserExportBatch;
import com.sc.user.export.service.UserExportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserExportControllerTest {

    @Mock
    private UserExportService userExportService;

    @InjectMocks
    private UserExportController userExportController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * Verify initiateUserExportBatch() returns success
     */
    @Test
    void testInitiateUserExportBatch_Success() {
        ResponseDto<Void> mockResponse = ResponseDto.<Void>builder()
                .code("200")
                .message("Export started")
                .build();

        when(userExportService.startUserExport()).thenReturn(mockResponse);

        ResponseEntity<ResponseDto<Void>> response = userExportController.initiateUserExportBatch();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("200", response.getBody().getCode());
        assertEquals("Export started", response.getBody().getMessage());
        verify(userExportService, times(1)).startUserExport();
    }

    /**
     * Verify getAllBatches() returns list successfully
     */
    @Test
    void testGetAllBatches_Success() {
        UserExportBatch batch = UserExportBatch.builder()
                .batchId(1L)
                .batchName("batch_1")
                .status(BatchStatus.COMPLETED)
                .startedAt(LocalDateTime.now())
                .completedAt(LocalDateTime.now())
                .build();

        when(userExportService.getAllBatches()).thenReturn(Collections.singletonList(batch));

        ResponseEntity<ResponseDto<List<UserExportBatch>>> response = userExportController.getAllBatches();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody().getData());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Batches fetched successfully", response.getBody().getMessage());
        verify(userExportService, times(1)).getAllBatches();
    }

    /**
     * Verify downloadBatchFile() redirects when blobUrl is present
     */
    @Test
    void testDownloadBatchFile_RedirectsToBlob() {
        UserExportBatch batch = UserExportBatch.builder()
                .batchId(10L)
                .blobUrl("https://azure.blob.core.windows.net/container/file.json")
                .build();

        when(userExportService.getBatchById(10L)).thenReturn(batch);

        ResponseEntity<Void> response = userExportController.downloadBatchFile(10L);

        assertEquals(HttpStatus.FOUND, response.getStatusCode());
        assertEquals(URI.create(batch.getBlobUrl()), response.getHeaders().getLocation());
        verify(userExportService, times(1)).getBatchById(10L);
    }

    /**
     * Verify downloadBatchFile() returns 404 when blobUrl is missing
     */
    @Test
    void testDownloadBatchFile_BlobUrlMissing() {
        UserExportBatch batch = UserExportBatch.builder()
                .batchId(10L)
                .blobUrl(null)
                .build();

        when(userExportService.getBatchById(10L)).thenReturn(batch);

        ResponseEntity<Void> response = userExportController.downloadBatchFile(10L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(userExportService, times(1)).getBatchById(10L);
    }

    /**
     * Verify getAllBatches() returns empty list
     */
    @Test
    void testGetAllBatches_EmptyList() {
        when(userExportService.getAllBatches()).thenReturn(Collections.emptyList());

        ResponseEntity<ResponseDto<List<UserExportBatch>>> response = userExportController.getAllBatches();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody().getData());
        assertTrue(response.getBody().getData().isEmpty());
        verify(userExportService, times(1)).getAllBatches();
    }
}
