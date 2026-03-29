package com.meeting.controller;

import com.meeting.common.Result;
import com.meeting.dto.RoomManagementDTO;
import com.meeting.entity.MeetingRoom;
import com.meeting.entity.SmartDevice;
import com.meeting.service.RoomManagementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/room-management")
@CrossOrigin
public class RoomManagementController {

    @Autowired
    private RoomManagementService roomManagementService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> createRoomWithDevices(@Valid @RequestBody RoomManagementDTO roomDTO) {
        try {
            boolean success = roomManagementService.createRoomWithDevices(roomDTO);
            if (success) {
                return Result.success("会议室创建成功，设备已自动识别");
            } else {
                return Result.error("会议室创建失败");
            }
        } catch (Exception e) {
            log.error("创建会议室失败", e);
            return Result.error("创建会议室失败");
        }
    }

    @PutMapping("/{roomId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> updateRoom(@PathVariable Long roomId, @Valid @RequestBody RoomManagementDTO roomDTO) {
        try {
            boolean success = roomManagementService.updateRoom(roomId, roomDTO);
            if (success) {
                return Result.success("会议室更新成功");
            } else {
                return Result.error("会议室更新失败");
            }
        } catch (Exception e) {
            log.error("更新会议室失败", e);
            return Result.error("更新会议室失败");
        }
    }

    @DeleteMapping("/{roomId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> deleteRoom(@PathVariable Long roomId) {
        try {
            boolean success = roomManagementService.deleteRoom(roomId);
            if (success) {
                return Result.success("会议室删除成功，相关设备已清理");
            } else {
                return Result.error("会议室删除失败");
            }
        } catch (Exception e) {
            log.error("删除会议室失败", e);
            return Result.error("删除会议室失败");
        }
    }

    @GetMapping("/{roomId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<MeetingRoom> getRoomById(@PathVariable Long roomId) {
        try {
            MeetingRoom room = roomManagementService.getRoomById(roomId);
            if (room == null) {
                return Result.error("会议室不存在");
            }
            return Result.success(room);
        } catch (Exception e) {
            log.error("获取会议室详情失败", e);
            return Result.error("获取会议室详情失败");
        }
    }

    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<List<MeetingRoom>> getAllRooms() {
        try {
            List<MeetingRoom> rooms = roomManagementService.getAllRooms();
            return Result.success(rooms);
        } catch (Exception e) {
            log.error("获取会议室列表失败", e);
            return Result.error("获取会议室列表失败");
        }
    }

    @GetMapping("/{roomId}/devices")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<List<SmartDevice>> getRoomDevices(@PathVariable Long roomId) {
        try {
            List<SmartDevice> devices = roomManagementService.getRoomDevices(roomId);
            return Result.success(devices);
        } catch (Exception e) {
            log.error("获取会议室设备失败", e);
            return Result.error("获取会议室设备失败");
        }
    }

    @PostMapping("/{roomId}/auto-create-devices")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> autoCreateDevices(@PathVariable Long roomId, 
                                           @RequestBody RoomManagementDTO.DeviceConfig deviceConfig) {
        try {
            boolean success = roomManagementService.autoCreateDevicesForRoom(roomId, deviceConfig);
            if (success) {
                return Result.success("设备自动创建成功");
            } else {
                return Result.error("设备自动创建失败");
            }
        } catch (Exception e) {
            log.error("自动创建设备失败", e);
            return Result.error("自动创建设备失败");
        }
    }

    @DeleteMapping("/{roomId}/devices")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> deleteRoomDevices(@PathVariable Long roomId) {
        try {
            boolean success = roomManagementService.deleteDevicesByRoomId(roomId);
            if (success) {
                return Result.success("会议室设备删除成功");
            } else {
                return Result.error("会议室设备删除失败");
            }
        } catch (Exception e) {
            log.error("删除会议室设备失败", e);
            return Result.error("删除会议室设备失败");
        }
    }
}
