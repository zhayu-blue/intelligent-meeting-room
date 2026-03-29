package com.meeting.controller;

import com.meeting.common.Result;
import com.meeting.service.IEmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 邮件服务控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/email")
@CrossOrigin(origins = "*")
public class EmailController {

    @Autowired
    private IEmailService emailService;

    /**
     * 发送会议提醒邮件
     */
    @PostMapping("/meeting-reminder")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> sendMeetingReminder(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            Long reservationId = Long.valueOf(request.get("reservationId").toString());
            
            // 这里需要根据reservationId获取MeetingReservation对象
            // 简化实现，实际项目中需要注入ReservationService
            
            boolean success = emailService.sendMeetingReminder(userId, null);
            if (success) {
                return Result.success("会议提醒邮件发送成功");
            } else {
                return Result.error("会议提醒邮件发送失败");
            }
        } catch (Exception e) {
            log.error("发送会议提醒邮件失败", e);
            return Result.error("发送失败: " + e.getMessage());
        }
    }

    /**
     * 发送预约审核结果邮件
     */
    @PostMapping("/reservation-approval")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> sendReservationApproval(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            Long reservationId = Long.valueOf(request.get("reservationId").toString());
            Boolean approved = Boolean.valueOf(request.get("approved").toString());
            
            // 这里需要根据reservationId获取MeetingReservation对象
            // 简化实现，实际项目中需要注入ReservationService
            
            boolean success = emailService.sendReservationApproval(userId, null, approved);
            if (success) {
                return Result.success("预约审核结果邮件发送成功");
            } else {
                return Result.error("预约审核结果邮件发送失败");
            }
        } catch (Exception e) {
            log.error("发送预约审核结果邮件失败", e);
            return Result.error("发送失败: " + e.getMessage());
        }
    }

    /**
     * 发送故障报告通知邮件
     */
    @PostMapping("/fault-report-notification")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> sendFaultReportNotification(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Long> adminIds = (List<Long>) request.get("adminIds");
            Long faultReportId = Long.valueOf(request.get("faultReportId").toString());
            
            // 这里需要根据faultReportId获取FaultReport对象
            // 简化实现，实际项目中需要注入FaultReportService
            
            boolean success = emailService.sendFaultReportNotification(adminIds, null);
            if (success) {
                return Result.success("故障报告通知邮件发送成功");
            } else {
                return Result.error("故障报告通知邮件发送失败");
            }
        } catch (Exception e) {
            log.error("发送故障报告通知邮件失败", e);
            return Result.error("发送失败: " + e.getMessage());
        }
    }

    /**
     * 发送系统通知邮件
     */
    @PostMapping("/system-notification")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> sendSystemNotification(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Long> userIds = (List<Long>) request.get("userIds");
            String title = request.get("title").toString();
            String content = request.get("content").toString();
            
            boolean success = emailService.sendSystemNotification(userIds, title, content);
            if (success) {
                return Result.success("系统通知邮件发送成功");
            } else {
                return Result.error("系统通知邮件发送失败");
            }
        } catch (Exception e) {
            log.error("发送系统通知邮件失败", e);
            return Result.error("发送失败: " + e.getMessage());
        }
    }

    /**
     * 发送欢迎邮件
     */
    @PostMapping("/welcome")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> sendWelcomeEmail(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            
            boolean success = emailService.sendWelcomeEmail(userId);
            if (success) {
                return Result.success("欢迎邮件发送成功");
            } else {
                return Result.error("欢迎邮件发送失败");
            }
        } catch (Exception e) {
            log.error("发送欢迎邮件失败", e);
            return Result.error("发送失败: " + e.getMessage());
        }
    }

    /**
     * 发送密码重置邮件
     */
    @PostMapping("/password-reset")
    public Result<String> sendPasswordResetEmail(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            String resetToken = request.get("resetToken").toString();
            
            boolean success = emailService.sendPasswordResetEmail(userId, resetToken);
            if (success) {
                return Result.success("密码重置邮件发送成功");
            } else {
                return Result.error("密码重置邮件发送失败");
            }
        } catch (Exception e) {
            log.error("发送密码重置邮件失败", e);
            return Result.error("发送失败: " + e.getMessage());
        }
    }

    /**
     * 发送设备状态异常邮件
     */
    @PostMapping("/device-alert")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> sendDeviceAlert(@RequestBody Map<String, Object> request) {
        try {
            Long deviceId = Long.valueOf(request.get("deviceId").toString());
            String alertType = request.get("alertType").toString();
            String message = request.get("message").toString();
            
            boolean success = emailService.sendDeviceAlert(deviceId, alertType, message);
            if (success) {
                return Result.success("设备状态异常邮件发送成功");
            } else {
                return Result.error("设备状态异常邮件发送失败");
            }
        } catch (Exception e) {
            log.error("发送设备状态异常邮件失败", e);
            return Result.error("发送失败: " + e.getMessage());
        }
    }

    /**
     * 发送每日统计报告
     */
    @PostMapping("/daily-report")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> sendDailyReport(@RequestBody Map<String, Object> request) {
        try {
            Long adminId = Long.valueOf(request.get("adminId").toString());
            @SuppressWarnings("unchecked")
            Map<String, Object> statistics = (Map<String, Object>) request.get("statistics");
            
            boolean success = emailService.sendDailyReport(adminId, statistics);
            if (success) {
                return Result.success("每日统计报告邮件发送成功");
            } else {
                return Result.error("每日统计报告邮件发送失败");
            }
        } catch (Exception e) {
            log.error("发送每日统计报告邮件失败", e);
            return Result.error("发送失败: " + e.getMessage());
        }
    }

    /**
     * 发送批量邮件
     */
    @PostMapping("/bulk")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> sendBulkEmail(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Long> userIds = (List<Long>) request.get("userIds");
            String subject = request.get("subject").toString();
            String content = request.get("content").toString();
            
            boolean success = emailService.sendBulkEmail(userIds, subject, content);
            if (success) {
                return Result.success("批量邮件发送成功");
            } else {
                return Result.error("批量邮件发送失败");
            }
        } catch (Exception e) {
            log.error("发送批量邮件失败", e);
            return Result.error("发送失败: " + e.getMessage());
        }
    }

    /**
     * 发送自定义邮件
     */
    @PostMapping("/custom")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> sendCustomEmail(@RequestBody Map<String, Object> request) {
        try {
            String to = request.get("to").toString();
            String subject = request.get("subject").toString();
            String content = request.get("content").toString();
            Boolean isHtml = request.get("isHtml") != null ? Boolean.valueOf(request.get("isHtml").toString()) : false;
            
            boolean success = emailService.sendCustomEmail(to, subject, content, isHtml);
            if (success) {
                return Result.success("自定义邮件发送成功");
            } else {
                return Result.error("自定义邮件发送失败");
            }
        } catch (Exception e) {
            log.error("发送自定义邮件失败", e);
            return Result.error("发送失败: " + e.getMessage());
        }
    }

    /**
     * 检查邮件服务状态
     */
    @GetMapping("/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> checkEmailServiceStatus() {
        try {
            Map<String, Object> status = emailService.checkEmailServiceStatus();
            return Result.success("查询成功", status);
        } catch (Exception e) {
            log.error("检查邮件服务状态失败", e);
            return Result.error("检查失败: " + e.getMessage());
        }
    }

    /**
     * 获取邮件模板
     */
    @GetMapping("/template/{templateType}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> getEmailTemplate(@PathVariable String templateType) {
        try {
            Map<String, Object> variables = Map.of(
                "userName", "测试用户",
                "appName", "智能会议管理系统",
                "baseUrl", "http://localhost:3000",
                "currentTime", java.time.LocalDateTime.now()
            );
            
            String template = emailService.getEmailTemplate(templateType, variables);
            return Result.success("查询成功", template);
        } catch (Exception e) {
            log.error("获取邮件模板失败", e);
            return Result.error("获取失败: " + e.getMessage());
        }
    }

    /**
     * 测试邮件发送
     */
    @PostMapping("/test")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> testEmail(@RequestBody Map<String, Object> request) {
        try {
            String to = request.get("to").toString();
            String subject = "测试邮件";
            String content = "这是一封测试邮件，用于验证邮件服务是否正常工作。";
            
            boolean success = emailService.sendCustomEmail(to, subject, content, false);
            if (success) {
                return Result.success("测试邮件发送成功");
            } else {
                return Result.error("测试邮件发送失败");
            }
        } catch (Exception e) {
            log.error("测试邮件发送失败", e);
            return Result.error("测试失败: " + e.getMessage());
        }
    }

    /**
     * 获取邮件模板类型列表
     */
    @GetMapping("/template-types")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<Map<String, Object>>> getTemplateTypes() {
        try {
            List<Map<String, Object>> templateTypes = List.of(
                Map.of("type", "meeting_reminder", "description", "会议提醒"),
                Map.of("type", "reservation_approval", "description", "预约审核结果"),
                Map.of("type", "fault_report", "description", "故障报告通知"),
                Map.of("type", "system_notification", "description", "系统通知"),
                Map.of("type", "welcome", "description", "欢迎邮件"),
                Map.of("type", "password_reset", "description", "密码重置"),
                Map.of("type", "device_alert", "description", "设备状态异常"),
                Map.of("type", "daily_report", "description", "每日统计报告")
            );
            return Result.success("查询成功", templateTypes);
        } catch (Exception e) {
            log.error("获取邮件模板类型失败", e);
            return Result.error("获取失败: " + e.getMessage());
        }
    }
}
