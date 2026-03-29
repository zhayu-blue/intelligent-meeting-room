package com.meeting.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户行为实体类
 */
@Data
@TableName("user_behavior")
public class UserBehavior {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 行为类型：view(浏览), click(点击), booking(预约), favorite(收藏)
     */
    private String behaviorType;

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
     * 会议室容量
     */
    private Integer capacity;

    /**
     * 具体动作：view-details, book, favorite, share等
     */
    private String action;

    /**
     * 参会人数（预约时使用）
     */
    private Integer attendeeCount;

    /**
     * 会议类型
     */
    private String meetingType;

    /**
     * 会议时长（分钟）
     */
    private Integer duration;

    /**
     * 会话ID
     */
    private String sessionId;

    /**
     * 用户代理
     */
    private String userAgent;

    /**
     * 页面来源
     */
    private String page;

    /**
     * IP地址
     */
    private String ipAddress;

    /**
     * 设备类型
     */
    private String deviceType;

    /**
     * 浏览器类型
     */
    private String browser;

    /**
     * 操作系统
     */
    private String os;

    /**
     * 行为发生时间
     */
    private LocalDateTime timestamp;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 删除标记
     */
    @TableLogic
    private Integer deleted;
}
