package com.meeting.service;

import com.meeting.dto.DeviceStatusDTO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备状态缓存服务接口
 */
public interface IDeviceStatusCache {

    /**
     * 更新缓存的设备列表
     */
    void updateDevices(List<DeviceStatusDTO> devices);

    /**
     * 获取缓存的设备列表
     */
    List<DeviceStatusDTO> getCachedDevices();

    /**
     * 更新单个设备状态
     */
    void updateDevice(DeviceStatusDTO device);

    /**
     * 获取最后更新时间
     */
    LocalDateTime getLastUpdateTime();

    /**
     * 检查是否有更新
     */
    boolean hasUpdateSince(LocalDateTime since);

    /**
     * 根据ID获取设备状态
     */
    DeviceStatusDTO getDeviceById(Long deviceId);

    /**
     * 清空缓存
     */
    void clearCache();

    /**
     * 获取缓存大小
     */
    int getCacheSize();
}
