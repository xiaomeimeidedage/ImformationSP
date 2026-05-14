package com.campus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.Result;
import com.campus.entity.AcademicResource;
import com.campus.mapper.AcademicResourceMapper;
import com.campus.service.AcademicResourceService;
import com.campus.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AcademicResourceServiceImpl extends ServiceImpl<AcademicResourceMapper, AcademicResource> implements AcademicResourceService {

    @Autowired
    private NotificationService notificationService;

    @Override
    public Result submit(AcademicResource resource) {
        if (!StringUtils.hasText(resource.getTitle()) || !StringUtils.hasText(resource.getUrl())) {
            return Result.error("标题和链接不能为空");
        }
        resource.setStatus(0); // Default pending audit
        resource.setCreateTime(LocalDateTime.now());
        this.save(resource);
        return Result.success("提交成功，等待审核");
    }

    @Override
    public Result audit(Long id, Integer status) {
        AcademicResource resource = this.getById(id);
        if (resource == null) {
            return Result.error("资源不存在");
        }
        resource.setStatus(status);
        this.updateById(resource);
        
        // Notification
        if (resource.getSubmitterId() != null) {
            String statusText = status == 1 ? "通过" : "被拒绝";
            notificationService.create(resource.getSubmitterId(), "学术资源审核通知", 
                "您提交的学术资源《" + resource.getTitle() + "》已" + statusText, "AUDIT");
        }
        
        return Result.success("操作成功");
    }

    @Override
    public Result<List<AcademicResource>> list(String category, Integer status) {
        LambdaQueryWrapper<AcademicResource> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(category)) {
            queryWrapper.eq(AcademicResource::getCategory, category);
        }
        if (status != null) {
            queryWrapper.eq(AcademicResource::getStatus, status);
        } else {
            // If status is null, return approved (1) by default.
            // If caller explicitly passes status (e.g., 0 for pending), it will be handled above.
            queryWrapper.eq(AcademicResource::getStatus, 1);
        }
        queryWrapper.orderByDesc(AcademicResource::getCreateTime);
        return Result.success(this.list(queryWrapper));
    }

    @Override
    public Result<List<AcademicResource>> listMy(Long userId) {
        LambdaQueryWrapper<AcademicResource> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AcademicResource::getSubmitterId, userId);
        queryWrapper.orderByDesc(AcademicResource::getCreateTime);
        return Result.success(this.list(queryWrapper));
    }
}
