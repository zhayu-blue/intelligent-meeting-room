package com.meeting.controller;

import com.meeting.common.Result;
import com.meeting.service.IBigModelService;
import com.meeting.service.IUserBehaviorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 大模型数据分析控制器
 */
@RestController
@RequestMapping("/api/bigmodel")
@CrossOrigin(origins = "*")
public class BigModelController {

    @Autowired
    private IBigModelService bigModelService;

    @Resource
    private IUserBehaviorService userBehaviorService;

    /**
     * 分析用户行为数据
     */
    @PostMapping("/analyze/user-behavior")
    @SuppressWarnings("unchecked")
    public Result<Map<String, Object>> analyzeUserBehavior(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            int limit = request.get("limit") != null ? (Integer) request.get("limit") : 50;

            // 获取用户行为数据
            List<Map<String, Object>> userBehaviors =
                    userBehaviorService.getUserBehaviorForAnalysis(userId, limit);

            // 调用大模型分析
            Map<String, Object> analysis = bigModelService.analyzeUserBehavior(userBehaviors);

            return Result.success(analysis);
        } catch (Exception e) {
            return Result.error("用户行为分析失败：" + e.getMessage());
        }
    }

    /**
     * 分析会议室使用趋势
     */
    @PostMapping("/analyze/room-usage")
    @SuppressWarnings("unchecked")
    public Result<Map<String, Object>> analyzeRoomUsage(@RequestBody Map<String, Object> request) {
        try {
            int days = request.get("days") != null ? (Integer) request.get("days") : 30;

            // 获取会议室使用数据
            List<Map<String, Object>> roomData =
                    userBehaviorService.getRoomUsageForAnalysis(days);

            // 调用大模型分析
            Map<String, Object> analysis = bigModelService.analyzeRoomUsage(roomData);

            return Result.success(analysis);
        } catch (Exception e) {
            return Result.error("会议室使用分析失败：" + e.getMessage());
        }
    }

    /**
     * 生成智能推荐理由
     */
    @PostMapping("/generate/recommendation-reason")
    @SuppressWarnings("unchecked")
    public Result<String> generateRecommendationReason(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> userProfile = (Map<String, Object>) request.get("userProfile");
            @SuppressWarnings("unchecked")
            Map<String, Object> roomInfo = (Map<String, Object>) request.get("roomInfo");
            @SuppressWarnings("unchecked")
            Map<String, Object> context = (Map<String, Object>) request.get("context");

            // 调用大模型生成推荐理由
            String reason = bigModelService.generateRecommendationReason(userProfile, roomInfo, context);

            return Result.success(reason);
        } catch (Exception e) {
            return Result.error("生成推荐理由失败：" + e.getMessage());
        }
    }

    /**
     * 预测会议室需求
     */
    @PostMapping("/predict/demand")
    @SuppressWarnings("unchecked")
    public Result<Map<String, Object>> predictRoomDemand(@RequestBody Map<String, Object> request) {
        try {
            int days = request.get("days") != null ? (Integer) request.get("days") : 7;

            // 获取历史数据
            List<Map<String, Object>> historicalData =
                    userBehaviorService.getHistoricalDataForPrediction(days);

            // 调用大模型预测
            Map<String, Object> prediction = bigModelService.predictRoomDemand(historicalData);

            return Result.success(prediction);
        } catch (Exception e) {
            return Result.error("需求预测失败：" + e.getMessage());
        }
    }

    /**
     * 获取大模型分析报告
     */
    @GetMapping("/report/dashboard")
    @SuppressWarnings("unchecked")
    public Result<Map<String, Object>> getDashboardReport() {
        try {
            Map<String, Object> report = new java.util.HashMap<>();

            // 用户行为分析
            List<Map<String, Object>> userBehaviors =
                    userBehaviorService.getRecentUserBehaviors(100);
            Map<String, Object> userAnalysis = bigModelService.analyzeUserBehavior(userBehaviors);
            report.put("userBehaviorAnalysis", userAnalysis);

            // 会议室使用分析
            List<Map<String, Object>> roomData =
                    userBehaviorService.getRoomUsageForAnalysis(30);
            Map<String, Object> roomAnalysis = bigModelService.analyzeRoomUsage(roomData);
            report.put("roomUsageAnalysis", roomAnalysis);

            // 需求预测
            List<Map<String, Object>> historicalData =
                    userBehaviorService.getHistoricalDataForPrediction(14);
            Map<String, Object> demandPrediction = bigModelService.predictRoomDemand(historicalData);
            report.put("demandPrediction", demandPrediction);

            return Result.success(report);
        } catch (Exception e) {
            return Result.error("生成分析报告失败：" + e.getMessage());
        }
    }

    /**
     * 批量生成推荐理由
     */
    @PostMapping("/batch/recommendation-reasons")
    @SuppressWarnings("unchecked")
    public Result<List<Map<String, Object>>> batchGenerateRecommendationReasons(
            @RequestBody Map<String, Object> request) {
        try {
            List<Map<String, Object>> userProfileList =
                    (List<Map<String, Object>>) request.get("userProfiles");
            List<Map<String, Object>> roomInfoList =
                    (List<Map<String, Object>>) request.get("roomInfos");
            @SuppressWarnings("unchecked")
            Map<String, Object> context = (Map<String, Object>) request.get("context");

            List<Map<String, Object>> results = new java.util.ArrayList<>();

            for (int i = 0; i < Math.min(userProfileList.size(), roomInfoList.size()); i++) {
                @SuppressWarnings("unchecked")
                Map<String, Object> userProfile = (Map<String, Object>) userProfileList.get(i);
                @SuppressWarnings("unchecked")
                Map<String, Object> roomInfo = (Map<String, Object>) roomInfoList.get(i);

                String reason = bigModelService.generateRecommendationReason(userProfile, roomInfo, context);

                Map<String, Object> result = new java.util.HashMap<>();
                result.put("userProfile", userProfile);
                result.put("roomInfo", roomInfo);
                result.put("recommendationReason", reason);
                results.add(result);
            }

            return Result.success(results);
        } catch (Exception e) {
            return Result.error("批量生成推荐理由失败：" + e.getMessage());
        }
    }

    /**
     * 获取大模型配置状态
     */
    @GetMapping("/status")
    public Result<Map<String, Object>> getBigModelStatus() {
        try {
            Map<String, Object> status = new java.util.HashMap<>();
            status.put("enabled", bigModelService.isEnabled());
            status.put("apiAvailable", bigModelService.isApiAvailable());
            status.put("model", "qwen-turbo");
            status.put("lastCheck", new java.util.Date());
            
            return Result.success(status);
        } catch (Exception e) {
            return Result.error("获取状态失败: " + e.getMessage());
        }
    }
}
