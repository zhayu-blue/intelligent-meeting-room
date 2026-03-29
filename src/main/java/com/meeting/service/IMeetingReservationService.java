package com.meeting.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.meeting.dto.ReservationDetailDTO;
import com.meeting.entity.MeetingReservation;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 会议预约服务接口
 */
public interface IMeetingReservationService extends IService<MeetingReservation> {

    /**
     * 获取指定时间范围内的预约
     */
    List<MeetingReservation> getReservationsInTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取用户的预约列表
     */
    List<MeetingReservation> getUserReservations(Long userId);

    /**
     * 获取会议室的预约列表
     */
    List<MeetingReservation> getRoomReservations(Long roomId);

    /**
     * 检查会议室是否可用
     */
    boolean isRoomAvailable(Long roomId, LocalDateTime startTime, LocalDateTime endTime, Long excludeReservationId);

    ReservationDetailDTO getReservationDetail(Long reservationId);

    /**
     * 创建预约
     */
    boolean createReservation(MeetingReservation reservation);

    /**
     * 获取用户预约详情
     */
    List<ReservationDetailDTO> getUserReservationDetails(Long userId);

    /**
     * 获取所有预约详情
     */
    List<ReservationDetailDTO> getAllReservationDetails();
    /**
     * 取消预约
     */
    boolean cancelReservation(Long reservationId, Long userId);

    /**
     * 审核预约
     */
    boolean auditReservation(Long reservationId, Integer status, String remark);
}
