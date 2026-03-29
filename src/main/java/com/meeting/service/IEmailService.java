package com.meeting.service;

import com.meeting.entity.MeetingReservation;
import com.meeting.entity.FaultReport;
import com.meeting.entity.UserNotification;

import java.util.List;
import java.util.Map;

/**
 * 邮件服务接口
 */
public interface IEmailService {

    /**
     * 发送会议提醒邮件
     */
    boolean sendMeetingReminder(Long userId, MeetingReservation reservation);

    /**
     * 发送预约审核结果邮件
     */
    boolean sendReservationApproval(Long userId, MeetingReservation reservation, boolean approved);

    /**
     * 发送故障报告通知邮件
     */
    boolean sendFaultReportNotification(List<Long> adminIds, FaultReport faultReport);

    /**
     * 发送系统通知邮件
     */
    boolean sendSystemNotification(List<Long> userIds, String title, String content);

    /**
     * 发送欢迎邮件
     */
    boolean sendWelcomeEmail(Long userId);

    /**
     * 发送密码重置邮件
     */
    boolean sendPasswordResetEmail(Long userId, String resetToken);

    /**
     * 发送设备状态异常邮件
     */
    boolean sendDeviceAlert(Long deviceId, String alertType, String message);

    /**
     * 发送每日统计报告
     */
    boolean sendDailyReport(Long adminId, Map<String, Object> statistics);

    /**
     * 发送批量邮件
     */
    boolean sendBulkEmail(List<Long> userIds, String subject, String content);

    /**
     * 检查邮件服务状态
     */
    Map<String, Object> checkEmailServiceStatus();

    /**
     * 获取邮件模板
     */
    String getEmailTemplate(String templateType, Map<String, Object> variables);

    /**
     * 发送自定义邮件
     */
    boolean sendCustomEmail(String to, String subject, String content, boolean isHtml);
}
