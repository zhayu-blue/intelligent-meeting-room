package com.meeting.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.meeting.entity.UserNotification;

import java.util.List;

/**
 * 用户通知服务接口
 */
public interface IUserNotificationService extends IService<UserNotification> {

    List<UserNotification> getUnreadNotifications(Long userId);

    List<UserNotification> getUserNotifications(Long userId, int limit);

    boolean markAsRead(Long notificationId);

    boolean markAllAsRead(Long userId);

    void createReservationReminder(Long userId, Long reservationId, String title, String content);
    
    boolean sendNotification(Long userId, String type, String title, String content);
    
    void sendBatchNotifications(List<Long> userIds, String type, String title, String content);
    
    int getUnreadCount(Long userId);
    
    boolean deleteNotification(Long notificationId);
}
