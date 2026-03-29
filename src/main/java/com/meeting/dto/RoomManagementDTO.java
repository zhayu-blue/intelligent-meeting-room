package com.meeting.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import java.util.List;

@Data
public class RoomManagementDTO {

    @NotBlank(message = "会议室名称不能为空")
    private String roomName;

    @NotBlank(message = "会议室位置不能为空")
    private String location;

    @Min(value = 1, message = "容量至少为1人")
    @Max(value = 200, message = "容量不能超过200人")
    private Integer capacity;

    private String equipment;

    private Integer status = 1; // 默认启用

    // 自动创建设备配置
    private Boolean autoCreateDevices = true;

    // 从数据库选择的设备类型代码列表
    private List<String> selectedDeviceTypes;

    // 兼容性：保留旧的设备配置方式
    private DeviceConfig deviceConfig;

    @Data
    public static class DeviceConfig {
        private Boolean hasLight = true;      // 是否有灯光
        private Boolean hasProjector = true;  // 是否有投影仪
        private Boolean hasWhiteboard = true; // 是否有白板
        private Boolean hasAc = false;        // 是否有空调
        private Boolean hasCurtain = false;   // 是否有窗帘
    }

    public RoomManagementDTO() {}

    public RoomManagementDTO(String roomName, String location, Integer capacity) {
        this.roomName = roomName;
        this.location = location;
        this.capacity = capacity;
        this.status = 1;
        this.autoCreateDevices = true;
    }

    public RoomManagementDTO(String roomName, String location, Integer capacity, String equipment) {
        this.roomName = roomName;
        this.location = location;
        this.capacity = capacity;
        this.equipment = equipment;
        this.status = 1;
        this.autoCreateDevices = true;
    }
}
