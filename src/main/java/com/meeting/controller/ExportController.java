package com.meeting.controller;

import com.meeting.common.Result;
import com.meeting.service.IExportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * 数据导出控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/export")
@CrossOrigin(origins = "*")
public class ExportController {

    @Autowired
    private IExportService exportService;

    /**
     * 导出用户数据
     */
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public void exportUsers(
            HttpServletResponse response,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String userType,
            @RequestParam(required = false) String status) {
        try {
            log.info("开始导出用户数据: startDate={}, endDate={}, userType={}, status={}", 
                    startDate, endDate, userType, status);

            // 设置响应头
            String fileName = "users_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

            // 导出数据
            exportService.exportUsers(response, startDate, endDate, userType, status);
            
            log.info("用户数据导出完成: {}", fileName);
        } catch (Exception e) {
            log.error("用户数据导出失败", e);
            try {
                response.getWriter().write("导出失败: " + e.getMessage());
            } catch (Exception ex) {
                log.error("写入错误响应失败", ex);
            }
        }
    }

    /**
     * 导出预约数据
     */
    @GetMapping("/reservations")
    @PreAuthorize("hasRole('ADMIN')")
    public void exportReservations(
            HttpServletResponse response,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String status) {
        try {
            log.info("开始导出预约数据: startDate={}, endDate={}, roomId={}, userId={}, status={}", 
                    startDate, endDate, roomId, userId, status);

            // 设置响应头
            String fileName = "reservations_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

            // 导出数据
            exportService.exportReservations(response, startDate, endDate, roomId, userId, status);
            
            log.info("预约数据导出完成: {}", fileName);
        } catch (Exception e) {
            log.error("预约数据导出失败", e);
            try {
                response.getWriter().write("导出失败: " + e.getMessage());
            } catch (Exception ex) {
                log.error("写入错误响应失败", ex);
            }
        }
    }

    /**
     * 导出设备数据
     */
    @GetMapping("/devices")
    @PreAuthorize("hasRole('ADMIN')")
    public void exportDevices(
            HttpServletResponse response,
            @RequestParam(required = false) String deviceType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long roomId) {
        try {
            log.info("开始导出设备数据: deviceType={}, status={}, roomId={}", 
                    deviceType, status, roomId);

            // 设置响应头
            String fileName = "devices_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

            // 导出数据
            exportService.exportDevices(response, deviceType, status, roomId);
            
            log.info("设备数据导出完成: {}", fileName);
        } catch (Exception e) {
            log.error("设备数据导出失败", e);
            try {
                response.getWriter().write("导出失败: " + e.getMessage());
            } catch (Exception ex) {
                log.error("写入错误响应失败", ex);
            }
        }
    }

    /**
     * 导出故障报告数据
     */
    @GetMapping("/fault-reports")
    @PreAuthorize("hasRole('ADMIN')")
    public void exportFaultReports(
            HttpServletResponse response,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer faultType) {
        try {
            log.info("开始导出故障报告数据: startDate={}, endDate={}, status={}, faultType={}", 
                    startDate, endDate, status, faultType);

            // 设置响应头
            String fileName = "fault_reports_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

            // 导出数据
            exportService.exportFaultReports(response, startDate, endDate, status, faultType);
            
            log.info("故障报告数据导出完成: {}", fileName);
        } catch (Exception e) {
            log.error("故障报告数据导出失败", e);
            try {
                response.getWriter().write("导出失败: " + e.getMessage());
            } catch (Exception ex) {
                log.error("写入错误响应失败", ex);
            }
        }
    }

    /**
     * 导出统计数据
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public void exportStatistics(
            HttpServletResponse response,
            @RequestParam String type,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            log.info("开始导出统计数据: type={}, startDate={}, endDate={}", 
                    type, startDate, endDate);

            // 设置响应头
            String fileName = "statistics_" + type + "_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

            // 导出数据
            exportService.exportStatistics(response, type, startDate, endDate);
            
            log.info("统计数据导出完成: {}", fileName);
        } catch (Exception e) {
            log.error("统计数据导出失败", e);
            try {
                response.getWriter().write("导出失败: " + e.getMessage());
            } catch (Exception ex) {
                log.error("写入错误响应失败", ex);
            }
        }
    }

    /**
     * 获取导出任务状态
     */
    @GetMapping("/status/{taskId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> getExportStatus(@PathVariable String taskId) {
        try {
            Map<String, Object> status = exportService.getExportStatus(taskId);
            return Result.success("查询成功", status);
        } catch (Exception e) {
            log.error("获取导出状态失败", e);
            return Result.error("获取导出状态失败: " + e.getMessage());
        }
    }

    /**
     * 获取可导出的数据类型
     */
    @GetMapping("/types")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> getExportTypes() {
        try {
            Map<String, Object> types = exportService.getExportTypes();
            return Result.success("查询成功", types);
        } catch (Exception e) {
            log.error("获取导出类型失败", e);
            return Result.error("获取导出类型失败: " + e.getMessage());
        }
    }
}
