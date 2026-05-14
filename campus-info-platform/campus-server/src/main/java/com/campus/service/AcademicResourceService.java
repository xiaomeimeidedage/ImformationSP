package com.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.common.Result;
import com.campus.entity.AcademicResource;

import java.util.List;

public interface AcademicResourceService extends IService<AcademicResource> {
    Result submit(AcademicResource resource);
    Result audit(Long id, Integer status);
    Result<List<AcademicResource>> list(String category, Integer status);
    Result<List<AcademicResource>> listMy(Long userId);
}
