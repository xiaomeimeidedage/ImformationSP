package com.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.common.Result;
import com.campus.entity.ExcellentWork;

import java.util.List;

public interface ExcellentWorkService extends IService<ExcellentWork> {
    Result submit(ExcellentWork work);
    Result audit(Long id, Integer status);
    Result<List<ExcellentWork>> list(Integer status, String keyword, String category);
    Result<List<ExcellentWork>> listMy(Long userId);
    Result<ExcellentWork> detail(Long id);
    Result like(Long id);
    Result update(ExcellentWork work);
}
