package com.meeting.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.meeting.common.Result;
import com.meeting.entity.DeviceControlLog;
import com.meeting.service.IDeviceControlLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 设备控制日志控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/device-control-log")
@CrossOrigin(origins = "*")
public class DeviceControlLogController {

    @Autowired
    private IDeviceControlLogService deviceControlLogService;

    /**
     * 分页查询设备控制日志
     */
    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<IPage<DeviceControlLog>> getControlLogPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long deviceId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String controlType,
            @RequestParam(required = false) Integer result,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            IPage<DeviceControlLog> resultPage = deviceControlLogService.getControlLogPage(
                    page, size, deviceId, userId, controlType, result, startDate, endDate);
            return Result.success("查询成功", resultPage);
        } catch (Exception e) {
            log.error("分页查询设备控制日志失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取设备控制日志列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<List<DeviceControlLog>> getControlLogList(
            @RequestParam(required = false) Long deviceId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String controlType,
            @RequestParam(required = false) Integer result,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "50") int limit) {
        try {
            List<DeviceControlLog> logs = deviceControlLogService.getControlLogList(
                    deviceId, userId, controlType, result, startDate, endDate, limit);
            return Result.success("查询成功", logs);
        } catch (Exception e) {
            log.error("查询设备控制日志列表失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取设备控制统计
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<Map<String, Object>> getControlStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Long deviceId) {
        try {
            Map<String, Object> statistics = deviceControlLogService.getControlStatistics(
                    startDate, endDate, deviceId);
            return Result.success("查询成功", statistics);
        } catch (Exception e) {
            log.error("获取设备控制统计失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户控制统计
     */
    @GetMapping("/user-statistics")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<Map<String, Object>> getUserControlStatistics(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            Map<String, Object> statistics = deviceControlLogService.getUserControlStatistics(
                    userId, startDate, endDate);
            return Result.success("查询成功", statistics);
        } catch (Exception e) {
            log.error("获取用户控制统计失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取设备控制趋势
     */
    @GetMapping("/trend")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<List<Map<String, Object>>> getControlTrend(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "day") String period) {
        try {
            List<Map<String, Object>> trend = deviceControlLogService.getControlTrend(
                    startDate, endDate, period);
            return Result.success("查询成功", trend);
        } catch (Exception e) {
            log.error("获取设备控制趋势失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取最近的控制操作
     */
    @GetMapping("/recent")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<List<DeviceControlLog>> getRecentControls(
            @RequestParam(defaultValue = "20") int limit) {
        try {
            List<DeviceControlLog> logs = deviceControlLogService.getRecentControls(limit);
            return Result.success("查询成功", logs);
        } catch (Exception e) {
            log.error("获取最近控制操作失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取失败的控制操作
     */
    @GetMapping("/failed")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<List<DeviceControlLog>> getFailedControls(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            List<DeviceControlLog> logs = deviceControlLogService.getFailedControls(startDate, endDate);
            return Result.success("查询成功", logs);
        } catch (Exception e) {
            log.error("获取失败控制操作失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取设备控制日志详情
     */
    @GetMapping("/detail/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<DeviceControlLog> getControlLogDetail(@PathVariable Long id) {
        try {
            DeviceControlLog log = deviceControlLogService.getControlLogById(id);
            if (log == null) {
                return Result.error("日志记录不存在");
            }
            return Result.success("查询成功", log);
        } catch (Exception e) {
            log.error("获取设备控制日志详情失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 清理过期日志
     */
    @DeleteMapping("/clean")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> cleanExpiredLogs(@RequestParam(defaultValue = "90") int days) {
        try {
            boolean success = deviceControlLogService.cleanExpiredLogs(days);
            if (success) {
                return Result.success("过期日志清理成功");
            } else {
                return Result.error("过期日志清理失败");
            }
        } catch (Exception e) {
            log.error("清理过期日志失败", e);
            return Result.error("清理失败: " + e.getMessage());
        }
    }

    /**
     * 导出控制日志
     */
    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> exportControlLogs(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Long deviceId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String controlType,
            @RequestParam(required = false) Integer result,
            @RequestParam(required = false) String filePath) {
        try {
            String defaultPath = "/tmp/device_control_logs_" + System.currentTimeMillis() + ".csv";
            String exportPath = filePath != null ? filePath : defaultPath;
            
            deviceControlLogService.exportControlLogs(
                    startDate, endDate, deviceId, userId, controlType, result, exportPath);
            
            return Result.success("导出成功", exportPath);
        } catch (Exception e) {
            log.error("导出控制日志失败", e);
            return Result.error("导出失败: " + e.getMessage());
        }
    }

    /**
     * 获取控制类型枚举
     */
    @GetMapping("/control-types")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<List<Map<String, Object>>> getControlTypes() {
        try {
            List<Map<String, Object>> types = List.of(
                Map.of("code", DeviceControlLog.ControlType.POWER_ON.getCode(), 
                       "description", DeviceControlLog.ControlType.POWER_ON.getDescription()),
                Map.of("code", DeviceControlLog.ControlType.POWER_OFF.getCode(), 
                       "description", DeviceControlLog.ControlType.POWER_OFF.getDescription()),
                Map.of("code", DeviceControlLog.ControlType.SET_VALUE.getCode(), 
                       "description", DeviceControlLog.ControlType.SET_VALUE.getDescription()),
                Map.of("code", DeviceControlLog.ControlType.SET_MODE.getCode(), 
                       "description", DeviceControlLog.ControlType.SET_MODE.getDescription()),
                Map.of("code", DeviceControlLog.ControlType.CONTROL.getCode(), 
                       "description", DeviceControlLog.ControlType.CONTROL.getDescription()),
                Map.of("code", DeviceControlLog.ControlType.HEARTBEAT.getCode(), 
                       "description", DeviceControlLog.ControlType.HEARTBEAT.getDescription()),
                Map.of("code", DeviceControlLog.ControlType.CONNECT.getCode(), 
                       "description", DeviceControlLog.ControlType.CONNECT.getDescription()),
                Map.of("code", DeviceControlLog.ControlType.DISCONNECT.getCode(), 
                       "description", DeviceControlLog.ControlType.DISCONNECT.getDescription())
            );
            return Result.success("查询成功", types);
        } catch (Exception e) {
            log.error("获取控制类型失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取控制结果枚举
     */
    @GetMapping("/control-results")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<List<Map<String, Object>>> getControlResults() {
        try {
            List<Map<String, Object>> results = List.of(
                Map.of("code", DeviceControlLog.ControlResult.SUCCESS.getCode(), 
                       "description", DeviceControlLog.ControlResult.SUCCESS.getDescription()),
                Map.of("code", DeviceControlLog.ControlResult.FAILURE.getCode(), 
                       "description", DeviceControlLog.ControlResult.FAILURE.getDescription()),
                Map.of("code", DeviceControlLog.ControlResult.TIMEOUT.getCode(), 
                       "description", DeviceControlLog.ControlResult.TIMEOUT.getDescription()),
                Map.of("code", DeviceControlLog.ControlResult.DEVICE_OFFLINE.getCode(), 
                       "description", DeviceControlLog.ControlResult.DEVICE_OFFLINE.getDescription()),
                Map.of("code", DeviceControlLog.ControlResult.PERMISSION_DENIED.getCode(), 
                       "description", DeviceControlLog.ControlResult.PERMISSION_DENIED.getDescription()),
                Map.of("code", DeviceControlLog.ControlResult.INVALID_PARAMETER.getCode(), 
                       "description", DeviceControlLog.ControlResult.INVALID_PARAMETER.getDescription())
            );
            return Result.success("查询成功", results);
        } catch (Exception e) {
            log.error("获取控制结果失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }
}
