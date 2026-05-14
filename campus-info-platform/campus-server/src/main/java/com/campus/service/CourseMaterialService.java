package com.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.common.Result;
import com.campus.entity.CourseMaterial;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CourseMaterialService extends IService<CourseMaterial> {
    Result upload(MultipartFile file, CourseMaterial courseMaterial);
    Result download(Long id);
    Result<List<CourseMaterial>> list(String keyword, String courseName, String semester);
    Result<List<CourseMaterial>> list(String keyword, String courseName, String semester, Integer page, Integer size);
    Result update(CourseMaterial courseMaterial);
    void deleteMaterial(Long id);
}
