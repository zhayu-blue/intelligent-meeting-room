package com.meeting.service;

import com.meeting.dto.DeviceStatusDTO;

import java.util.List;

/**
 * WebSocket服务接口
 */
public interface IWebSocketService {

    /**
     * 推送设备状态更新到所有客户端（使用缓存替代）
     */
    void broadcastDeviceStatus(DeviceStatusDTO device);

    /**
     * 推送设备状态更新到指定用户
     */
    void sendDeviceStatusToUser(Long userId, DeviceStatusDTO device);
     /**
     * 推送通知到指定用户
     */
    void sendNotificationToUser(Long userId, String message);

    /**
     * 推送会议室状态更新
     */
    void broadcastRoomStatus(Long roomId, String status);

    /**
     * 获取在线用户数量
     */
    int getOnlineUserCount();

    /**
     * 检查用户是否在线
     */
    boolean isUserOnline(Long userId);


    /**
     * 批量推送消息
     */
    void broadcastToUsers(java.util.List<Long> userIds, String message);

    /**
     * 批量推送设备状态列表
     */
    void broadcastDeviceList(java.util.List<DeviceStatusDTO> devices);

    /**
     * 获取缓存的设备状态
     */
    java.util.List<DeviceStatusDTO> getCachedDevices();

    /**
     * 推送通知到所有用户（带类型）
     */
    void broadcastNotification(String message, String type);
}
