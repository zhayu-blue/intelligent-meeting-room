package com.meeting.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.meeting.entity.DeviceType;
import com.meeting.mapper.DeviceTypeMapper;
import com.meeting.service.DeviceTypeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class DeviceTypeServiceImpl implements DeviceTypeService {

    @Autowired
    private DeviceTypeMapper deviceTypeMapper;

    @Override
    public List<DeviceType> getAllEnabledDeviceTypes() {
        QueryWrapper<DeviceType> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", DeviceType.DeviceStatus.ENABLED.getCode())
                   .eq("deleted", 0)
                   .orderByAsc("sort_order", "id");
        return deviceTypeMapper.selectList(queryWrapper);
    }

    @Override
    public DeviceType getDeviceTypeByCode(String typeCode) {
        QueryWrapper<DeviceType> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("type_code", typeCode)
                   .eq("status", DeviceType.DeviceStatus.ENABLED.getCode())
                   .eq("deleted", 0);
        return deviceTypeMapper.selectOne(queryWrapper);
    }

    @Override
    public boolean createDeviceType(DeviceType deviceType) {
        try {
            deviceType.setStatus(DeviceType.DeviceStatus.ENABLED.getCode());
            int result = deviceTypeMapper.insert(deviceType);
            return result > 0;
        } catch (Exception e) {
            log.error("创建设备类型失败", e);
            return false;
        }
    }

    @Override
    public boolean updateDeviceType(DeviceType deviceType) {
        try {
            int result = deviceTypeMapper.updateById(deviceType);
            return result > 0;
        } catch (Exception e) {
            log.error("更新设备类型失败", e);
            return false;
        }
    }

    @Override
    public boolean deleteDeviceType(Long id) {
        try {
            DeviceType deviceType = new DeviceType();
            deviceType.setId(id);
            deviceType.setDeleted(1);
            int result = deviceTypeMapper.updateById(deviceType);
            return result > 0;
        } catch (Exception e) {
            log.error("删除设备类型失败", e);
            return false;
        }
    }

    @Override
    public DeviceType getDeviceTypeById(Long id) {
        DeviceType deviceType = deviceTypeMapper.selectById(id);
        if (deviceType != null && deviceType.getDeleted() == 0) {
            return deviceType;
        }
        return null;
    }
}
