package com.meeting.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 设备控制日志实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("device_control_log")
public class DeviceControlLog {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 设备ID
     */
    @TableField("device_id")
    private Long deviceId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 用户名
     */
    @TableField("user_name")
    private String userName;

    /**
     * 控制类型
     */
    @TableField("control_type")
    private String controlType;

    /**
     * 控制数据
     */
    @TableField("control_data")
    private String controlData;

    /**
     * 控制结果
     */
    @TableField("result")
    private Integer result;

    /**
     * 错误信息
     */
    @TableField("error_message")
    private String errorMessage;

    /**
     * 设备状态变更前
     */
    @TableField("status_before")
    private Integer statusBefore;

    /**
     * 设备状态变更后
     */
    @TableField("status_after")
    private Integer statusAfter;

    /**
     * IP地址
     */
    @TableField("ip_address")
    private String ipAddress;

    /**
     * 用户代理
     */
    @TableField("user_agent")
    private String userAgent;

    /**
     * 执行时间(毫秒)
     */
    @TableField("execution_time")
    private Long executionTime;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 控制类型枚举
     */
    public enum ControlType {
        POWER_ON("power_on", "开启设备"),
        POWER_OFF("power_off", "关闭设备"),
        SET_VALUE("set_value", "设置数值"),
        SET_MODE("set_mode", "设置模式"),
        CONTROL("control", "综合控制"),
        HEARTBEAT("heartbeat", "心跳检测"),
        CONNECT("connect", "设备连接"),
        DISCONNECT("disconnect", "设备断开");

        private final String code;
        private final String description;

        ControlType(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }

        public static ControlType fromCode(String code) {
            for (ControlType type : values()) {
                if (type.code.equals(code)) {
                    return type;
                }
            }
            return CONTROL; // 默认值
        }
    }

    /**
     * 控制结果枚举
     */
    public enum ControlResult {
        SUCCESS(1, "成功"),
        FAILURE(0, "失败"),
        TIMEOUT(2, "超时"),
        DEVICE_OFFLINE(3, "设备离线"),
        PERMISSION_DENIED(4, "权限不足"),
        INVALID_PARAMETER(5, "参数无效");

        private final int code;
        private final String description;

        ControlResult(int code, String description) {
            this.code = code;
            this.description = description;
        }

        public int getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }

        public static ControlResult fromCode(int code) {
            for (ControlResult result : values()) {
                if (result.code == code) {
                    return result;
                }
            }
            return FAILURE; // 默认值
        }
    }
}
