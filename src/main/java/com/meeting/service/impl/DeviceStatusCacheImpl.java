package com.meeting.service.impl;

import com.meeting.dto.DeviceStatusDTO;
import com.meeting.service.IDeviceStatusCache;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 设备状态缓存服务实现类
 */
@Service
public class DeviceStatusCacheImpl implements IDeviceStatusCache {
    
    private final List<DeviceStatusDTO> cachedDevices = new CopyOnWriteArrayList<>();
    private volatile LocalDateTime lastUpdateTime = LocalDateTime.now();
    
    @Override
    public void updateDevices(List<DeviceStatusDTO> devices) {
        cachedDevices.clear();
        cachedDevices.addAll(devices);
        lastUpdateTime = LocalDateTime.now();
    }
    
    @Override
    public List<DeviceStatusDTO> getCachedDevices() {
        return new CopyOnWriteArrayList<>(cachedDevices);
    }
    
    @Override
    public void updateDevice(DeviceStatusDTO device) {
        // 移除旧设备
        cachedDevices.removeIf(d -> d.getId().equals(device.getId()));
        // 添加新设备
        cachedDevices.add(device);
        lastUpdateTime = LocalDateTime.now();
    }
    
    @Override
    public LocalDateTime getLastUpdateTime() {
        return lastUpdateTime;
    }
    
    @Override
    public boolean hasUpdateSince(LocalDateTime since) {
        return lastUpdateTime.isAfter(since);
    }

    @Override
    public DeviceStatusDTO getDeviceById(Long deviceId) {
        return cachedDevices.stream()
                .filter(device -> device.getId().equals(deviceId))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void clearCache() {
        cachedDevices.clear();
        lastUpdateTime = LocalDateTime.now();
    }

    @Override
    public int getCacheSize() {
        return cachedDevices.size();
    }
}
