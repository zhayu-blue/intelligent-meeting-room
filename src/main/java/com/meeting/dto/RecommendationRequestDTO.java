package com.meeting.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 推荐请求DTO
 */
@Data
public class RecommendationRequestDTO {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 参会人数
     */
    private Integer attendeeCount;
    
    /**
     * 会议开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 会议结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 会议主题
     */
    private String meetingTitle;
    
    /**
     * 会议描述
     */
    private String meetingDescription;
    
    /**
     * 所需设备关键词
     */
    private List<String> requiredEquipment;
    
    /**
     * 期望位置关键词
     */
    private List<String> preferredLocations;
    
    /**
     * 推荐数量限制
     */
    private Integer limit = 5;
    
    /**
     * 是否只推荐可用会议室
     */
    private Boolean availableOnly = true;
    
    /**
     * 排序方式: score-推荐分数, capacity-容量, availability-可用性
     */
    private String sortBy = "score";
}
