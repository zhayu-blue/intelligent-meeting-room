package com.meeting.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.meeting.entity.UserBehavior;

import java.util.List;
import java.util.Map;

/**
 * 用户行为服务接口
 */
public interface IUserBehaviorService extends IService<UserBehavior> {
    
    /**
     * 记录用户行为
     * @param userId 用户ID
     * @param actionType 行为类型
     * @param targetId 目标ID
     * @param ipAddress IP地址
     */
    void recordUserBehavior(Long userId, String actionType, Long targetId, String ipAddress);
    
    /**
     * 获取用户行为列表
     * @param userId 用户ID
     * @param limit 限制数量
     * @return 行为列表
     */
    java.util.List<UserBehavior> getUserBehaviors(Long userId, Integer limit);
    
    /**
     * 获取用户行为统计
     * @param userId 用户ID
     * @return 统计信息
     */
    java.util.Map<String, Object> getUserBehaviorStats(Long userId);
    
    // 添加 BigModelController 需要的方法
    /**
     * 获取用于分析的用户行为数据
     */
    List<Map<String, Object>> getUserBehaviorForAnalysis(Long userId, int limit);
    
    /**
     * 获取会议室使用数据用于分析
     */
    List<Map<String, Object>> getRoomUsageForAnalysis(int days);
    
    /**
     * 获取历史数据用于预测
     */
    List<Map<String, Object>> getHistoricalDataForPrediction(int days);
    
    /**
     * 获取最近的用户行为数据
     */
    List<Map<String, Object>> getRecentUserBehaviors(int limit);
}
