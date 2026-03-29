package com.meeting.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 故障上报实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("fault_report")
public class FaultReport {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 会议室ID
     */
    @TableField("room_id")
    private Long roomId;

    /**
     * 会议室名称
     */
    @TableField("room_name")
    private String roomName;

    /**
     * 设备ID（可选）
     */
    @TableField("device_id")
    private Long deviceId;

    /**
     * 设备名称
     */
    @TableField("device_name")
    private String deviceName;

    /**
     * 故障类型：1-设备故障，2-网络问题，3-电源问题，4-其他
     */
    @TableField("fault_type")
    private Integer faultType;

    /**
     * 故障描述
     */
    @TableField("fault_description")
    private String faultDescription;

    /**
     * 上报人ID
     */
    @TableField("reporter_id")
    private Long reporterId;

    /**
     * 上报人姓名
     */
    @TableField("reporter_name")
    private String reporterName;

    /**
     * 上报人联系方式
     */
    @TableField("reporter_contact")
    private String reporterContact;

    /**
     * 故障状态：1-待处理，2-处理中，3-已解决，4-已关闭
     */
    @TableField("status")
    private Integer status;

    /**
     * 处理人ID
     */
    @TableField("handler_id")
    private Long handlerId;

    /**
     * 处理人姓名
     */
    @TableField("handler_name")
    private String handlerName;

    /**
     * 处理时间
     */
    @TableField("handle_time")
    private LocalDateTime handleTime;

    /**
     * 处理说明
     */
    @TableField("handle_description")
    private String handleDescription;

    /**
     * 故障图片（多个，用逗号分隔）
     */
    @TableField("fault_images")
    private String faultImages;

    /**
     * 紧急程度：1-低，2-中，3-高，4-紧急
     */
    @TableField("urgency_level")
    private Integer urgencyLevel;

    /**
     * 预计修复时间
     */
    @TableField("estimated_fix_time")
    private LocalDateTime estimatedFixTime;

    /**
     * 实际修复时间
     */
    @TableField("actual_fix_time")
    private LocalDateTime actualFixTime;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;

    // 故障类型枚举
    public enum FaultType {
        DEVICE_FAULT(1, "设备故障"),
        NETWORK_ISSUE(2, "网络问题"),
        POWER_ISSUE(3, "电源问题"),
        OTHER(4, "其他");

        private final int code;
        private final String description;

        FaultType(int code, String description) {
            this.code = code;
            this.description = description;
        }

        public int getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }
    }

    // 故障状态枚举
    public enum FaultStatus {
        PENDING(1, "待处理"),
        PROCESSING(2, "处理中"),
        RESOLVED(3, "已解决"),
        CLOSED(4, "已关闭");

        private final int code;
        private final String description;

        FaultStatus(int code, String description) {
            this.code = code;
            this.description = description;
        }

        public int getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }
    }

    // 紧急程度枚举
    public enum UrgencyLevel {
        LOW(1, "低"),
        MEDIUM(2, "中"),
        HIGH(3, "高"),
        URGENT(4, "紧急");

        private final int code;
        private final String description;

        UrgencyLevel(int code, String description) {
            this.code = code;
            this.description = description;
        }

        public int getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }
    }
}
