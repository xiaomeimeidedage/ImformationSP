package com.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.common.Result;
import com.campus.entity.ProjectApplication;

import java.util.List;
import java.util.Map;

public interface ProjectApplicationService extends IService<ProjectApplication> {
    
    // 申请加入
    Result apply(Long userId, Long projectId, String message);
    
    // 审批申请
    Result approve(Long applicationId, Long userId, boolean approved);
    
    // 获取我收到的申请（作为项目创建者）
    Result<List<Map<String, Object>>> getReceivedApplications(Long userId);
    
    // 获取我发出的申请
    Result<List<Map<String, Object>>> getMyApplications(Long userId);

    // 获取待处理的申请数量（作为创建者）
    Long countPending(Long userId);
}
