package com.meeting.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.meeting.dto.RecommendationRequestDTO;
import com.meeting.dto.RoomRecommendationDTO;
import com.meeting.entity.MeetingRoom;

import java.util.List;

/**
 * 会议室服务接口
 */
public interface IMeetingRoomService {

    /**
     * 获取所有启用的会议室
     */
    List<MeetingRoom> getAvailableRooms();

    /**
     * 根据ID获取会议室
     */
    MeetingRoom getRoomById(Long id);

    /**
     * 获取推荐会议室
     */
    List<RoomRecommendationDTO> getRecommendedRooms(Long userId);

    /**
     * 获取推荐会议室 - 简化版
     */
    List<RoomRecommendationDTO> getRecommendedRooms(Long userId, RecommendationRequestDTO request);

    /**
     * 创建会议室
     */
    boolean createRoom(MeetingRoom meetingRoom);

    /**
     * 更新会议室
     */
    boolean updateRoom(MeetingRoom meetingRoom);

    /**
     * 删除会议室
     */
    boolean deleteRoom(Long id);

    /**
     * 根据容量获取会议室
     */
    List<MeetingRoom> getRoomsByCapacity(Integer minCapacity);

    /**
     * 根据位置获取会议室
     */
    List<MeetingRoom> getRoomsByLocation(String location);
}
