package com.campus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.Result;
import com.campus.entity.CourseMaterial;
import com.campus.mapper.CourseMaterialMapper;
import com.campus.service.CourseMaterialService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

@Service
public class CourseMaterialServiceImpl extends ServiceImpl<CourseMaterialMapper, CourseMaterial> implements CourseMaterialService {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;


    @Override
    public Result upload(MultipartFile file, CourseMaterial courseMaterial) {
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }

        File dir = new File(uploadDir);
        if (!dir.isAbsolute()) {
            dir = new File(System.getProperty("user.dir"), uploadDir);
        }
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String originalFilename = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFilename = UUID.randomUUID().toString() + fileExtension;
        File dest = new File(dir, newFilename);

        try {
            file.transferTo(dest);
            courseMaterial.setFileUrl(newFilename);
            courseMaterial.setDownloadCount(0);
            courseMaterial.setCreateTime(LocalDateTime.now());
            this.save(courseMaterial);
            return Result.success("上传成功");
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    @Override
    public Result download(Long id) {
        CourseMaterial material = this.getById(id);
        if (material == null) {
            return Result.error("文件不存在");
        }
        material.setDownloadCount(material.getDownloadCount() + 1);
        this.updateById(material);
        // In a real scenario, you would return a file stream or a signed URL.
        // Here we just return the relative path for the frontend to access via static resource mapping.
        return Result.success(material.getFileUrl());
    }

    @Override
    public Result<List<CourseMaterial>> list(String keyword, String courseName, String semester, Integer page, Integer size) {
        LambdaQueryWrapper<CourseMaterial> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> wrapper.like(CourseMaterial::getTitle, keyword)
                                             .or()
                                             .like(CourseMaterial::getDescription, keyword));
        }
        if (StringUtils.hasText(courseName)) {
            queryWrapper.eq(CourseMaterial::getCourseName, courseName);
        }
        if (StringUtils.hasText(semester)) {
            queryWrapper.eq(CourseMaterial::getSemester, semester);
        }
        queryWrapper.orderByDesc(CourseMaterial::getCreateTime);
        
        Page<CourseMaterial> pageParam = new Page<>(page, size);
        this.page(pageParam, queryWrapper);
        
        return Result.success(pageParam.getRecords());
    }

    @Override
    public Result<List<CourseMaterial>> list(String keyword, String courseName, String semester) {
        return list(keyword, courseName, semester, 1, 10);
    }

    @Override
    public Result update(CourseMaterial courseMaterial) {
        if (courseMaterial.getId() == null) {
            return Result.error("ID不能为空");
        }
        CourseMaterial existing = this.getById(courseMaterial.getId());
        if (existing == null) {
            return Result.error("资料不存在");
        }
        
        if (StringUtils.hasText(courseMaterial.getTitle())) existing.setTitle(courseMaterial.getTitle());
        if (StringUtils.hasText(courseMaterial.getCourseName())) existing.setCourseName(courseMaterial.getCourseName());
        if (StringUtils.hasText(courseMaterial.getSemester())) existing.setSemester(courseMaterial.getSemester());
        if (StringUtils.hasText(courseMaterial.getDescription())) existing.setDescription(courseMaterial.getDescription());
        
        this.updateById(existing);
        return Result.success("更新成功");
    }

    @Override
    public void deleteMaterial(Long id) {
        CourseMaterial material = this.getById(id);
        if (material != null) {
            this.removeById(id);
            // Delete physical file
            try {
                File dir = new File(uploadDir);
                if (!dir.isAbsolute()) {
                    dir = new File(System.getProperty("user.dir"), uploadDir);
                }
                File file = new File(dir, material.getFileUrl());
                if (file.exists()) {
                    file.delete();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
