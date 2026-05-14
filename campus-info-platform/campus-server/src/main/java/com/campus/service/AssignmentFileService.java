package com.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.common.Result;
import com.campus.entity.AssignmentFile;
import java.util.List;

public interface AssignmentFileService extends IService<AssignmentFile> {
    /**
     * Save assignment file metadata to database
     */
    Result saveFiles(Long entityId, String entityType, List<String> fileNames);

    /**
     * Get files associated with an assignment or submission
     */
    List<AssignmentFile> getFiles(Long entityId, String entityType);

    /**
     * Delete files associated with an entity
     */
    Result deleteFiles(Long entityId, String entityType);
}
