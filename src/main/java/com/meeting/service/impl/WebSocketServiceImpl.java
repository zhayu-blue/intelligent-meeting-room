package com.meeting.service.impl;

import com.meeting.dto.DeviceStatusDTO;
import com.meeting.service.IWebSocketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket服务实现类
 */
@Slf4j
@Service
public class WebSocketServiceImpl implements IWebSocketService {

    // 模拟设备状态缓存
    private final Map<Long, DeviceStatusDTO> deviceStatusCache = new ConcurrentHashMap<>();
    
    // 模拟在线用户
    private final Map<Long, Boolean> onlineUsers = new ConcurrentHashMap<>();

    @Override
    public void broadcastDeviceStatus(DeviceStatusDTO device) {
        deviceStatusCache.put(device.getId(), device);
        log.info("设备状态已更新到缓存: {}", device.getDeviceName());
        
        // TODO: 实际的WebSocket广播逻辑
        System.out.println("广播设备状态更新: " + device.getDeviceName());
    }

    @Override
    public void sendDeviceStatusToUser(Long userId, DeviceStatusDTO device) {
        deviceStatusCache.put(device.getId(), device);
        log.info("向用户{}推送设备状态: {}", userId, device.getDeviceName());
        
        // TODO: 实际的WebSocket单播逻辑
        System.out.println("向用户 " + userId + " 推送设备状态: " + device.getDeviceName());
    }
    @Override
    public void sendNotificationToUser(Long userId, String message) {
        log.info("向用户{}推送通知: {}", userId, message);
        
        // TODO: 实际的WebSocket单播逻辑
        System.out.println("向用户 " + userId + " 推送通知: " + message);
    }

    @Override
    public void broadcastRoomStatus(Long roomId, String status) {
        log.info("广播会议室{}状态: {}", roomId, status);
        
        // TODO: 实际的WebSocket广播逻辑
        System.out.println("广播会议室 " + roomId + " 状态: " + status);
    }

    @Override
    public int getOnlineUserCount() {
        return onlineUsers.size();
    }

    @Override
    public boolean isUserOnline(Long userId) {
        return onlineUsers.getOrDefault(userId, false);
    }

    @Override
    public void broadcastToUsers(List<Long> userIds, String message) {
        for (Long userId : userIds) {
            if (isUserOnline(userId)) {
                sendNotificationToUser(userId, message);
            }
        }
    }

    @Override
    public void broadcastDeviceList(List<DeviceStatusDTO> devices) {
        for (DeviceStatusDTO device : devices) {
            broadcastDeviceStatus(device);
        }
        log.info("已广播{}个设备状态", devices.size());
    }

    @Override
    public List<DeviceStatusDTO> getCachedDevices() {
        return new java.util.ArrayList<>(deviceStatusCache.values());
    }

    @Override
    public void broadcastNotification(String message, String type) {
        log.info("广播通知 [{}]: {}", type, message);
        System.out.println("广播通知 [" + type + "]: " + message);
    }

}
