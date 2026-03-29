package com.meeting.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;

@Data
public class DeviceControlDTO {

    @NotNull(message = "设备ID不能为空")
    private Long deviceId;

    private String command;

    @NotNull(message = "开关状态不能为空")
    private Integer status;

    @Min(value = 0, message = "设备值不能小于0")
    @Max(value = 100, message = "设备值不能大于100")
    private Integer value;

    private String mode;

    public DeviceControlDTO() {}

    public DeviceControlDTO(Long deviceId, Integer status) {
        this.deviceId = deviceId;
        this.status = status;
    }

    public DeviceControlDTO(Long deviceId, Integer status, Integer value) {
        this.deviceId = deviceId;
        this.status = status;
        this.value = value;
    }

    public DeviceControlDTO(Long deviceId, Integer status, Integer value, String mode) {
        this.deviceId = deviceId;
        this.status = status;
        this.value = value;
        this.mode = mode;
    }
}
