package com.meeting.controller;

import com.meeting.common.Result;
import com.meeting.entity.UserBehavior;
import com.meeting.service.IUserBehaviorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 用户行为追踪控制器
 */
@RestController
@RequestMapping("/api/user-behavior")
@CrossOrigin(origins = "*")
public class UserBehaviorController {

    @Autowired
    private IUserBehaviorService userBehaviorService;

    /**
     * 追踪用户浏览行为
     */
    @PostMapping("/track/view")
    public Result<String> trackView(@RequestBody UserBehavior behavior) {
        try {
            behavior.setBehaviorType("view");
            userBehaviorService.recordUserBehavior(behavior.getUserId(), behavior.getBehaviorType(), behavior.getRoomId(), behavior.getIpAddress());
            return Result.success("浏览行为记录成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 追踪用户点击行为
     */
    @PostMapping("/track/click")
    public Result<String> trackClick(@RequestBody UserBehavior behavior) {
        try {
            behavior.setBehaviorType("click");
            userBehaviorService.recordUserBehavior(behavior.getUserId(), behavior.getBehaviorType(), behavior.getRoomId(), behavior.getIpAddress());
            return Result.success("点击行为记录成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 追踪用户预约行为
     */
    @PostMapping("/track/booking")
    public Result<String> trackBooking(@RequestBody UserBehavior behavior) {
        try {
            behavior.setBehaviorType("booking");
            userBehaviorService.recordUserBehavior(behavior.getUserId(), behavior.getBehaviorType(), behavior.getRoomId(), behavior.getIpAddress());
            return Result.success("预约行为记录成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户行为历史
     */
    @GetMapping("/history/{userId}")
    public Result<List<UserBehavior>> getUserBehaviorHistory(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "50") int limit) {
        try {
            List<UserBehavior> history = userBehaviorService.getUserBehaviors(userId, limit);
            return Result.success(history);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户画像
     */
    @GetMapping("/profile/{userId}")
    public Result<Map<String, Object>> getUserProfile(@PathVariable Long userId) {
        try {
            Map<String, Object> profile = userBehaviorService.getUserBehaviorStats(userId);
            return Result.success(profile);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 基于协同过滤的推荐
     */
    @PostMapping("/recommendation/collaborative")
    public Result<List<Map<String, Object>>> getCollaborativeRecommendations(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            Integer limit = request.get("limit") != null ? (Integer) request.get("limit") : 5;
            
            // 简化实现，返回空列表
            List<Map<String, Object>> recommendations = new ArrayList<>();
            return Result.success(recommendations);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取热门会议室
     */
    @GetMapping("/popular-rooms")
    public Result<List<Map<String, Object>>> getPopularRooms(@RequestParam(defaultValue = "10") int limit) {
        try {
            // 简化实现，返回空列表
            List<Map<String, Object>> popularRooms = new ArrayList<>();
            return Result.success(popularRooms);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户偏好
     */
    @GetMapping("/preferences/{userId}")
    public Result<Map<String, Object>> getUserPreferences(@PathVariable Long userId) {
        try {
            Map<String, Object> preferences = userBehaviorService.getUserBehaviorStats(userId);
            return Result.success(preferences);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取趋势数据
     */
    @GetMapping("/trends")
    public Result<List<Map<String, Object>>> getTrendData(@RequestParam(defaultValue = "7") int days) {
        try {
            // 简化实现，返回空列表
            List<Map<String, Object>> trendData = new ArrayList<>();
            return Result.success(trendData);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

