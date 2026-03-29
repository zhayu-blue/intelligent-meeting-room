package com.meeting.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.meeting.entity.ReservationQrToken;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约QR Token服务接口
 */
public interface IReservationQrTokenService extends IService<ReservationQrToken> {

    /**
     * 为预约生成 QR Token（会议开始前15分钟过期）
     */
    String generateQrToken(Long reservationId, LocalDateTime startTime);

    /**
     * 验证 QR Token
     */
    boolean validateQrToken(String token, Long reservationId);

    /**
     * 获取预约的 QR Token
     */
    ReservationQrToken getQrToken(Long reservationId);

    /**
     * 使 QR Token 失效
     */
    boolean invalidateQrToken(String token);

    /**
     * 清理过期的 QR Token
     */
    void cleanExpiredTokens();

    /**
     * 批量生成 QR Token
     */
    List<String> batchGenerateQrTokens(List<Long> reservationIds, LocalDateTime startTime);

    /**
     * 通过 token 签到
     */
    boolean signByToken(String token);
}

