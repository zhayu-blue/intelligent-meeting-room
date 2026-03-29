package com.meeting.controller;

import com.meeting.common.Result;
import com.meeting.entity.DeviceType;
import com.meeting.service.DeviceTypeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/device-type")
@CrossOrigin
public class DeviceTypeController {

    @Autowired
    private DeviceTypeService deviceTypeService;

    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<List<DeviceType>> getAllEnabledDeviceTypes() {
        try {
            List<DeviceType> deviceTypes = deviceTypeService.getAllEnabledDeviceTypes();
            return Result.success(deviceTypes);
        } catch (Exception e) {
            log.error("获取设备类型列表失败", e);
            return Result.error("获取设备类型列表失败");
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<DeviceType> getDeviceTypeById(@PathVariable Long id) {
        try {
            DeviceType deviceType = deviceTypeService.getDeviceTypeById(id);
            if (deviceType == null) {
                return Result.error("设备类型不存在");
            }
            return Result.success(deviceType);
        } catch (Exception e) {
            log.error("获取设备类型详情失败", e);
            return Result.error("获取设备类型详情失败");
        }
    }

    @GetMapping("/code/{typeCode}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<DeviceType> getDeviceTypeByCode(@PathVariable String typeCode) {
        try {
            DeviceType deviceType = deviceTypeService.getDeviceTypeByCode(typeCode);
            if (deviceType == null) {
                return Result.error("设备类型不存在");
            }
            return Result.success(deviceType);
        } catch (Exception e) {
            log.error("根据代码获取设备类型失败", e);
            return Result.error("根据代码获取设备类型失败");
        }
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> createDeviceType(@Valid @RequestBody DeviceType deviceType) {
        try {
            boolean success = deviceTypeService.createDeviceType(deviceType);
            if (success) {
                return Result.success("设备类型创建成功");
            } else {
                return Result.error("设备类型创建失败");
            }
        } catch (Exception e) {
            log.error("创建设备类型失败", e);
            return Result.error("创建设备类型失败");
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> updateDeviceType(@PathVariable Long id, @Valid @RequestBody DeviceType deviceType) {
        try {
            deviceType.setId(id);
            boolean success = deviceTypeService.updateDeviceType(deviceType);
            if (success) {
                return Result.success("设备类型更新成功");
            } else {
                return Result.error("设备类型更新失败");
            }
        } catch (Exception e) {
            log.error("更新设备类型失败", e);
            return Result.error("更新设备类型失败");
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> deleteDeviceType(@PathVariable Long id) {
        try {
            boolean success = deviceTypeService.deleteDeviceType(id);
            if (success) {
                return Result.success("设备类型删除成功");
            } else {
                return Result.error("设备类型删除失败");
            }
        } catch (Exception e) {
            log.error("删除设备类型失败", e);
            return Result.error("删除设备类型失败");
        }
    }
}
