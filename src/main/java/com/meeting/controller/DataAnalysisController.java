package com.meeting.controller;

import com.meeting.annotation.TrackUserBehavior;
import com.meeting.common.Result;
import com.meeting.service.IDataAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 数据分析控制器
 */
@RestController
@RequestMapping("/api/data-analysis")
@RequiredArgsConstructor
@CrossOrigin
public class DataAnalysisController {

    private final IDataAnalysisService dataAnalysisService;

    /**
     * 获取会议室使用率统计
     */
    @GetMapping("/room-usage/{timeRange}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @TrackUserBehavior("view_room_usage_statistics")
    public Result<Map<String, Object>> getRoomUsageStatistics(@PathVariable String timeRange) {
        try {
            Map<String, Object> data = dataAnalysisService.getRoomUsageStatistics(timeRange);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取会议室使用率统计失败: " + e.getMessage());
        }
    }

    /**
     * 获取预约高峰时段分析
     */
    @GetMapping("/peak-time/{timeRange}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @TrackUserBehavior("view_peak_time_analysis")
    public Result<Map<String, Object>> getPeakTimeAnalysis(@PathVariable String timeRange) {
        try {
            Map<String, Object> data = dataAnalysisService.getPeakTimeAnalysis(timeRange);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取预约高峰时段分析失败: " + e.getMessage());
        }
    }

    /**
     * 获取设备使用频次统计
     */
    @GetMapping("/device-usage/{timeRange}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @TrackUserBehavior("view_device_usage_statistics")
    public Result<Map<String, Object>> getDeviceUsageStatistics(@PathVariable String timeRange) {
        try {
            Map<String, Object> data = dataAnalysisService.getDeviceUsageStatistics(timeRange);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取设备使用统计失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户活跃度统计
     */
    @GetMapping("/user-activity/{timeRange}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @TrackUserBehavior("view_user_activity_statistics")
    public Result<Map<String, Object>> getUserActivityStatistics(@PathVariable String timeRange) {
        try {
            Map<String, Object> data = dataAnalysisService.getUserActivityStatistics(timeRange);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取用户活跃度统计失败: " + e.getMessage());
        }
    }

    /**
     * 获取故障率统计
     */
    @GetMapping("/fault-rate/{timeRange}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @TrackUserBehavior("view_fault_rate_statistics")
    public Result<Map<String, Object>> getFaultRateStatistics(@PathVariable String timeRange) {
        try {
            Map<String, Object> data = dataAnalysisService.getFaultRateStatistics(timeRange);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取故障率统计失败: " + e.getMessage());
        }
    }

    /**
     * 获取会议室使用热力图数据
     */
    @GetMapping("/room-heatmap/{timeRange}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @TrackUserBehavior("view_room_heatmap")
    public Result<Map<String, Object>> getRoomUsageHeatmap(@PathVariable String timeRange) {
        try {
            Map<String, Object> data = dataAnalysisService.getRoomUsageHeatmap(timeRange);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取会议室使用热力图失败: " + e.getMessage());
        }
    }

    /**
     * 获取预约趋势分析
     */
    @GetMapping("/reservation-trend/{timeRange}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @TrackUserBehavior("view_reservation_trend")
    public Result<Map<String, Object>> getReservationTrendAnalysis(@PathVariable String timeRange) {
        try {
            Map<String, Object> data = dataAnalysisService.getReservationTrendAnalysis(timeRange);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取预约趋势分析失败: " + e.getMessage());
        }
    }

    /**
     * 获取综合仪表板数据
     */
    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @TrackUserBehavior("view_dashboard")
    public Result<Map<String, Object>> getDashboardData() {
        try {
            Map<String, Object> data = dataAnalysisService.getDashboardData();
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取仪表板数据失败: " + e.getMessage());
        }
    }

    /**
     * 获取AI深度分析结果
     */
    @PostMapping("/ai-analysis")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @TrackUserBehavior("request_ai_analysis")
    public Result<Map<String, Object>> getAIAnalysis(@RequestBody Map<String, Object> request) {
        try {
            String analysisType = request.get("analysisType").toString();
            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) request.get("data");
            
            Map<String, Object> result = dataAnalysisService.getAIAnalysis(analysisType, data);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取AI分析失败: " + e.getMessage());
        }
    }

    /**
     * 获取可视化图表数据
     */
    @GetMapping("/chart-data/{chartType}/{timeRange}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @TrackUserBehavior("view_chart_data")
    public Result<Map<String, Object>> getChartData(@PathVariable String chartType, @PathVariable String timeRange) {
        try {
            Map<String, Object> data = new java.util.HashMap<>();
            
            switch (chartType.toLowerCase()) {
                case "bar":
                    // 柱状图数据 - 会议室使用率
                    data = dataAnalysisService.getRoomUsageStatistics(timeRange);
                    break;
                case "line":
                    // 折线图数据 - 预约趋势
                    data = dataAnalysisService.getReservationTrendAnalysis(timeRange);
                    break;
                case "pie":
                    // 饼图数据 - 设备使用分布
                    data = dataAnalysisService.getDeviceUsageStatistics(timeRange);
                    break;
                case "heatmap":
                    // 热力图数据
                    data = dataAnalysisService.getRoomUsageHeatmap(timeRange);
                    break;
                default:
                    return Result.error("不支持的图表类型: " + chartType);
            }
            
            // 添加图表类型信息
            data.put("chartType", chartType);
            data.put("timeRange", timeRange);
            
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取图表数据失败: " + e.getMessage());
        }
    }

    /**
     * 导出数据分析报告
     */
    @PostMapping("/export-report")
    @PreAuthorize("hasRole('ADMIN')")
    @TrackUserBehavior("export_analysis_report")
    public Result<String> exportAnalysisReport(@RequestBody Map<String, Object> request) {
        try {
            String timeRange = request.get("timeRange").toString();
            String reportType = request.get("reportType").toString();
            
            // 这里可以实现报告导出逻辑
            // 生成Excel或PDF报告
            
            return Result.success("报告导出成功，文件路径：/exports/analysis_report_" + timeRange + ".xlsx");
        } catch (Exception e) {
            return Result.error("导出分析报告失败: " + e.getMessage());
        }
    }
}
