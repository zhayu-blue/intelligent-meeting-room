package com.meeting.service;

import com.meeting.dto.RoomManagementDTO;
import com.meeting.entity.MeetingRoom;
import com.meeting.entity.SmartDevice;

import java.util.List;

public interface RoomManagementService {

    /**
     * 创建会议室并自动识别设备
     */
    boolean createRoomWithDevices(RoomManagementDTO roomDTO);

    /**
     * 更新会议室信息
     */
    boolean updateRoom(Long roomId, RoomManagementDTO roomDTO);

    /**
     * 删除会议室（软删除）
     */
    boolean deleteRoom(Long roomId);

    /**
     * 获取会议室详情
     */
    MeetingRoom getRoomById(Long roomId);

    /**
     * 获取所有会议室
     */
    List<MeetingRoom> getAllRooms();

    /**
     * 为会议室自动创建设备
     */
    boolean autoCreateDevicesForRoom(Long roomId, RoomManagementDTO.DeviceConfig deviceConfig);

    /**
     * 删除会议室相关的所有设备
     */
    boolean deleteDevicesByRoomId(Long roomId);

    /**
     * 获取会议室的设备列表
     */
    List<SmartDevice> getRoomDevices(Long roomId);
}
