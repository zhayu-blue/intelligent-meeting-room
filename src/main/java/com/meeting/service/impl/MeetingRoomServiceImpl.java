package com.meeting.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.meeting.dto.RecommendationRequestDTO;
import com.meeting.dto.RoomRecommendationDTO;
import com.meeting.entity.MeetingRoom;
import com.meeting.mapper.MeetingRoomMapper;
import com.meeting.service.IMeetingRoomService;
import com.meeting.service.IRoomRecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 会议室服务实现类
 */
@Service
@RequiredArgsConstructor
public class MeetingRoomServiceImpl extends ServiceImpl<MeetingRoomMapper, MeetingRoom> implements IMeetingRoomService {

    @Autowired
    private IRoomRecommendationService roomRecommendationService;

    @Override
    public List<MeetingRoom> getAvailableRooms() {
        QueryWrapper<MeetingRoom> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        queryWrapper.eq("deleted", 0);
        queryWrapper.orderByAsc("id");
        return this.list(queryWrapper);
    }

    @Override
    public MeetingRoom getRoomById(Long id) {
        QueryWrapper<MeetingRoom> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", id);
        queryWrapper.eq("deleted", 0);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<RoomRecommendationDTO> getRecommendedRooms(Long userId) {
        // 使用基于用户行为的推荐
        return roomRecommendationService.getBehaviorBasedRecommendations(userId, 5);
    }

    @Override
    public List<RoomRecommendationDTO> getRecommendedRooms(Long userId, RecommendationRequestDTO request) {
        return roomRecommendationService.getRecommendedRooms(request);
    }

    @Override
    public boolean createRoom(MeetingRoom meetingRoom) {
        return this.save(meetingRoom);
    }

    @Override
    public boolean updateRoom(MeetingRoom meetingRoom) {
        return this.updateById(meetingRoom);
    }

    @Override
    public boolean deleteRoom(Long id) {
        MeetingRoom room = this.getRoomById(id);
        if (room != null) {
            room.setDeleted(1);
            return this.updateById(room);
        }
        return false;
    }

    @Override
    public List<MeetingRoom> getRoomsByCapacity(Integer minCapacity) {
        QueryWrapper<MeetingRoom> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        queryWrapper.eq("deleted", 0);
        if (minCapacity != null && minCapacity > 0) {
            queryWrapper.ge("capacity", minCapacity);
        }
        queryWrapper.orderByAsc("capacity");
        return this.list(queryWrapper);
    }

    @Override
    public List<MeetingRoom> getRoomsByLocation(String location) {
        QueryWrapper<MeetingRoom> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        queryWrapper.eq("deleted", 0);
        if (location != null && !location.trim().isEmpty()) {
            queryWrapper.like("location", location);
        }
        queryWrapper.orderByAsc("id");
        return this.list(queryWrapper);
    }

    /**
     * 快速推荐 - 基于容量的简单推荐
     */
    public List<MeetingRoom> getQuickRecommendedRooms(Integer attendeeCount) {
        QueryWrapper<MeetingRoom> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        queryWrapper.eq("deleted", 0);
        
        // 按容量排序，优先推荐容量合适的
        if (attendeeCount != null && attendeeCount > 0) {
            queryWrapper.ge("capacity", attendeeCount); // 容量必须满足需求
            queryWrapper.orderByAsc("capacity"); // 容量从小到大排序
        } else {
            queryWrapper.orderByAsc("capacity");
        }
        
        queryWrapper.last("LIMIT 5"); // 只返回5个
        
        return this.list(queryWrapper);
    }

}
