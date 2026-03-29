package com.meeting.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 用户行为分析DTO
 */
@Data
public class UserBehaviorAnalysisDTO {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 总操作次数
     */
    private Integer totalActions;
    
    /**
     * 预约操作次数
     */
    private Integer reservationActions;
    
    /**
     * 设备控制次数
     */
    private Integer deviceControlActions;
    
    /**
     * 故障上报次数
     */
    private Integer faultReportActions;
    
    /**
     * 最近操作时间
     */
    private String lastActionTime;
    
    /**
     * 操作频率分布
     */
    private Map<String, Integer> actionFrequency;
    
    /**
     * 时间段分布
     */
    private Map<String, Integer> timeSlotDistribution;
    
    /**
     * 活跃天数
     */
    private Integer activeDays;
    
    /**
     * 活跃度评分
     */
    private Double activityScore;
    
    /**
     * 行为模式
     */
    private Map<String, Object> behaviorPattern;
    
    /**
     * 偏好分析
     */
    private Map<String, Object> preferenceAnalysis;
}
