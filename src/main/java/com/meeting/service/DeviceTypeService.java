package com.meeting.service;

import com.meeting.entity.DeviceType;

import java.util.List;

public interface DeviceTypeService {

    /**
     * 获取所有启用的设备类型
     */
    List<DeviceType> getAllEnabledDeviceTypes();

    /**
     * 根据设备类型代码获取设备类型
     */
    DeviceType getDeviceTypeByCode(String typeCode);

    /**
     * 创建设备类型
     */
    boolean createDeviceType(DeviceType deviceType);

    /**
     * 更新设备类型
     */
    boolean updateDeviceType(DeviceType deviceType);

    /**
     * 删除设备类型
     */
    boolean deleteDeviceType(Long id);

    /**
     * 获取设备类型详情
     */
    DeviceType getDeviceTypeById(Long id);
}
