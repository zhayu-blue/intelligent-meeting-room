package com.meeting.controller;

import com.meeting.common.Result;
import com.meeting.dto.RecommendationRequestDTO;
import com.meeting.dto.RoomRecommendationDTO;
import com.meeting.service.IRoomRecommendationService;
import com.meeting.service.IMeetingRoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 会议室推荐控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/recommendation")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RoomRecommendationController {

    private final IRoomRecommendationService roomRecommendationService;
    
    private final IMeetingRoomService meetingRoomService;

    /**
     * 获取推荐会议室 - 简化版
     */
    @GetMapping("/rooms/{userId}")
    public Result<List<RoomRecommendationDTO>> getRecommendedRooms(@PathVariable Long userId) {
        try {
            List<RoomRecommendationDTO> recommendations = roomRecommendationService.getBehaviorBasedRecommendations(userId, 5);
            return Result.success(recommendations);
        } catch (Exception e) {
            log.error("获取推荐会议室失败", e);
            return Result.error("获取推荐失败: " + e.getMessage());
        }
    }

    /**
     * 获取推荐会议室 - 完整版
     */
    @PostMapping("/rooms")
    public Result<List<RoomRecommendationDTO>> getSmartRecommendedRooms(@RequestBody RecommendationRequestDTO request) {
        try {
            List<RoomRecommendationDTO> recommendations = meetingRoomService.getRecommendedRooms(null, request);
            return Result.success(recommendations);
        } catch (Exception e) {
            log.error("智能推荐会议室失败", e);
            return Result.error("智能推荐失败: " + e.getMessage());
        }
    }

    /**
     * 快速推荐 - 基于容量
     */
    @GetMapping("/rooms/quick")
    public Result<List<RoomRecommendationDTO>> getQuickRecommendedRooms(@RequestParam(required = false) Integer attendeeCount) {
        try {
            // 创建快速推荐请求
            RecommendationRequestDTO request = new RecommendationRequestDTO();
            request.setAttendeeCount(attendeeCount != null ? attendeeCount : 5);
            request.setStartTime(java.time.LocalDateTime.now().plusHours(1));
            request.setEndTime(java.time.LocalDateTime.now().plusHours(2));
            request.setLimit(5);
            request.setAvailableOnly(true);
            
            List<RoomRecommendationDTO> recommendations = meetingRoomService.getRecommendedRooms(null, request);
            return Result.success(recommendations);
        } catch (Exception e) {
            log.error("快速推荐会议室失败", e);
            return Result.error("快速推荐失败: " + e.getMessage());
        }
    }

    /**
     * 获取推荐理由详情
     */
    @GetMapping("/rooms/{roomId}/reason")
    public Result<String> getRecommendationReason(
            @PathVariable Long roomId,
            @RequestParam Long userId,
            @RequestParam(required = false) Integer attendeeCount) {
        
        try {
            RecommendationRequestDTO request = new RecommendationRequestDTO();
            request.setUserId(userId);
            request.setAttendeeCount(attendeeCount != null ? attendeeCount : 5);
            request.setStartTime(java.time.LocalDateTime.now().plusHours(1));
            request.setEndTime(java.time.LocalDateTime.now().plusHours(2));
            request.setLimit(1);
            
            List<RoomRecommendationDTO> recommendations = meetingRoomService.getRecommendedRooms(null, request);
            
            String reason = recommendations.stream()
                .filter(dto -> dto.getRoomId().equals(roomId))
                .findFirst()
                .map(RoomRecommendationDTO::getRecommendationReason)
                .orElse("该会议室暂不在推荐列表中");
            
            return Result.success(reason);
        } catch (Exception e) {
            log.error("获取推荐理由失败", e);
            return Result.error("获取推荐理由失败: " + e.getMessage());
        }
    }
}
