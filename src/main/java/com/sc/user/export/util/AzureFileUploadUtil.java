package com.sc.user.export.util;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobContainerClientBuilder;
import com.sc.user.export.exception.FileProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.InputStream;

@Slf4j
@Component
public class AzureFileUploadUtil {

    @Value("${azure.storage.connection-string}")
    private String connectionString;

    @Value("${azure.storage.container-name}")
    private String containerName;

    public String uploadStream(InputStream inputStream, String folderName, String fileName, long length) {
        try {
            BlobContainerClient containerClient = new BlobContainerClientBuilder()
                    .connectionString(connectionString)
                    .containerName(containerName)
                    .buildClient();

            if (!containerClient.exists()) {
                log.warn("Container '{}' not found. Creating...", containerName);
                containerClient.create();
            }

            String blobPath = folderName + "/" + fileName;

            BlobClient blobClient = containerClient.getBlobClient(blobPath);
            log.info("Uploading blob to Azure: {}/{}", containerName, blobPath);

            blobClient.upload(inputStream, length, true);

            String blobUrl = blobClient.getBlobUrl();
            log.info("Upload completed. Blob URL: {}", blobUrl);
            return blobUrl;

        } catch (Exception e) {
            log.error("Azure upload failed: {}", e.getMessage(), e);
            throw new FileProcessingException("Failed to upload to Azure Blob Storage", e);
        }
    }
}
