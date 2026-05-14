package com.campus.controller;

import com.campus.common.Result;
import com.campus.entity.Notification;
import com.campus.service.NotificationService;
import com.campus.service.ProjectApplicationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private ProjectApplicationService projectApplicationService;

    @GetMapping
    public Result<List<Notification>> list(HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        return notificationService.listMy(userId);
    }

    @PutMapping("/{id}/read")
    public Result read(@PathVariable Long id, HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        return notificationService.read(id, userId);
    }

    @PutMapping("/read-all")
    public Result readAll(HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        return notificationService.readAll(userId);
    }

    @GetMapping("/unread-count")
    public Result<Long> countUnread(HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        Long unreadNotifications = notificationService.countUnread(userId).getData();
        Long pendingApplications = projectApplicationService.countPending(userId);
        // 如果 notificationService.countUnread 返回 Result<Long>
        // 需要确认 notificationService.countUnread 的返回值
        return Result.success(unreadNotifications + pendingApplications);
    }
}
