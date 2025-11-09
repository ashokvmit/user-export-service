package com.sc.user.export.service;

import com.sc.user.export.dto.ResponseDto;
import com.sc.user.export.model.UserExportBatch;

import java.util.List;

public interface UserExportService {

    ResponseDto<Void> startUserExport();

    List<UserExportBatch> getAllBatches();

    UserExportBatch getBatchById(Long id);

}
