package com.meeting.controller;

import com.meeting.annotation.TrackUserBehavior;
import com.meeting.common.Result;
import com.meeting.dto.DeviceControlDTO;
import com.meeting.dto.DeviceStatusDTO;
import com.meeting.entity.SmartDevice;
import com.meeting.service.IDeviceService;
import com.meeting.service.IWebSocketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/device")
@CrossOrigin
public class DeviceController {

    @Autowired
    private IDeviceService deviceService;

    @Autowired
    private IWebSocketService webSocketService;

    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<List<DeviceStatusDTO>> getAllDevices() {
        try {
            List<DeviceStatusDTO> devices = deviceService.getAllDevices();
            return Result.success(devices);
        } catch (Exception e) {
            log.error("获取设备列表失败", e);
            return Result.error("获取设备列表失败");
        }
    }

    @GetMapping("/room/{roomId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<List<DeviceStatusDTO>> getDevicesByRoomId(@PathVariable Long roomId) {
        try {
            List<DeviceStatusDTO> devices = deviceService.getDevicesByRoomId(roomId);
            return Result.success(devices);
        } catch (Exception e) {
            log.error("获取会议室设备失败", e);
            return Result.error("获取会议室设备失败");
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<DeviceStatusDTO> getDeviceById(@PathVariable Long id) {
        try {
            DeviceStatusDTO device = deviceService.getDeviceById(id);
            if (device == null) {
                return Result.error("设备不存在");
            }
            return Result.success(device);
        } catch (Exception e) {
            log.error("获取设备详情失败", e);
            return Result.error("获取设备详情失败");
        }
    }

    @PostMapping("/control")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @TrackUserBehavior("control_device")
    public Result<String> controlDevice(@Valid @RequestBody DeviceControlDTO controlDTO) {
        try {
            boolean success = deviceService.controlDevice(controlDTO);
            if (success) {
                return Result.success("设备控制成功");
            } else {
                return Result.error("设备控制失败");
            }
        } catch (Exception e) {
            log.error("设备控制失败", e);
            return Result.error("设备控制失败");
        }
    }

    @PostMapping("/{id}/turn-on")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<String> turnOnDevice(@PathVariable Long id) {
        try {
            boolean success = deviceService.turnOnDevice(id);
            if (success) {
                return Result.success("设备开启成功");
            } else {
                return Result.error("设备开启失败");
            }
        } catch (Exception e) {
            log.error("设备开启失败", e);
            return Result.error("设备开启失败");
        }
    }

    @PostMapping("/{id}/turn-off")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<String> turnOffDevice(@PathVariable Long id) {
        try {
            boolean success = deviceService.turnOffDevice(id);
            if (success) {
                return Result.success("设备关闭成功");
            } else {
                return Result.error("设备关闭失败");
            }
        } catch (Exception e) {
            log.error("设备关闭失败", e);
            return Result.error("设备关闭失败");
        }
    }

    @PutMapping("/{id}/value")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<String> setDeviceValue(@PathVariable Long id, @RequestParam Integer value) {
        try {
            boolean success = deviceService.setDeviceValue(id, value);
            if (success) {
                return Result.success("设备值设置成功");
            } else {
                return Result.error("设备值设置失败");
            }
        } catch (Exception e) {
            log.error("设备值设置失败", e);
            return Result.error("设备值设置失败");
        }
    }

    @PutMapping("/{id}/mode")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<String> setDeviceMode(@PathVariable Long id, @RequestParam String mode) {
        try {
            boolean success = deviceService.setDeviceMode(id, mode);
            if (success) {
                return Result.success("设备模式设置成功");
            } else {
                return Result.error("设备模式设置失败");
            }
        } catch (Exception e) {
            log.error("设备模式设置失败", e);
            return Result.error("设备模式设置失败");
        }
    }

    @GetMapping("/type/{deviceType}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<List<DeviceStatusDTO>> getDevicesByType(@PathVariable String deviceType) {
        try {
            List<DeviceStatusDTO> devices = deviceService.getDevicesByType(deviceType);
            return Result.success(devices);
        } catch (Exception e) {
            log.error("获取类型设备失败", e);
            return Result.error("获取类型设备失败");
        }
    }

    @GetMapping("/{id}/online")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<Boolean> checkDeviceOnline(@PathVariable Long id) {
        try {
            boolean online = deviceService.isDeviceOnline(id);
            return Result.success(online);
        } catch (Exception e) {
            log.error("检查设备在线状态失败", e);
            return Result.error("检查设备在线状态失败");
        }
    }

    @PostMapping("/broadcast/{deviceType}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> broadcastControl(
            @PathVariable String deviceType,
            @RequestParam Integer status,
            @RequestParam(required = false) Integer value) {
        try {
            List<DeviceStatusDTO> devices = deviceService.getDevicesByType(deviceType);
            int successCount = 0;

            for (DeviceStatusDTO device : devices) {
                DeviceControlDTO controlDTO = new DeviceControlDTO(
                        device.getId(), status, value, null);
                if (deviceService.controlDevice(controlDTO)) {
                    successCount++;
                }
            }

            return Result.success(String.format("广播控制完成，成功控制 %d/%d 个设备",
                    successCount, devices.size()));
        } catch (Exception e) {
            log.error("广播控制失败", e);
            return Result.error("广播控制失败");
        }
    }

    // ========== 设备管理API ==========

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> createDevice(@RequestBody SmartDevice device) {
        try {
            log.info("创建设备请求: {}", device);

            // 验证必要字段
            if (device.getDeviceName() == null || device.getDeviceName().trim().isEmpty()) {
                return Result.error("设备名称不能为空");
            }
            if (device.getDeviceType() == null || device.getDeviceType().trim().isEmpty()) {
                return Result.error("设备类型不能为空");
            }
            if (device.getRoomId() == null) {
                return Result.error("会议室不能为空");
            }

            boolean success = deviceService.createDevice(device);
            if (success) {
                return Result.success("设备创建成功");
            } else {
                return Result.error("设备创建失败");
            }
        } catch (Exception e) {
            log.error("设备创建失败", e);
            return Result.error("设备创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> updateDevice(@PathVariable Long id, @RequestBody SmartDevice device) {
        try {
            log.info("更新设备请求: id={}, device={}", id, device);

            device.setId(id);

            // 验证必要字段
            if (device.getDeviceName() == null || device.getDeviceName().trim().isEmpty()) {
                return Result.error("设备名称不能为空");
            }
            if (device.getDeviceType() == null || device.getDeviceType().trim().isEmpty()) {
                return Result.error("设备类型不能为空");
            }
            if (device.getRoomId() == null) {
                return Result.error("会议室不能为空");
            }

            boolean success = deviceService.updateDevice(device);
            if (success) {
                return Result.success("设备更新成功");
            } else {
                return Result.error("设备更新失败");
            }
        } catch (Exception e) {
            log.error("设备更新失败", e);
            return Result.error("设备更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> deleteDevice(@PathVariable Long id) {
        try {
            boolean success = deviceService.deleteDevice(id);
            if (success) {
                return Result.success("设备删除成功");
            } else {
                return Result.error("设备删除失败");
            }
        } catch (Exception e) {
            log.error("设备删除失败", e);
            return Result.error("设备删除失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}/online")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> setDeviceOnline(@PathVariable Long id) {
        try {
            log.info("设置设备在线: id={}", id);
            boolean success = deviceService.setDeviceOnline(id, 1);
            if (success) {
                return Result.success("设备已设置为在线");
            } else {
                return Result.error("设置设备在线失败");
            }
        } catch (Exception e) {
            log.error("设置设备在线失败", e);
            return Result.error("设置设备在线失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}/offline")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> setDeviceOffline(@PathVariable Long id) {
        try {
            log.info("设置设备离线: id={}", id);
            boolean success = deviceService.setDeviceOnline(id, 0);
            if (success) {
                return Result.success("设备已设置为离线");
            } else {
                return Result.error("设置设备离线失败");
            }
        } catch (Exception e) {
            log.error("设置设备离线失败", e);
            return Result.error("设置设备离线失败: " + e.getMessage());
        }
    }

    // ========== 实际设备连接接口 ==========

    @PostMapping("/{id}/heartbeat")
    public Result<String> deviceHeartbeat(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        try {
            log.info("设备心跳: id={}, data={}", id, data);
            // 更新设备在线状态和最后心跳时间
            boolean success = deviceService.updateDeviceHeartbeat(id, data);
            if (success) {
                return Result.success("心跳更新成功");
            } else {
                return Result.error("心跳更新失败");
            }
        } catch (Exception e) {
            log.error("设备心跳处理失败", e);
            return Result.error("心跳处理失败: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/connect")
    public Result<String> deviceConnect(@PathVariable Long id, @RequestBody Map<String, Object> connectInfo) {
        try {
            log.info("设备连接: id={}, connectInfo={}", id, connectInfo);
            // 处理设备连接请求
            boolean success = deviceService.deviceConnect(id, connectInfo);
            if (success) {
                return Result.success("设备连接成功");
            } else {
                return Result.error("设备连接失败");
            }
        } catch (Exception e) {
            log.error("设备连接处理失败", e);
            return Result.error("设备连接失败: " + e.getMessage());
        }
    }
}
