package com.campus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.Result;
import com.campus.entity.Notification;
import com.campus.mapper.NotificationMapper;
import com.campus.service.NotificationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {

    @Override
    public void create(Long userId, String title, String content, String type) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());
        this.save(notification);
    }

    @Override
    public Result<List<Notification>> listMy(Long userId) {
        LambdaQueryWrapper<Notification> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Notification::getUserId, userId);
        queryWrapper.orderByDesc(Notification::getCreateTime);
        return Result.success(this.list(queryWrapper));
    }

    @Override
    public Result read(Long id, Long userId) {
        Notification notification = this.getById(id);
        if (notification == null || !notification.getUserId().equals(userId)) {
            return Result.error("通知不存在");
        }
        notification.setIsRead(1);
        this.updateById(notification);
        return Result.success("操作成功");
    }

    @Override
    public Result readAll(Long userId) {
        LambdaQueryWrapper<Notification> updateWrapper = new LambdaQueryWrapper<>();
        updateWrapper.eq(Notification::getUserId, userId).eq(Notification::getIsRead, 0);
        Notification update = new Notification();
        update.setIsRead(1);
        this.update(update, updateWrapper);
        return Result.success("操作成功");
    }

    @Override
    public Result<Long> countUnread(Long userId) {
        LambdaQueryWrapper<Notification> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Notification::getUserId, userId).eq(Notification::getIsRead, 0);
        return Result.success(this.count(queryWrapper));
    }
}
