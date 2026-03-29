package com.meeting.controller;

import com.meeting.common.Result;
import com.meeting.dto.RecommendationRequestDTO;
import com.meeting.dto.RoomRecommendationDTO;
import com.meeting.entity.MeetingRoom;
import com.meeting.service.IMeetingRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 会议室控制器
 */
@RestController
@RequestMapping("/api/room")
@CrossOrigin(origins = "*")
public class MeetingRoomController {

    @Autowired
    private IMeetingRoomService meetingRoomService;

    /**
     * 获取所有可用会议室
     */
    @GetMapping("/list")
    public Result<List<MeetingRoom>> getAvailableRooms() {
        try {
            List<MeetingRoom> rooms = meetingRoomService.getAvailableRooms();
            return Result.success(rooms);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID获取会议室详情
     */
    @GetMapping("/{id}")
    public Result<MeetingRoom> getRoomById(@PathVariable Long id) {
        try {
            MeetingRoom room = meetingRoomService.getRoomById(id);
            return Result.success(room);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取推荐会议室
     */
    @GetMapping("/recommend/{userId}")
    public Result<List<RoomRecommendationDTO>> getRecommendedRooms(@PathVariable Long userId) {
        try {
            List<RoomRecommendationDTO> recommendations = meetingRoomService.getRecommendedRooms(userId);
            return Result.success(recommendations);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 智能推荐会议室
     */
    @PostMapping("/recommend")
    public Result<List<RoomRecommendationDTO>> getSmartRecommendedRooms(@RequestBody RecommendationRequestDTO request) {
        try {
            List<RoomRecommendationDTO> recommendations = meetingRoomService.getRecommendedRooms(null, request);
            return Result.success(recommendations);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 快速推荐会议室
     */
    @GetMapping("/recommend/quick")
    public Result<List<RoomRecommendationDTO>> getQuickRecommendedRooms(@RequestParam(required = false) Integer attendeeCount) {
        try {
            RecommendationRequestDTO request = new RecommendationRequestDTO();
            request.setAttendeeCount(attendeeCount != null ? attendeeCount : 5);
            request.setStartTime(java.time.LocalDateTime.now().plusHours(1));
            request.setEndTime(java.time.LocalDateTime.now().plusHours(2));
            request.setLimit(5);
            
            List<RoomRecommendationDTO> recommendations = meetingRoomService.getRecommendedRooms(null, request);
            return Result.success(recommendations);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 创建会议室（管理员）
     */
    @PostMapping("/create")
    public Result<String> createRoom(@RequestBody MeetingRoom room) {
        try {
            meetingRoomService.createRoom(room);
            return Result.success("创建成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新会议室（管理员）
     */
    @PutMapping("/update")
    public Result<String> updateRoom(@RequestBody MeetingRoom room) {
        try {
            meetingRoomService.updateRoom(room);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除会议室（管理员）
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteRoom(@PathVariable Long id) {
        try {
            meetingRoomService.deleteRoom(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
