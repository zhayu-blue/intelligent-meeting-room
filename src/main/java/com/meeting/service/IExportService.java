package com.meeting.service;

import javax.servlet.http.HttpServletResponse;
import java.util.Map;

/**
 * 数据导出服务接口
 */
public interface IExportService {

    /**
     * 导出用户数据
     */
    void exportUsers(HttpServletResponse response, String startDate, String endDate, String userType, String status);

    /**
     * 导出预约数据
     */
    void exportReservations(HttpServletResponse response, String startDate, String endDate, Long roomId, Long userId, String status);

    /**
     * 导出设备数据
     */
    void exportDevices(HttpServletResponse response, String deviceType, String status, Long roomId);

    /**
     * 导出故障报告数据
     */
    void exportFaultReports(HttpServletResponse response, String startDate, String endDate, Integer status, Integer faultType);

    /**
     * 导出统计数据
     */
    void exportStatistics(HttpServletResponse response, String type, String startDate, String endDate);

    /**
     * 获取导出任务状态
     */
    Map<String, Object> getExportStatus(String taskId);

    /**
     * 获取可导出的数据类型
     */
    Map<String, Object> getExportTypes();
}
