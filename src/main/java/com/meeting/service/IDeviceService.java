package com.meeting.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.meeting.dto.DeviceControlDTO;
import com.meeting.dto.DeviceStatusDTO;
import com.meeting.entity.SmartDevice;

import java.util.List;
import java.util.Map;

/**
 * 设备服务接口
 */
public interface IDeviceService extends IService<SmartDevice> {

    List<DeviceStatusDTO> getAllDevices();

    List<DeviceStatusDTO> getDevicesByRoomId(Long roomId);

    DeviceStatusDTO getDeviceById(Long id);

    boolean controlDevice(DeviceControlDTO controlDTO);

    boolean turnOnDevice(Long deviceId);

    boolean turnOffDevice(Long deviceId);

    boolean setDeviceValue(Long deviceId, Integer value);

    boolean setDeviceMode(Long deviceId, String mode);

    boolean updateDeviceStatus(SmartDevice device);

    List<DeviceStatusDTO> getDevicesByType(String deviceType);

    boolean isDeviceOnline(Long deviceId);

    // ========== 设备管理方法 ==========

    boolean createDevice(SmartDevice device);

    boolean updateDevice(SmartDevice device);

    boolean deleteDevice(Long id);

    boolean setDeviceOnline(Long id, Integer online);

    boolean updateDeviceHeartbeat(Long id, Map<String, Object> data);

    boolean deviceConnect(Long id, Map<String, Object> connectInfo);

    List<Map<String, Object>> getDeviceHistory(Long deviceId);
}
