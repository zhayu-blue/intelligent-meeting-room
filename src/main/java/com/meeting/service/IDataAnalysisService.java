package com.meeting.service;

import java.util.Map;

/**
 * 数据分析服务接口
 */
public interface IDataAnalysisService {
    
    /**
     * 获取会议室使用率统计
     * @param timeRange 时间范围（day/week/month）
     * @return 使用率统计数据
     */
    Map<String, Object> getRoomUsageStatistics(String timeRange);
    
    /**
     * 获取预约高峰时段分析
     * @param timeRange 时间范围
     * @return 高峰时段数据
     */
    Map<String, Object> getPeakTimeAnalysis(String timeRange);
    
    /**
     * 获取设备使用频次统计
     * @param timeRange 时间范围
     * @return 设备使用统计
     */
    Map<String, Object> getDeviceUsageStatistics(String timeRange);
    
    /**
     * 获取用户活跃度统计
     * @param timeRange 时间范围
     * @return 用户活跃度数据
     */
    Map<String, Object> getUserActivityStatistics(String timeRange);
    
    /**
     * 获取故障率统计
     * @param timeRange 时间范围
     * @return 故障率数据
     */
    Map<String, Object> getFaultRateStatistics(String timeRange);
    
    /**
     * 获取会议室使用热力图数据
     * @param timeRange 时间范围
     * @return 热力图数据
     */
    Map<String, Object> getRoomUsageHeatmap(String timeRange);
    
    /**
     * 获取预约趋势分析
     * @param timeRange 时间范围
     * @return 趋势数据
     */
    Map<String, Object> getReservationTrendAnalysis(String timeRange);
    
    /**
     * 获取综合仪表板数据
     * @return 仪表板数据
     */
    Map<String, Object> getDashboardData();
    
    /**
     * 获取AI深度分析结果
     * @param analysisType 分析类型
     * @param data 分析数据
     * @return AI分析结果
     */
    Map<String, Object> getAIAnalysis(String analysisType, Map<String, Object> data);
}
