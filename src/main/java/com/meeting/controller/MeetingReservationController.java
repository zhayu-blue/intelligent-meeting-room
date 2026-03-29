package com.meeting.controller;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.meeting.annotation.TrackUserBehavior;
import com.meeting.common.Result;
import com.meeting.dto.ReservationDetailDTO;
import com.meeting.entity.Attendee;
import com.meeting.entity.MeetingReservation;
import com.meeting.service.IAttendeeService;
import com.meeting.service.IMeetingReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 会议预约控制器
 */
@RestController
@RequestMapping("/api/reservation")
@CrossOrigin(origins = "*")
public class MeetingReservationController {

    @Autowired
    private IMeetingReservationService meetingReservationService;

    @Autowired
    private IAttendeeService attendeeService;

    /**
     * 创建会议预约
     */
    @PostMapping("/create")
    @TrackUserBehavior("create_reservation")
    public Result<String> createReservation(@RequestBody CreateReservationRequest request) {
        try {
            // 将请求转换为实体
            MeetingReservation reservation = new MeetingReservation();
            reservation.setRoomId(request.roomId);
            reservation.setUserId(request.userId);
            reservation.setTitle(request.title);
            reservation.setDescription(request.description);
            reservation.setStartTime(request.startTime);
            reservation.setEndTime(request.endTime);
            reservation.setAttendeeCount(request.attendeeCount);
            reservation.setStatus(0); // 待审核

            // 先保存预约以生成ID
            boolean saveResult = meetingReservationService.createReservation(reservation);
            if (!saveResult) {
                return Result.error("预约创建失败，会议室可能已被占用");
            }

            // 保存参会人员
            if (request.attendees != null && !request.attendees.isEmpty()) {
                for (Attendee attendee : request.attendees) {
                    attendee.setReservationId(reservation.getId());
                    attendeeService.addAttendee(attendee);
                }
            }

            return Result.success("预约创建成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户的预约列表
     */
    @GetMapping("/my")
    public Result<List<ReservationDetailDTO>> getMyReservations(@RequestParam Long userId) {
        try {
            List<ReservationDetailDTO> reservations = meetingReservationService.getUserReservationDetails(userId);
            return Result.success(reservations);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取所有预约列表（管理员）
     */
    @GetMapping("/all")
    public Result<List<ReservationDetailDTO>> getAllReservations() {
        try {
            List<ReservationDetailDTO> reservations = meetingReservationService.getAllReservationDetails();
            return Result.success(reservations);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 审核预约（管理员）
     */
    @PostMapping("/audit")
    @TrackUserBehavior("audit_reservation")
    public Result<String> auditReservation(@RequestBody Map<String, Object> auditData) {
        try {
            Long id = Long.valueOf(auditData.get("id").toString());
            Integer status = Integer.valueOf(auditData.get("status").toString());
            String remark = auditData.get("remark").toString();

            meetingReservationService.auditReservation(id, status, remark);
            return Result.success("审核完成");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 取消预约
     */
    @PostMapping("/cancel")
    @TrackUserBehavior("cancel_reservation")
    public Result<String> cancelReservation(@RequestBody Map<String, Object> cancelData) {
        try {
            Long id = Long.valueOf(cancelData.get("id").toString());
            Long userId = Long.valueOf(cancelData.get("userId").toString());

            meetingReservationService.cancelReservation(id, userId);
            return Result.success("取消成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取预约的参会人员列表（新增）
     */
    @GetMapping("/attendees/{reservationId}")
    public Result<List<Attendee>> getAttendees(@PathVariable Long reservationId) {
        try {
            List<Attendee> attendees = attendeeService.getAttendeesByReservationId(reservationId);
            return Result.success(attendees);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 内部类：创建预约请求
    public static class CreateReservationRequest {
        public Long roomId;
        public Long userId;
        public String title;
        public String description;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        public LocalDateTime startTime;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        public LocalDateTime endTime;

        public Integer attendeeCount;
        public List<Attendee> attendees;
    }
}
