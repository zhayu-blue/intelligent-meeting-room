package com.meeting.dto;

import com.meeting.entity.SmartDevice;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DeviceStatusDTO {

    private Long id;
    private String deviceName;
    private String deviceType;
    private String deviceTypeName;
    private Long roomId;
    private String roomName;
    private Integer status;
    private String statusName;
    private Integer value;
    private String mode;
    private String modeName;
    private Integer online;
    private String onlineName;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public DeviceStatusDTO() {}

    public static DeviceStatusDTO fromEntity(SmartDevice device, String roomName) {
        DeviceStatusDTO dto = new DeviceStatusDTO();
        dto.setId(device.getId());
        dto.setDeviceName(device.getDeviceName());
        dto.setDeviceType(device.getDeviceType());
        dto.setDeviceTypeName(SmartDevice.DeviceType.getByCode(device.getDeviceType()) != null ? 
            SmartDevice.DeviceType.getByCode(device.getDeviceType()).getName() : device.getDeviceType());
        dto.setRoomId(device.getRoomId());
        dto.setRoomName(roomName);
        dto.setStatus(device.getStatus());
        dto.setStatusName(SmartDevice.DeviceStatus.getByCode(device.getStatus()) != null ? 
            SmartDevice.DeviceStatus.getByCode(device.getStatus()).getName() : "未知");
        dto.setValue(device.getValue());
        dto.setMode(device.getMode());
        dto.setModeName(SmartDevice.DeviceMode.getByCode(device.getMode()) != null ? 
            SmartDevice.DeviceMode.getByCode(device.getMode()).getName() : device.getMode());
        dto.setOnline(device.getOnline());
        dto.setOnlineName(SmartDevice.OnlineStatus.getByCode(device.getOnline()) != null ? 
            SmartDevice.OnlineStatus.getByCode(device.getOnline()).getName() : "未知");
        dto.setCreateTime(device.getCreateTime());
        dto.setUpdateTime(device.getUpdateTime());
        return dto;
    }
}
