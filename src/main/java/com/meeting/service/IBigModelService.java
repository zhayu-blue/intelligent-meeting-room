package com.meeting.service;

import java.util.List;
import java.util.Map;

/**
 * 大模型服务接口 - 接入通义千问API进行深度数据分析
 */
public interface IBigModelService {

    /**
     * 检查大模型是否启用
     */
    boolean isEnabled();

    /**
     * 检查API是否可用
     */
    boolean isApiAvailable();

    /**
     * 分析用户行为数据
     */
    Map<String, Object> analyzeUserBehavior(List<Map<String, Object>> userBehaviors);

    /**
     * 分析会议室使用数据
     */
    Map<String, Object> analyzeRoomUsage(List<Map<String, Object>> roomUsageData);

    /**
     * 生成推荐理由
     */
    String generateRecommendationReason(Map<String, Object> userProfile, Map<String, Object> roomInfo, Map<String, Object> context);

    /**
     * 预测会议室需求
     */
    Map<String, Object> predictRoomDemand(List<Map<String, Object>> historicalData);

    /**
     * 生成完整报告
     */
    Map<String, Object> generateDashboardReport(Map<String, Object> allAnalysisData);

    /**
     * 批量生成推荐理由
     */
    Map<String, Object> batchGenerateRecommendationReasons(List<Map<String, Object>> requests);
}
