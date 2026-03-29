package com.meeting.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.meeting.entity.UserNotification;
import com.meeting.mapper.UserNotificationMapper;
import com.meeting.service.IUserNotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 简化的用户通知服务实现
 */
@Slf4j
@Service
public class UserNotificationServiceImpl extends ServiceImpl<UserNotificationMapper, UserNotification>
        implements IUserNotificationService {

    @Override
    public List<UserNotification> getUnreadNotifications(Long userId) {
        QueryWrapper<UserNotification> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .eq("is_read", 0)
                   .orderByDesc("create_time");

        return this.list(queryWrapper);
    }

    @Override
    public List<UserNotification> getUserNotifications(Long userId, int limit) {
        QueryWrapper<UserNotification> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .orderByDesc("create_time");

        if (limit > 0) {
            queryWrapper.last("LIMIT " + limit);
        }

        return this.list(queryWrapper);
    }

    @Override
    public boolean markAsRead(Long notificationId) {
        UserNotification notification = new UserNotification();
        notification.setId(notificationId);
        notification.setIsRead(1);
        notification.setUpdateTime(LocalDateTime.now());

        return this.updateById(notification);
    }

    @Override
    public boolean markAllAsRead(Long userId) {
        QueryWrapper<UserNotification> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("is_read", 0);

        UserNotification update = new UserNotification();
        update.setIsRead(1);
        update.setUpdateTime(LocalDateTime.now());

        return this.update(update, queryWrapper);
    }

    @Override
    public void createReservationReminder(Long userId, Long reservationId, String title, String content) {
        UserNotification notification = new UserNotification();
        notification.setUserId(userId);
        notification.setType("reservation_reminder");
        notification.setTitle(title);
        notification.setContent(content);
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());

        this.save(notification);
        log.info("创建预约提醒: 用户={}, 预约={}", userId, reservationId);
    }

    @Override
    public boolean sendNotification(Long userId, String type, String title, String content) {
        UserNotification notification = new UserNotification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());

        return this.save(notification);
    }

    @Override
    public void sendBatchNotifications(List<Long> userIds, String type, String title, String content) {
        for (Long userId : userIds) {
            sendNotification(userId, type, title, content);
        }
    }

    @Override
    public int getUnreadCount(Long userId) {
        QueryWrapper<UserNotification> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("is_read", 0);
        return Math.toIntExact(this.count(queryWrapper));
    }

    @Override
    public boolean deleteNotification(Long notificationId) {
        return this.removeById(notificationId);
    }
}
