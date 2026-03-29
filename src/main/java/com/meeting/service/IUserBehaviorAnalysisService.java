package com.meeting.service;

import com.meeting.dto.UserPreferenceDTO;
import com.meeting.dto.UserBehaviorAnalysisDTO;

import java.util.List;
import java.util.Map;

/**
 * 用户行为分析服务接口
 */
public interface IUserBehaviorAnalysisService {
    
    /**
     * 分析用户偏好
     * @param userId 用户ID
     * @return 用户偏好数据
     */
    UserPreferenceDTO analyzeUserPreference(Long userId);
    
    /**
     * 获取用户行为统计
     * @param userId 用户ID
     * @return 行为统计数据
     */
    UserBehaviorAnalysisDTO getUserBehaviorAnalysis(Long userId);
    
    /**
     * 获取用户会议室偏好
     * @param userId 用户ID
     * @return 会议室偏好列表
     */
    Map<String, Object> getUserRoomPreferences(Long userId);
    
    /**
     * 获取用户时间段偏好
     * @param userId 用户ID
     * @return 时间段偏好数据
     */
    Map<String, Object> getUserTimePreferences(Long userId);
    
    /**
     * 获取用户设备需求偏好
     * @param userId 用户ID
     * @return 设备需求偏好
     */
    Map<String, Object> getUserDevicePreferences(Long userId);
    
    /**
     * 记录用户行为
     * @param userId 用户ID
     * @param actionType 行为类型
     * @param targetId 目标ID
     * @param metadata 元数据
     */
    void recordUserBehavior(Long userId, String actionType, Long targetId, Map<String, Object> metadata);
    
    /**
     * 获取用户活跃度评分
     * @param userId 用户ID
     * @return 活跃度评分
     */
    double getUserActivityScore(Long userId);
    
    /**
     * 获取用户使用模式
     * @param userId 用户ID
     * @return 使用模式数据
     */
    Map<String, Object> getUserUsagePattern(Long userId);
}
