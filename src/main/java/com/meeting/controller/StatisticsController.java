package com.meeting.controller;

import com.meeting.common.Result;
import com.meeting.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 统计分析控制器
 */
@RestController
@RequestMapping("/api/statistics")
@Tag(name = "统计分析", description = "数据统计分析相关接口")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    /**
     * 测试接口
     */
    @GetMapping("/test")
    public Result<String> test() {
        return Result.success("统计模块正常运行");
    }

    /**
     * 获取统计数据概览
     */
    @GetMapping("/overview")
    @Operation(summary = "获取统计数据概览", description = "获取会议室总数、预约总数、平均使用率、设备故障率等核心指标")
    @SuppressWarnings("unchecked")
    public Result<Map<String, Object>> getStatisticsOverview() {
        try {
            Map<String, Object> data = (Map<String, Object>) statisticsService.getStatisticsOverview();
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取统计数据失败: " + e.getMessage());
        }
    }

    /**
     * 获取会议室使用统计
     */
    @GetMapping("/room-usage")
    @Operation(summary = "获取会议室使用统计", description = "获取各会议室的详细使用统计数据")
    @SuppressWarnings("unchecked")
    public Result<List<Map<String, Object>>> getRoomUsageStatistics(
            @RequestParam(required = false) String timeDimension,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            List<Map<String, Object>> data = (List<Map<String, Object>>) statisticsService.getRoomUsageStatistics(timeDimension, startDate, endDate);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取会议室使用统计失败: " + e.getMessage());
        }
    }

    /**
     * 获取预约趋势数据
     */
    @GetMapping("/reservation-trend")
    @Operation(summary = "获取预约趋势数据", description = "获取指定时间段的预约趋势数据")
    @SuppressWarnings("unchecked")
    public Result<List<Map<String, Object>>> getReservationTrend(
            @RequestParam(required = false, defaultValue = "30") Integer days,
            @RequestParam(required = false) String timeDimension) {
        try {
            List<Map<String, Object>> data = (List<Map<String, Object>>) statisticsService.getReservationTrend(days, timeDimension);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取预约趋势数据失败: " + e.getMessage());
        }
    }

    /**
     * 获取设备使用统计
     */
    @GetMapping("/device-usage")
    @Operation(summary = "获取设备使用统计", description = "获取各类设备的使用统计数据")
    @SuppressWarnings("unchecked")
    public Result<List<Map<String, Object>>> getDeviceUsageStatistics() {
        try {
            List<Map<String, Object>> data = (List<Map<String, Object>>) statisticsService.getDeviceUsageStatistics();
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取设备使用统计失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户活跃度统计
     */
    @GetMapping("/user-activity")
    @Operation(summary = "获取用户活跃度统计", description = "获取用户活跃度统计数据")
    @SuppressWarnings("unchecked")
    public Result<List<Map<String, Object>>> getUserActivityStatistics(
            @RequestParam(required = false, defaultValue = "7") Integer days) {
        try {
            List<Map<String, Object>> data = (List<Map<String, Object>>) statisticsService.getUserActivityStatistics(days);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取用户活跃度统计失败: " + e.getMessage());
        }
    }

    /**
     * 获取热力图数据
     */
    @GetMapping("/heatmap")
    @Operation(summary = "获取热力图数据", description = "获取会议室使用热力图数据")
    @SuppressWarnings("unchecked")
    public Result<List<List<Integer>>> getHeatmapData() {
        try {
            List<List<Integer>> data = (List<List<Integer>>) statisticsService.getHeatmapData();
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取热力图数据失败: " + e.getMessage());
        }
    }

    /**
     * 获取时段分布统计
     */
    @GetMapping("/time-slot-distribution")
    @Operation(summary = "获取时段分布统计", description = "获取预约时段分布统计数据")
    @SuppressWarnings("unchecked")
    public Result<List<Map<String, Object>>> getTimeSlotDistribution() {
        try {
            List<Map<String, Object>> data = (List<Map<String, Object>>) statisticsService.getTimeSlotDistribution();
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取时段分布统计失败: " + e.getMessage());
        }
    }

    /**
     * 导出统计数据
     */
    @GetMapping("/export")
    @Operation(summary = "导出统计数据", description = "导出详细的统计数据报表")
    public Result<String> exportStatistics(
            @RequestParam(required = false) String timeDimension,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            String filePath = statisticsService.exportStatistics(timeDimension, startDate, endDate);
            return Result.success(filePath);
        } catch (Exception e) {
            return Result.error("导出统计数据失败: " + e.getMessage());
        }
    }
}
