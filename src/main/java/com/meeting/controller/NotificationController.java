package com.meeting.controller;

import com.meeting.common.Result;
import com.meeting.entity.UserNotification;
import com.meeting.service.IUserNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户通知控制器
 */
@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    @Autowired
    private IUserNotificationService notificationService;

    /**
     * 获取用户的未读通知数量
     */
    @GetMapping("/unread-count")
    public Result<Map<String, Object>> getUnreadCount(@RequestParam Long userId) {
        try {
            List<UserNotification> unread = notificationService.getUnreadNotifications(userId);
            Map<String, Object> result = new HashMap<>();
            result.put("count", unread.size());
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户的通知列表
     */
    @GetMapping("/list")
    public Result<List<UserNotification>> getNotifications(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "20") int limit) {
        try {
            List<UserNotification> notifications = notificationService.getUserNotifications(userId, limit);
            return Result.success(notifications);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 标记通知为已读
     */
    @PostMapping("/mark-as-read")
    public Result<String> markAsRead(@RequestBody Map<String, Long> data) {
        try {
            Long notificationId = data.get("notificationId");
            boolean success = notificationService.markAsRead(notificationId);
            return success ? Result.success("标记成功") : Result.error("标记失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 全部标记为已读
     */
    @PostMapping("/mark-all-as-read")
    public Result<String> markAllAsRead(@RequestParam Long userId) {
        try {
            boolean success = notificationService.markAllAsRead(userId);
            return success ? Result.success("全部标记为已读") : Result.error("操作失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
