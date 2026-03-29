package com.meeting.config;

import com.meeting.entity.MeetingReservation;
import com.meeting.entity.UserNotification;
import com.meeting.service.IMeetingReservationService;
import com.meeting.service.IUserNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 定时任务配置
 */
@Configuration
@EnableScheduling
public class ScheduleConfig {

    @Autowired
    private IMeetingReservationService meetingReservationService;

    @Autowired
    private IUserNotificationService notificationService;

    /**
     * 每 5 分钟检查一次即将开始的会议
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void checkUpcomingReservations() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime fifteenMinutesLater = now.plusMinutes(15);

        List<MeetingReservation> upcomingReservations = meetingReservationService
                .getReservationsInTimeRange(now, fifteenMinutesLater);

        for (MeetingReservation reservation : upcomingReservations) {
            String title = "会议提醒";
            String content = String.format("您预约的会议 \"%s\" 将于 15 分钟后开始，请准时参加。",
                    reservation.getTitle());

            notificationService.createReservationReminder(
                    reservation.getUserId(),
                    reservation.getId(),
                    title,
                    content
            );
        }
    }
}
