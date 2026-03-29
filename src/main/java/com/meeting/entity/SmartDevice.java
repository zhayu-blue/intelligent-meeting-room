package com.meeting.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("smart_device")
public class SmartDevice {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("device_name")
    private String deviceName;

    @TableField("device_type")
    private String deviceType;

    @TableField("room_id")
    private Long roomId;

    @TableField("image_url")
    private String imageUrl;

    @TableField("status")
    private Integer status;

    @TableField("value")
    private Integer value;

    @TableField("mode")
    private String mode;

    @TableField("online")
    private Integer online;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    @TableField("deleted")
    private Integer deleted;

    public enum DeviceType {
        LIGHT("light", "灯光"),
        WHITEBOARD("whiteboard", "白板"),
        PROJECTOR("projector", "投影仪"),
        AC("ac", "空调"),
        CURTAIN("curtain", "窗帘");

        private final String code;
        private final String name;

        DeviceType(String code, String name) {
            this.code = code;
            this.name = name;
        }

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }

        public static DeviceType getByCode(String code) {
            for (DeviceType type : values()) {
                if (type.code.equals(code)) {
                    return type;
                }
            }
            return null;
        }
    }

    public enum DeviceMode {
        MANUAL("manual", "手动"),
        AUTO("auto", "自动");

        private final String code;
        private final String name;

        DeviceMode(String code, String name) {
            this.code = code;
            this.name = name;
        }

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }

        public static DeviceMode getByCode(String code) {
            for (DeviceMode mode : values()) {
                if (mode.code.equals(code)) {
                    return mode;
                }
            }
            return null;
        }
    }

    public enum DeviceStatus {
        OFF(0, "关闭"),
        ON(1, "开启");

        private final Integer code;
        private final String name;

        DeviceStatus(Integer code, String name) {
            this.code = code;
            this.name = name;
        }

        public Integer getCode() {
            return code;
        }

        public String getName() {
            return name;
        }

        public static DeviceStatus getByCode(Integer code) {
            for (DeviceStatus status : values()) {
                if (status.code.equals(code)) {
                    return status;
                }
            }
            return null;
        }
    }

    public enum OnlineStatus {
        OFFLINE(0, "离线"),
        ONLINE(1, "在线");

        private final Integer code;
        private final String name;

        OnlineStatus(Integer code, String name) {
            this.code = code;
            this.name = name;
        }

        public Integer getCode() {
            return code;
        }

        public String getName() {
            return name;
        }

        public static OnlineStatus getByCode(Integer code) {
            for (OnlineStatus status : values()) {
                if (status.code.equals(code)) {
                    return status;
                }
            }
            return null;
        }
    }
}
