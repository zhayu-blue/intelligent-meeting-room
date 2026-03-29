package com.meeting.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 用户偏好DTO
 */
@Data
public class UserPreferenceDTO {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 偏好的会议室ID列表
     */
    private List<Long> preferredRoomIds;
    
    /**
     * 偏好的楼层
     */
    private String preferredFloor;
    
    /**
     * 偏好的会议室容量
     */
    private Integer preferredCapacity;
    
    /**
     * 偏好的时间段
     */
    private List<String> preferredTimeSlots;
    
    /**
     * 偏好的设备类型
     */
    private List<String> preferredDeviceTypes;
    
    /**
     * 会议类型偏好
     */
    private Map<String, Double> meetingTypePreferences;
    
    /**
     * 预约频率（每周次数）
     */
    private Double bookingFrequency;
    
    /**
     * 平均会议时长
     */
    private Double averageMeetingDuration;
    
    /**
     * 活跃度评分
     */
    private Double activityScore;
    
    /**
     * 使用模式
     */
    private Map<String, Object> usagePattern;
    
    /**
     * 最后更新时间
     */
    private String lastUpdateTime;
}
