package com.meeting.controller;

import com.meeting.common.Result;
import com.meeting.dto.DeviceStatusDTO;
import com.meeting.service.IDeviceService;
import com.meeting.service.IWebSocketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/monitor")
@CrossOrigin
public class DeviceMonitorController {

    @Autowired
    private IDeviceService deviceService;

    @Autowired
    private IWebSocketService webSocketService;

    /**
     * 获取设备监控统计数据
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<Map<String, Object>> getDeviceStatistics() {
        try {
            List<DeviceStatusDTO> allDevices = deviceService.getAllDevices();
            
            Map<String, Object> statistics = new HashMap<>();
            
            // 总设备数
            statistics.put("totalDevices", allDevices.size());
            
            // 在线设备数
            long onlineCount = allDevices.stream().filter(d -> d.getOnline() == 1).count();
            statistics.put("onlineDevices", onlineCount);
            
            // 离线设备数
            long offlineCount = allDevices.stream().filter(d -> d.getOnline() == 0).count();
            statistics.put("offlineDevices", offlineCount);
            
            // 开启设备数
            long activeCount = allDevices.stream().filter(d -> d.getStatus() == 1).count();
            statistics.put("activeDevices", activeCount);
            
            // 关闭设备数
            long inactiveCount = allDevices.stream().filter(d -> d.getStatus() == 0).count();
            statistics.put("inactiveDevices", inactiveCount);
            
            // 按类型统计
            Map<String, Long> deviceTypeStats = new HashMap<>();
            allDevices.forEach(device -> {
                String type = device.getDeviceTypeName() != null ? device.getDeviceTypeName() : device.getDeviceType();
                deviceTypeStats.put(type, deviceTypeStats.getOrDefault(type, 0L) + 1);
            });
            statistics.put("deviceTypeStats", deviceTypeStats);
            
            // 按会议室统计
            Map<String, Long> roomStats = new HashMap<>();
            allDevices.forEach(device -> {
                String roomName = device.getRoomName() != null ? device.getRoomName() : "未分配";
                roomStats.put(roomName, roomStats.getOrDefault(roomName, 0L) + 1);
            });
            statistics.put("roomStats", roomStats);
            
            // 最近状态变更的设备
            List<DeviceStatusDTO> recentDevices = allDevices.stream()
                .sorted((d1, d2) -> d2.getUpdateTime().compareTo(d1.getUpdateTime()))
                .limit(10)
                .collect(Collectors.toList());
            statistics.put("recentDevices", recentDevices);
            
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("获取设备统计数据失败", e);
            return Result.error("获取设备统计数据失败");
        }
    }

    /**
     * 获取实时设备状态
     */
    @GetMapping("/realtime")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<List<DeviceStatusDTO>> getRealtimeDeviceStatus() {
        try {
            List<DeviceStatusDTO> devices = deviceService.getAllDevices();
            // 更新缓存
            for (DeviceStatusDTO device : devices) {
                webSocketService.broadcastDeviceStatus(device);
            }
            return Result.success(devices);
        } catch (Exception e) {
            log.error("获取实时设备状态失败", e);
            return Result.error("获取实时设备状态失败");
        }
    }

    /**
     * 轮询接口 - 获取缓存的设备状态（替代WebSocket）
     */
    @GetMapping("/poll")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<List<DeviceStatusDTO>> pollDeviceStatus() {
        try {
            List<DeviceStatusDTO> devices = webSocketService.getCachedDevices();
            return Result.success(devices);
        } catch (Exception e) {
            log.error("轮询设备状态失败", e);
            return Result.error("轮询设备状态失败");
        }
    }

    /**
     * 获取设备状态历史（模拟数据）
     */
    @GetMapping("/history/{deviceId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<List<Map<String, Object>>> getDeviceHistory(@PathVariable Long deviceId) {
        try {
            // 这里可以连接实际的时序数据库，现在返回模拟数据
            List<Map<String, Object>> history = deviceService.getDeviceHistory(deviceId);
            return Result.success(history);
        } catch (Exception e) {
            log.error("获取设备历史数据失败", e);
            return Result.error("获取设备历史数据失败");
        }
    }

    /**
     * 手动触发设备状态广播（用于测试）
     */
    @PostMapping("/broadcast")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> broadcastDeviceStatus() {
        try {
            List<DeviceStatusDTO> devices = deviceService.getAllDevices();
            webSocketService.broadcastDeviceList(devices);
            return Result.success("设备状态广播成功");
        } catch (Exception e) {
            log.error("广播设备状态失败", e);
            return Result.error("广播设备状态失败");
        }
    }

    /**
     * 发送系统通知
     */
    @PostMapping("/notify")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> sendNotification(@RequestParam String message, @RequestParam(defaultValue = "info") String type) {
        try {
            webSocketService.broadcastNotification(message, type);
            return Result.success("通知发送成功");
        } catch (Exception e) {
            log.error("发送通知失败", e);
            return Result.error("发送通知失败");
        }
    }
}
