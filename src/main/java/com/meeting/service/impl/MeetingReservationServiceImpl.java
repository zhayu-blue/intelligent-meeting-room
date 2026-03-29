package com.meeting.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.meeting.dto.ReservationDetailDTO;
import com.meeting.entity.MeetingReservation;
import com.meeting.entity.MeetingRoom;
import com.meeting.entity.User;
import com.meeting.mapper.MeetingReservationMapper;
import com.meeting.service.IMeetingReservationService;
import com.meeting.service.IMeetingRoomService;
import com.meeting.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 会议预约服务实现类
 */
@Service
public class MeetingReservationServiceImpl extends ServiceImpl<MeetingReservationMapper, MeetingReservation> implements IMeetingReservationService {

    @Autowired
    private IMeetingRoomService meetingRoomService;
    
    @Autowired
    private IUserService userService;

    @Override
    public List<MeetingReservation> getReservationsInTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        QueryWrapper<MeetingReservation> queryWrapper = new QueryWrapper<>();
        queryWrapper.ge("start_time", startTime)
                   .le("end_time", endTime)
                   .eq("deleted", 0)
                   .orderByAsc("start_time");
        return this.list(queryWrapper);
    }

    // ... existing code ...

    /**
     * 获取用户的预约列表
     */
    @Override
    public List<MeetingReservation> getUserReservations(Long userId) {
        System.out.println("=== 查询用户预约 ===");
        System.out.println("用户ID: " + userId);
        
        QueryWrapper<MeetingReservation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                .orderByDesc("create_time");
        
        List<MeetingReservation> reservations = this.list(queryWrapper);
        System.out.println("查询结果数量: " + reservations.size());
        
        if (reservations.isEmpty()) {
            System.out.println("没有找到任何预约记录");
        } else {
            for (MeetingReservation reservation : reservations) {
                System.out.println("预约ID: " + reservation.getId() + 
                                 ", 标题: " + reservation.getTitle() + 
                                 ", 用户ID: " + reservation.getUserId());
            }
        }
        
        return reservations;
    }

    /**
     * 获取会议室的预约列表
     */
    @Override
    public List<MeetingReservation> getRoomReservations(Long roomId) {
        QueryWrapper<MeetingReservation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("room_id", roomId)
                .eq("deleted", 0)
                .orderByAsc("start_time");
        return this.list(queryWrapper);
    }

    /**
     * 检查会议室是否可用
     */
    @Override
    public boolean isRoomAvailable(Long roomId, LocalDateTime startTime, LocalDateTime endTime, Long excludeReservationId) {
        QueryWrapper<MeetingReservation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("room_id", roomId)
                .eq("deleted", 0)
                .ne("status", 2) // 排除已取消的预约
                .and(wrapper -> wrapper
                        .lt("start_time", endTime)
                        .gt("end_time", startTime)
                );

        if (excludeReservationId != null) {
            queryWrapper.ne("id", excludeReservationId);
        }

        return this.count(queryWrapper) == 0;
    }

    /**
     * 获取预约详情
     */
    @Override
    public ReservationDetailDTO getReservationDetail(Long reservationId) {
        MeetingReservation reservation = this.getById(reservationId);
        if (reservation == null) {
            return null;
        }

        ReservationDetailDTO detail = new ReservationDetailDTO();
        detail.setId(reservation.getId());
        detail.setUserId(reservation.getUserId());
        detail.setRoomId(reservation.getRoomId());
        detail.setTitle(reservation.getTitle());
        detail.setDescription(reservation.getDescription());
        detail.setStartTime(reservation.getStartTime());
        detail.setEndTime(reservation.getEndTime());
        detail.setStatus(reservation.getStatus());
        detail.setCreateTime(reservation.getCreateTime());

        // 获取会议室信息
        MeetingRoom room = meetingRoomService.getRoomById(reservation.getRoomId());
        if (room != null) {
            detail.setRoomName(room.getRoomName());
        }

        // 获取用户信息
        User user = userService.getById(reservation.getUserId());
        if (user != null) {
            detail.setUserName(user.getUsername());
        } else {
            detail.setUserName("未知用户");
        }

        return detail;
    }

    /**
     * 创建预约
     */
    @Override
    public boolean createReservation(MeetingReservation reservation) {
        // 检查会议室可用性
        if (!isRoomAvailable(reservation.getRoomId(), reservation.getStartTime(), reservation.getEndTime(), null)) {
            return false;
        }
        
        reservation.setCreateTime(LocalDateTime.now());
        reservation.setUpdateTime(LocalDateTime.now());
        reservation.setStatus(1); // 待审核
        
        return this.save(reservation);
    }

    /**
     * 取消预约
     */
    @Override
    public boolean cancelReservation(Long reservationId, Long userId) {
        MeetingReservation reservation = this.getById(reservationId);
        if (reservation != null) {
            if (!reservation.getUserId().equals(userId)) {
                throw new RuntimeException("只能取消自己的预约");
            }
            if (reservation.getStatus() == 2) {
                throw new RuntimeException("预约已取消");
            }
            if (reservation.getStatus() == 3) {
                reservation.setStatus(2);
                reservation.setUpdateTime(LocalDateTime.now());
                return this.updateById(reservation);
            } else if (reservation.getStatus() == 1) {
                reservation.setStatus(2);
                reservation.setUpdateTime(LocalDateTime.now());
                return this.updateById(reservation);
            } else {
                throw new RuntimeException("预约状态异常");
            }
        }
        throw new RuntimeException("预约不存在");
    }

    /**
     * 审核预约
     */
    @Override
    public boolean auditReservation(Long reservationId, Integer status, String remark) {
        MeetingReservation reservation = this.getById(reservationId);
        if (reservation != null) {
            if (reservation.getStatus() != 1) {
                throw new RuntimeException("只有待审核的预约才能审核");
            }
            reservation.setStatus(status);
            reservation.setRemark(remark);
            reservation.setUpdateTime(LocalDateTime.now());
            return this.updateById(reservation);
        }
        throw new RuntimeException("预约不存在");
    }

    // ... existing code ...

    @Override
    public List<ReservationDetailDTO> getUserReservationDetails(Long userId) {
        System.out.println("=== 获取用户预约详情 ===");
        System.out.println("用户 ID: " + userId);

        List<MeetingReservation> reservations = getUserReservations(userId);
        System.out.println("查询到的预约数量：" + reservations.size());

        List<ReservationDetailDTO> details = new ArrayList<>();

        for (MeetingReservation reservation : reservations) {
            System.out.println("处理预约 ID: " + reservation.getId());
            ReservationDetailDTO detail = getReservationDetail(reservation.getId());
            if (detail != null) {
                details.add(detail);
                System.out.println("添加预约详情：" + detail.getTitle());
            }
        }

        System.out.println("返回详情数量：" + details.size());
        return details;
    }
    @Override
    public List<ReservationDetailDTO> getAllReservationDetails() {
        QueryWrapper<MeetingReservation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("deleted", 0)
                   .orderByDesc("create_time");
        List<MeetingReservation> reservations = this.list(queryWrapper);
        List<ReservationDetailDTO> details = new ArrayList<>();
        
        for (MeetingReservation reservation : reservations) {
            ReservationDetailDTO detail = getReservationDetail(reservation.getId());
            if (detail != null) {
                details.add(detail);
            }
        }
        
        return details;
    }
}
