package com.meeting.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.meeting.entity.DeviceControlLog;

import java.util.List;
import java.util.Map;

/**
 * 设备控制日志服务接口
 */
public interface IDeviceControlLogService {

    /**
     * 记录设备控制日志
     */
    void logDeviceControl(Long deviceId, Long userId, String userName, String controlType, 
                         String controlData, Integer result, String errorMessage, 
                         Integer statusBefore, Integer statusAfter, String ipAddress, 
                         String userAgent, Long executionTime);

    /**
     * 分页查询设备控制日志
     */
    IPage<DeviceControlLog> getControlLogPage(int page, int size, Long deviceId, Long userId, 
                                             String controlType, Integer result, String startDate, String endDate);

    /**
     * 获取设备控制日志列表
     */
    List<DeviceControlLog> getControlLogList(Long deviceId, Long userId, String controlType, 
                                             Integer result, String startDate, String endDate, int limit);

    /**
     * 获取设备控制统计
     */
    Map<String, Object> getControlStatistics(String startDate, String endDate, Long deviceId);

    /**
     * 获取用户控制统计
     */
    Map<String, Object> getUserControlStatistics(Long userId, String startDate, String endDate);

    /**
     * 获取设备控制趋势
     */
    List<Map<String, Object>> getControlTrend(String startDate, String endDate, String period);

    /**
     * 清理过期日志
     */
    boolean cleanExpiredLogs(int days);

    /**
     * 导出控制日志
     */
    void exportControlLogs(String startDate, String endDate, Long deviceId, Long userId, 
                          String controlType, Integer result, String filePath);

    /**
     * 获取最近的控制操作
     */
    List<DeviceControlLog> getRecentControls(int limit);

    /**
     * 获取失败的控制操作
     */
    List<DeviceControlLog> getFailedControls(String startDate, String endDate);

    /**
     * 获取设备控制详情
     */
    DeviceControlLog getControlLogById(Long id);

    /**
     * 批量记录日志
     */
    void batchLogDeviceControls(List<DeviceControlLog> logs);
}
