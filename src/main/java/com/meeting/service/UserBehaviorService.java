package com.meeting.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.meeting.entity.UserBehavior;
import java.util.List;
import java.util.Map;

/**
 * 用户行为服务接口
 */
public interface UserBehaviorService extends IService<UserBehavior> {

    /**
     * 记录用户行为
     */
    void trackBehavior(UserBehavior behavior);

    /**
     * 获取用户行为历史
     */
    List<UserBehavior> getUserBehaviorHistory(Long userId, int limit);

    /**
     * 生成用户画像
     */
    Map<String, Object> generateUserProfile(Long userId);

    /**
     * 获取协同过滤推荐
     */
    List<Map<String, Object>> getCollaborativeRecommendations(Long userId, int limit);

    /**
     * 获取热门会议室
     */
    List<Map<String, Object>> getPopularRooms(int limit);

    /**
     * 获取用户偏好分析
     */
    Map<String, Object> getUserPreferences(Long userId);

    /**
     * 计算用户相似度
     */
    double calculateUserSimilarity(Long userA, Long userB);

    /**
     * 计算会议室相似度
     */
    double calculateRoomSimilarity(Long roomA, Long roomB);

    /**
     * 获取相似用户
     */
    List<Long> getSimilarUsers(Long userId, int limit);

    /**
     * 获取用户偏好容量
     */
    Integer getPreferredCapacity(Long userId);

    /**
     * 获取用户偏好位置
     */
    List<String> getPreferredLocations(Long userId);

    /**
     * 获取用户偏好会议室
     */
    List<Long> getPreferredRooms(Long userId);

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
    /**
     * 获取趋势数据（用于图表）
     */
    List<Map<String, Object>> getTrendData(int days);
}
