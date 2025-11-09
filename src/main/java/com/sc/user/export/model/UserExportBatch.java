package com.sc.user.export.model;

import com.sc.user.export.enums.BatchStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_export_batches")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserExportBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long batchId;
    private Long parentBatchId;
    private String batchName;
    private String folderName;
    private Integer batchSize;
    private Long startUserId;
    private Long endUserId;
    private Integer totalUsers;

    @Enumerated(EnumType.STRING)
    private BatchStatus status;

    private String blobPath;
    private String blobUrl;

    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String errorMessage;

    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;

}
