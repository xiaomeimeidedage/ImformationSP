package com.campus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.Result;
import com.campus.entity.AssignmentFile;
import com.campus.mapper.AssignmentFileMapper;
import com.campus.service.AssignmentFileService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AssignmentFileServiceImpl extends ServiceImpl<AssignmentFileMapper, AssignmentFile> implements AssignmentFileService {

    @Override
    public Result saveFiles(Long entityId, String entityType, List<String> fileNames) {
        if (fileNames == null || fileNames.isEmpty()) {
            return Result.success("无文件需要保存");
        }

        for (String fileName : fileNames) {
            AssignmentFile file = new AssignmentFile();
            file.setEntityId(entityId);
            file.setEntityType(entityType);
            file.setFileName(fileName);
            file.setFileUrl(fileName); // URL is same as name for internal storage
            file.setUploadTime(LocalDateTime.now());
            // Size and Type could be fetched if passed or retrieved from storage service, but optional for basic flow
            this.save(file);
        }
        return Result.success("文件保存成功");
    }

    @Override
    public List<AssignmentFile> getFiles(Long entityId, String entityType) {
        LambdaQueryWrapper<AssignmentFile> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AssignmentFile::getEntityId, entityId)
                    .eq(AssignmentFile::getEntityType, entityType);
        return this.list(queryWrapper);
    }

    @Override
    public Result deleteFiles(Long entityId, String entityType) {
        LambdaQueryWrapper<AssignmentFile> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AssignmentFile::getEntityId, entityId)
                    .eq(AssignmentFile::getEntityType, entityType);
        this.remove(queryWrapper);
        return Result.success("文件删除成功");
    }
}
