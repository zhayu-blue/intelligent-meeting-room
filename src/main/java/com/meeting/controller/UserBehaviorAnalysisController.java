package com.meeting.controller;

import com.meeting.annotation.TrackUserBehavior;
import com.meeting.common.Result;
import com.meeting.dto.UserBehaviorAnalysisDTO;
import com.meeting.dto.UserPreferenceDTO;
import com.meeting.service.IUserBehaviorAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户行为分析控制器
 */
@RestController
@RequestMapping("/api/user-behavior")
@RequiredArgsConstructor
@CrossOrigin
public class UserBehaviorAnalysisController {

    private final IUserBehaviorAnalysisService userBehaviorAnalysisService;

    /**
     * 获取用户偏好分析
     */
    @GetMapping("/preference/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @TrackUserBehavior("view_user_preference")
    public Result<UserPreferenceDTO> getUserPreference(@PathVariable Long userId) {
        try {
            UserPreferenceDTO preference = userBehaviorAnalysisService.analyzeUserPreference(userId);
            return Result.success(preference);
        } catch (Exception e) {
            return Result.error("获取用户偏好失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户行为分析
     */
    @GetMapping("/analysis/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @TrackUserBehavior("view_user_analysis")
    public Result<UserBehaviorAnalysisDTO> getUserBehaviorAnalysis(@PathVariable Long userId) {
        try {
            UserBehaviorAnalysisDTO analysis = userBehaviorAnalysisService.getUserBehaviorAnalysis(userId);
            return Result.success(analysis);
        } catch (Exception e) {
            return Result.error("获取用户行为分析失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户会议室偏好
     */
    @GetMapping("/room-preference/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<Map<String, Object>> getUserRoomPreferences(@PathVariable Long userId) {
        try {
            Map<String, Object> preferences = userBehaviorAnalysisService.getUserRoomPreferences(userId);
            return Result.success(preferences);
        } catch (Exception e) {
            return Result.error("获取会议室偏好失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户时间段偏好
     */
    @GetMapping("/time-preference/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<Map<String, Object>> getUserTimePreferences(@PathVariable Long userId) {
        try {
            Map<String, Object> preferences = userBehaviorAnalysisService.getUserTimePreferences(userId);
            return Result.success(preferences);
        } catch (Exception e) {
            return Result.error("获取时间段偏好失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户设备偏好
     */
    @GetMapping("/device-preference/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<Map<String, Object>> getUserDevicePreferences(@PathVariable Long userId) {
        try {
            Map<String, Object> preferences = userBehaviorAnalysisService.getUserDevicePreferences(userId);
            return Result.success(preferences);
        } catch (Exception e) {
            return Result.error("获取设备偏好失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户活跃度评分
     */
    @GetMapping("/activity-score/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<Double> getUserActivityScore(@PathVariable Long userId) {
        try {
            double score = userBehaviorAnalysisService.getUserActivityScore(userId);
            return Result.success(score);
        } catch (Exception e) {
            return Result.error("获取活跃度评分失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户使用模式
     */
    @GetMapping("/usage-pattern/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<Map<String, Object>> getUserUsagePattern(@PathVariable Long userId) {
        try {
            Map<String, Object> pattern = userBehaviorAnalysisService.getUserUsagePattern(userId);
            return Result.success(pattern);
        } catch (Exception e) {
            return Result.error("获取使用模式失败: " + e.getMessage());
        }
    }

    /**
     * 手动记录用户行为
     */
    @PostMapping("/record")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @TrackUserBehavior("manual_record_behavior")
    public Result<String> recordUserBehavior(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            String actionType = request.get("actionType").toString();
            Long targetId = request.containsKey("targetId") ? 
                Long.valueOf(request.get("targetId").toString()) : null;
            
            @SuppressWarnings("unchecked")
            Map<String, Object> metadata = request.containsKey("metadata") ? 
                (Map<String, Object>) request.get("metadata") : null;
            
            userBehaviorAnalysisService.recordUserBehavior(userId, actionType, targetId, metadata);
            
            return Result.success("用户行为记录成功");
        } catch (Exception e) {
            return Result.error("记录用户行为失败: " + e.getMessage());
        }
    }
}
