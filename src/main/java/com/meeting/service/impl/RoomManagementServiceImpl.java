package com.meeting.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.meeting.dto.RoomManagementDTO;
import com.meeting.entity.DeviceType;
import com.meeting.entity.MeetingReservation;
import com.meeting.entity.MeetingRoom;
import com.meeting.entity.SmartDevice;
import com.meeting.mapper.MeetingRoomMapper;
import com.meeting.mapper.SmartDeviceMapper;
import com.meeting.service.DeviceTypeService;
import com.meeting.service.RoomManagementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class RoomManagementServiceImpl implements RoomManagementService {
    @Autowired
    private MeetingRoomMapper meetingRoomMapper;

    @Autowired
    private SmartDeviceMapper smartDeviceMapper;

    @Autowired
    private DeviceTypeService deviceTypeService;

    @Override
    @Transactional
    public boolean createRoomWithDevices(RoomManagementDTO roomDTO) {
        try {
            // 1. 创建会议室
            MeetingRoom room = new MeetingRoom();
            room.setRoomName(roomDTO.getRoomName());
            room.setLocation(roomDTO.getLocation());
            room.setCapacity(roomDTO.getCapacity());
            room.setEquipment(roomDTO.getEquipment());
            room.setStatus(roomDTO.getStatus());

            int result = meetingRoomMapper.insert(room);
            if (result <= 0) {
                log.error("创建会议室失败");
                return false;
            }

            log.info("会议室创建成功: roomId={}, roomName={}", room.getId(), room.getRoomName());

            // 2. 根据选择的设备类型创建设备
            if (roomDTO.getAutoCreateDevices() != null && roomDTO.getAutoCreateDevices() && 
                roomDTO.getSelectedDeviceTypes() != null && !roomDTO.getSelectedDeviceTypes().isEmpty()) {
                
                boolean devicesCreated = createDevicesFromTypes(room.getId(), roomDTO.getSelectedDeviceTypes());
                if (devicesCreated) {
                    log.info("会议室设备创建成功: roomId={}", room.getId());
                } else {
                    log.warn("会议室设备创建失败，但会议室创建成功: roomId={}", room.getId());
                }
            }

            return true;
        } catch (Exception e) {
            log.error("创建会议室失败", e);
            return false;
        }
    }

    @Override
    public boolean updateRoom(Long roomId, RoomManagementDTO roomDTO) {
        try {
            MeetingRoom room = meetingRoomMapper.selectById(roomId);
            if (room == null || room.getDeleted() == 1) {
                log.warn("会议室不存在或已删除: roomId={}", roomId);
                return false;
            }

            room.setRoomName(roomDTO.getRoomName());
            room.setLocation(roomDTO.getLocation());
            room.setCapacity(roomDTO.getCapacity());
            room.setEquipment(roomDTO.getEquipment());
            room.setStatus(roomDTO.getStatus());

            int result = meetingRoomMapper.updateById(room);
            return result > 0;
        } catch (Exception e) {
            log.error("更新会议室失败", e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean deleteRoom(Long roomId) {
        try {
            // 1. 检查会议室是否存在
            MeetingRoom room = meetingRoomMapper.selectById(roomId);
            if (room == null || room.getDeleted() == 1) {
                log.warn("会议室不存在或已删除: roomId={}", roomId);
                return false;
            }

            // 2. 检查是否有未完成的预约
            // 这里可以添加检查逻辑，如果有未完成的预约则不允许删除

            // 3. 删除会议室（软删除）
            room.setDeleted(1);
            int roomResult = meetingRoomMapper.updateById(room);

            // 4. 删除相关设备（软删除）
            boolean devicesDeleted = deleteDevicesByRoomId(roomId);

            log.info("会议室删除完成: roomId={}, roomDeleted={}, devicesDeleted={}", 
                roomId, roomResult > 0, devicesDeleted);

            return roomResult > 0;
        } catch (Exception e) {
            log.error("删除会议室失败", e);
            return false;
        }
    }

    @Override
    public MeetingRoom getRoomById(Long roomId) {
        MeetingRoom room = meetingRoomMapper.selectById(roomId);
        if (room != null && room.getDeleted() == 0) {
            return room;
        }
        return null;
    }

    @Override
    public List<MeetingRoom> getAllRooms() {
        QueryWrapper<MeetingRoom> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("deleted", 0).orderByAsc("id");
        return meetingRoomMapper.selectList(queryWrapper);
    }

    @Override
    @Transactional
    public boolean autoCreateDevicesForRoom(Long roomId, RoomManagementDTO.DeviceConfig deviceConfig) {
        try {
            if (deviceConfig == null) {
                deviceConfig = new RoomManagementDTO.DeviceConfig();
            }

            int createdCount = 0;

            // 创建灯光设备
            if (deviceConfig.getHasLight() != null && deviceConfig.getHasLight()) {
                SmartDevice lightDevice = createDevice(roomId, "light", "灯光");
                if (smartDeviceMapper.insert(lightDevice) > 0) {
                    createdCount++;
                }
            }

            // 创建投影仪设备
            if (deviceConfig.getHasProjector() != null && deviceConfig.getHasProjector()) {
                SmartDevice projectorDevice = createDevice(roomId, "projector", "投影仪");
                if (smartDeviceMapper.insert(projectorDevice) > 0) {
                    createdCount++;
                }
            }

            // 创建白板设备
            if (deviceConfig.getHasWhiteboard() != null && deviceConfig.getHasWhiteboard()) {
                SmartDevice whiteboardDevice = createDevice(roomId, "whiteboard", "白板");
                if (smartDeviceMapper.insert(whiteboardDevice) > 0) {
                    createdCount++;
                }
            }

            // 创建空调设备
            if (deviceConfig.getHasAc() != null && deviceConfig.getHasAc()) {
                SmartDevice acDevice = createDevice(roomId, "ac", "空调");
                if (smartDeviceMapper.insert(acDevice) > 0) {
                    createdCount++;
                }
            }

            // 创建窗帘设备
            if (deviceConfig.getHasCurtain() != null && deviceConfig.getHasCurtain()) {
                SmartDevice curtainDevice = createDevice(roomId, "curtain", "窗帘");
                if (smartDeviceMapper.insert(curtainDevice) > 0) {
                    createdCount++;
                }
            }

            log.info("会议室设备自动创建完成: roomId={}, 创建设备数量={}", roomId, createdCount);
            return createdCount > 0;

        } catch (Exception e) {
            log.error("自动创建设备失败", e);
            return false;
        }
    }
    @Override
    @Transactional
    public boolean deleteDevicesByRoomId(Long roomId) {
        try {
            QueryWrapper<SmartDevice> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("room_id", roomId);

            SmartDevice updateDevice = new SmartDevice();
            updateDevice.setDeleted(1);

            int result = smartDeviceMapper.update(updateDevice, queryWrapper);
            log.info("会议室设备删除完成：roomId={}, 删除设备数量={}", roomId, result);

            return result >= 0;
        } catch (Exception e) {
            log.error("删除会议室设备失败", e);
            return false;
        }
    }

    @Override
    public List<SmartDevice> getRoomDevices(Long roomId) {
        QueryWrapper<SmartDevice> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("room_id", roomId).eq("deleted", 0).orderByAsc("device_type");
        return smartDeviceMapper.selectList(queryWrapper);
    }

    /**
     * 根据设备类型列表创建设备
     */
    private boolean createDevicesFromTypes(Long roomId, List<String> deviceTypeCodes) {
        try {
            int createdCount = 0;
            
            for (String typeCode : deviceTypeCodes) {
                DeviceType deviceType = deviceTypeService.getDeviceTypeByCode(typeCode);
                if (deviceType != null) {
                    SmartDevice device = createDeviceFromType(roomId, deviceType);
                    if (smartDeviceMapper.insert(device) > 0) {
                        createdCount++;
                    }
                } else {
                    log.warn("设备类型不存在: {}", typeCode);
                }
            }
            
            log.info("根据设备类型创建设备完成: roomId={}, 创建设备数量={}", roomId, createdCount);
            return createdCount > 0;
            
        } catch (Exception e) {
            log.error("根据设备类型创建设备失败", e);
            return false;
        }
    }

    /**
     * 根据设备类型创建设备
     */
    private SmartDevice createDeviceFromType(Long roomId, DeviceType deviceType) {
        SmartDevice device = new SmartDevice();
        
        // 获取会议室名称用于设备命名
        MeetingRoom room = meetingRoomMapper.selectById(roomId);
        String roomName = room != null ? room.getRoomName() : "未知会议室";
        
        device.setDeviceName(roomName + "-" + deviceType.getTypeName());
        device.setDeviceType(deviceType.getTypeCode());
        device.setRoomId(roomId);
        device.setStatus(0); // 默认关闭
        device.setOnline(1); // 默认在线
        
        // 设置默认值和模式
        device.setValue(deviceType.getDefaultValue());
        
        // 根据设备类型设置默认模式
        String[] modes = deviceType.getSupportModes().split(",");
        if (modes.length > 0) {
            device.setMode(modes[0].trim());
        } else {
            device.setMode("manual");
        }
        
        return device;
    }

    /**
     * 创建设备的基础方法（保留兼容性）
     */
    private SmartDevice createDevice(Long roomId, String deviceType, String deviceTypeName) {
        SmartDevice device = new SmartDevice();
        
        // 获取会议室名称用于设备命名
        MeetingRoom room = meetingRoomMapper.selectById(roomId);
        String roomName = room != null ? room.getRoomName() : "未知会议室";
        
        device.setDeviceName(roomName + "-" + deviceTypeName);
        device.setDeviceType(deviceType);
        device.setRoomId(roomId);
        device.setStatus(0); // 默认关闭
        device.setOnline(1); // 默认在线
        device.setMode("manual"); // 默认手动模式
        
        // 根据设备类型设置默认值
        switch (deviceType) {
            case "light":
                device.setValue(80); // 默认亮度80%
                break;
            case "ac":
                device.setValue(25); // 默认温度25度
                device.setMode("auto"); // 空调默认自动模式
                break;
            case "whiteboard":
                device.setValue(50); // 默认值50
                break;
            case "projector":
                device.setValue(0); // 投影仪默认值0
                break;
            case "curtain":
                device.setValue(0); // 窗帘默认关闭
                break;
            default:
                device.setValue(0);
                break;
        }
        
        return device;
    }
}
