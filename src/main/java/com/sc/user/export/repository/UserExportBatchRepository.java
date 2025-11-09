package com.sc.user.export.repository;

import com.sc.user.export.model.UserExportBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserExportBatchRepository extends JpaRepository<UserExportBatch, Long> {
}
