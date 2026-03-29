// src/main/java/com/meeting/controller/ReservationQrController.java
package com.meeting.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.meeting.common.Result;
import com.meeting.entity.MeetingReservation;
import com.meeting.entity.ReservationQrToken;
import com.meeting.service.IAttendeeService;
import com.meeting.service.IMeetingReservationService;
import com.meeting.service.IReservationQrTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/qr")
public class ReservationQrController {

    @Autowired
    private IReservationQrTokenService qrTokenService;

    @Autowired
    private IMeetingReservationService reservationService;

    @Autowired
    private IAttendeeService attendeeService;

    // 获取当前预约的 QR Token
    @GetMapping("/token/{reservationId}")
    public Result<Map<String, Object>> getQrToken(@PathVariable Long reservationId) {
        try {
            MeetingReservation reservation = reservationService.getById(reservationId);
            if (reservation == null) {
                return Result.error("预约不存在");
            }

            // 检查预约状态（只有已通过的才能生成二维码）
            if (reservation.getStatus() != 1) {
                return Result.error("只有已通过的预约才能生成签到码");
            }

            // 获取或生成 QR Token
            ReservationQrToken qrToken = qrTokenService.getQrToken(reservationId);
            String token = qrToken != null ? qrToken.getToken() : null;
            if (token == null) {
                token = qrTokenService.generateQrToken(reservationId, reservation.getStartTime());
                // 重新获取生成的token对象
                qrToken = qrTokenService.getQrToken(reservationId);
            }

            // 检查是否已过期
            boolean isExpired = false;
            boolean isCheckedIn = false;
            
            if (qrToken != null) {
                isExpired = qrToken.getExpireTime().isBefore(LocalDateTime.now());
                isCheckedIn = qrToken.getSigned() == 1;
            }

            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("isExpired", isExpired);
            result.put("isCheckedIn", isCheckedIn);
            result.put("expireTime", qrToken != null ? qrToken.getExpireTime() : null);

            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 扫码签到
    @PostMapping("/sign")
    public Result<Map<String, Object>> sign(@RequestBody SignRequest request) {
        try {
            String token = request.token;

            // 先检查token是否存在和是否过期
            List<ReservationQrToken> qrTokens = qrTokenService.list(
                    new QueryWrapper<ReservationQrToken>()
                            .eq("token", token)
                            .eq("deleted", 0)
            );

            if (qrTokens.isEmpty()) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "二维码无效");
                result.put("errorType", "INVALID_TOKEN");
                return Result.success(result);
            }

            ReservationQrToken qrToken = qrTokens.get(0);

            // 检查是否过期
            if (qrToken.getExpireTime().isBefore(LocalDateTime.now())) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "二维码已过期");
                result.put("errorType", "EXPIRED");
                result.put("expireTime", qrToken.getExpireTime());
                return Result.success(result);
            }

            // 检查是否已使用
            if (qrToken.getSigned() == 1) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "二维码已被使用");
                result.put("errorType", "ALREADY_USED");
                result.put("signTime", qrToken.getSignTime());
                return Result.success(result);
            }

            // 验证 token 并签到
            boolean success = qrTokenService.signByToken(token);

            Map<String, Object> result = new HashMap<>();
            result.put("success", success);

            if (success) {
                // 获取预约信息返回给前端
                MeetingReservation reservation = reservationService.getById(qrToken.getReservationId());
                result.put("message", "签到成功");
                result.put("reservationTitle", reservation.getTitle());
                result.put("roomName", reservation.getRoomId());
            } else {
                result.put("message", "签到失败");
            }

            return Result.success(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "系统错误，请稍后重试");
            result.put("errorType", "SYSTEM_ERROR");
            return Result.success(result);
        }
    }

    // ✅ 管理员查看签到统计（修改为使用 attendee 表）
    @GetMapping("/statistics/{reservationId}")
    public Result<Map<String, Object>> getStatistics(@PathVariable Long reservationId) {
        try {
            // 使用 attendee 表统计
            IAttendeeService.AttendeeStats stats = attendeeService.getStatistics(reservationId);

            Map<String, Object> result = new HashMap<>();
            result.put("total", stats.getTotal());
            result.put("checkedIn", stats.getCheckedIn());
            result.put("notCheckedIn", stats.getNotCheckedIn());

            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    // 实名签到
    @PostMapping("/sign-attendee")
    public Result<Map<String, Object>> signAttendee(@RequestBody SignAttendeeRequest request) {
        try {
            // 验证 token
            List<ReservationQrToken> qrTokens = qrTokenService.list(
                    new QueryWrapper<ReservationQrToken>()
                            .eq("token", request.token)
                            .eq("deleted", 0)
            );

            if (qrTokens.isEmpty()) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "二维码无效");
                result.put("errorType", "INVALID_TOKEN");
                return Result.success(result);
            }

            ReservationQrToken qrToken = qrTokens.get(0);

            // 检查是否过期
            if (qrToken.getExpireTime().isBefore(LocalDateTime.now())) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "二维码已过期");
                result.put("errorType", "EXPIRED");
                result.put("expireTime", qrToken.getExpireTime());
                return Result.success(result);
            }

            // 检查是否已使用
            if (qrToken.getSigned() == 1) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "二维码已被使用");
                result.put("errorType", "ALREADY_USED");
                result.put("signTime", qrToken.getSignTime());
                return Result.success(result);
            }

            // 实名签到
            boolean success = attendeeService.signAttendee(qrToken.getReservationId(), request.phone);

            Map<String, Object> result = new HashMap<>();
            result.put("success", success);

            if (success) {
                MeetingReservation reservation = reservationService.getById(qrToken.getReservationId());
                result.put("message", "签到成功");
                result.put("reservationTitle", reservation.getTitle());
                result.put("name", request.name);
                result.put("phone", request.phone);
            } else {
                result.put("message", "签到失败，手机号不在参会名单中");
                result.put("errorType", "NOT_IN_LIST");
            }

            return Result.success(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "系统错误，请稍后重试");
            result.put("errorType", "SYSTEM_ERROR");
            return Result.success(result);
        }
    }

    // 获取实名签到统计
    @GetMapping("/attendee-stats/{reservationId}")
    public Result<Object> getAttendeeStats(@PathVariable Long reservationId) {
        try {
            IAttendeeService.AttendeeStats stats = attendeeService.getStatistics(reservationId);
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    static class SignRequest {
        public String token;
    }

    static class SignAttendeeRequest {
        public String token;
        public String name;
        public String phone;
    }
}

