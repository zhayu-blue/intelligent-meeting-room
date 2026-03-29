package com.meeting.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 会议室推荐DTO
 */
@Data
public class RoomRecommendationDTO {
    
    /**
     * 会议室ID
     */
    private Long roomId;
    
    /**
     * 会议室名称
     */
    private String roomName;
    
    /**
     * 会议室位置
     */
    private String location;
    
    /**
     * 容量
     */
    private Integer capacity;
    
    /**
     * 设备描述
     */
    private String equipment;
    
    /**
     * 推荐分数 (0-100)
     */
    private Double recommendationScore;
    
    /**
     * 推荐理由
     */
    private String recommendationReason;
    
    /**
     * 匹配度详情
     */
    private MatchDetails matchDetails;
    
    /**
     * 下一个可用时间
     */
    private LocalDateTime nextAvailableTime;
    
    /**
     * 今日可用时段数
     */
    private Integer availableSlotsToday;
    
    /**
     * 用户历史使用次数
     */
    private Integer userHistoryCount;
    
    /**
     * 匹配度详情
     */
    @Data
    public static class MatchDetails {
        /**
         * 容量匹配分数 (0-100)
         */
        private Double capacityScore;
        
        /**
         * 设备匹配分数 (0-100)
         */
        private Double equipmentScore;
        
        /**
         * 时间可用性分数 (0-100)
         */
        private Double availabilityScore;
        
        /**
         * 历史偏好分数 (0-100)
         */
        private Double historyScore;
        
        /**
         * 位置偏好分数 (0-100)
         */
        private Double locationScore;
        
        /**
         * 容量是否合适
         */
        private Boolean isCapacitySuitable;
        
        /**
         * 设备是否满足需求
         */
        private Boolean isEquipmentSuitable;
    }
}
