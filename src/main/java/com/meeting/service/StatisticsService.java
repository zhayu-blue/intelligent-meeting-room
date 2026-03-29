package com.meeting.service;

/**
 * 统计分析服务接口
 */
public interface StatisticsService {

    /**
     * 获取统计数据概览
     */
    Object getStatisticsOverview();

    /**
     * 获取会议室使用统计
     */
    Object getRoomUsageStatistics(String timeDimension, String startDate, String endDate);

    /**
     * 获取预约趋势数据
     */
    Object getReservationTrend(Integer days, String timeDimension);

    /**
     * 获取设备使用统计
     */
    Object getDeviceUsageStatistics();

    /**
     * 获取用户活跃度统计
     */
    Object getUserActivityStatistics(Integer days);

    /**
     * 获取热力图数据
     */
    Object getHeatmapData();

    /**
     * 获取时段分布统计
     */
    Object getTimeSlotDistribution();

    /**
     * 导出统计数据
     */
    String exportStatistics(String timeDimension, String startDate, String endDate);
}
