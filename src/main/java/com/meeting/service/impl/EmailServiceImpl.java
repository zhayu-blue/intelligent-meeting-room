package com.meeting.service.impl;

import com.meeting.entity.FaultReport;
import com.meeting.entity.MeetingReservation;
import com.meeting.service.IEmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 邮件服务实现
 */
@Slf4j
@Service
public class EmailServiceImpl implements IEmailService {

    // 暂时禁用邮件功能，避免启动错误
    private static final boolean EMAIL_ENABLED = false;

    @Override
    public boolean sendMeetingReminder(Long userId, MeetingReservation reservation) {
        if (!EMAIL_ENABLED) {
            log.info("邮件功能已禁用，跳过发送会议提醒: userId={}", userId);
            return true;
        }
        // TODO: 实现邮件发送
        return false;
    }

    @Override
    public boolean sendReservationApproval(Long userId, MeetingReservation reservation, boolean approved) {
        if (!EMAIL_ENABLED) {
            log.info("邮件功能已禁用，跳过发送预约审核结果: userId={}, approved={}", userId, approved);
            return true;
        }
        // TODO: 实现邮件发送
        return false;
    }

    @Override
    public boolean sendFaultReportNotification(List<Long> adminIds, FaultReport faultReport) {
        if (!EMAIL_ENABLED) {
            log.info("邮件功能已禁用，跳过发送故障报告通知: adminIds={}", adminIds);
            return true;
        }
        // TODO: 实现邮件发送
        return false;
    }

    @Override
    public boolean sendSystemNotification(List<Long> userIds, String title, String content) {
        if (!EMAIL_ENABLED) {
            log.info("邮件功能已禁用，跳过发送系统通知: userIds={}", userIds);
            return true;
        }
        // TODO: 实现邮件发送
        return false;
    }

    @Override
    public boolean sendWelcomeEmail(Long userId) {
        if (!EMAIL_ENABLED) {
            log.info("邮件功能已禁用，跳过发送欢迎邮件: userId={}", userId);
            return true;
        }
        // TODO: 实现邮件发送
        return false;
    }

    @Override
    public boolean sendPasswordResetEmail(Long userId, String resetToken) {
        if (!EMAIL_ENABLED) {
            log.info("邮件功能已禁用，跳过发送密码重置邮件: userId={}", userId);
            return true;
        }
        // TODO: 实现邮件发送
        return false;
    }

    @Override
    public boolean sendDeviceAlert(Long deviceId, String alertType, String message) {
        if (!EMAIL_ENABLED) {
            log.info("邮件功能已禁用，跳过发送设备警报: deviceId={}", deviceId);
            return true;
        }
        // TODO: 实现邮件发送
        return false;
    }

    @Override
    public boolean sendDailyReport(Long adminId, Map<String, Object> statistics) {
        if (!EMAIL_ENABLED) {
            log.info("邮件功能已禁用，跳过发送每日报告: adminId={}", adminId);
            return true;
        }
        // TODO: 实现邮件发送
        return false;
    }

    @Override
    public boolean sendBulkEmail(List<Long> userIds, String subject, String content) {
        if (!EMAIL_ENABLED) {
            log.info("邮件功能已禁用，跳过发送批量邮件: userIds={}", userIds);
            return true;
        }
        // TODO: 实现邮件发送
        return false;
    }

    @Override
    public boolean sendCustomEmail(String to, String subject, String content, boolean isHtml) {
        if (!EMAIL_ENABLED) {
            log.info("邮件功能已禁用，跳过发送自定义邮件: to={}", to);
            return true;
        }
        // TODO: 实现邮件发送
        return false;
    }

    @Override
    public Map<String, Object> checkEmailServiceStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("enabled", EMAIL_ENABLED);
        status.put("message", EMAIL_ENABLED ? "邮件服务正常" : "邮件服务已禁用");
        return status;
    }

    @Override
    public String getEmailTemplate(String templateType, Map<String, Object> variables) {
        if (!EMAIL_ENABLED) {
            return "邮件功能已禁用";
        }
        // TODO: 实现模板渲染
        return "模板功能待实现";
    }
}
