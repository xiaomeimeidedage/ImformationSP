package com.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.common.Result;
import com.campus.entity.Notification;

import java.util.List;

public interface NotificationService extends IService<Notification> {
    void create(Long userId, String title, String content, String type);
    Result<List<Notification>> listMy(Long userId);
    Result read(Long id, Long userId);
    Result readAll(Long userId);
    Result<Long> countUnread(Long userId);
}
