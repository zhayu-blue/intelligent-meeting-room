package com.meeting.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.meeting.entity.ReservationQrToken;
import com.meeting.mapper.ReservationQrTokenMapper;
import com.meeting.service.IReservationQrTokenService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 预约QR Token服务实现类
 */
@Service
public class ReservationQrTokenServiceImpl extends ServiceImpl<ReservationQrTokenMapper, ReservationQrToken> implements IReservationQrTokenService {

    @Override
    public String generateQrToken(Long reservationId, LocalDateTime startTime) {
        // 生成唯一 token
        String token = UUID.randomUUID().toString().replace("-", "");
        
        // 计算过期时间（会议开始前15分钟）
        LocalDateTime expireTime = startTime.minusMinutes(15);
        
        // 检查是否已有token，如果有则先失效
        QueryWrapper<ReservationQrToken> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("reservation_id", reservationId)
                   .eq("deleted", 0);
        
        // 使用list查询避免selectOne异常
        List<ReservationQrToken> existingTokens = this.list(queryWrapper);
        if (!existingTokens.isEmpty()) {
            for (ReservationQrToken existingToken : existingTokens) {
                existingToken.setDeleted(1);
                this.updateById(existingToken);
            }
        }
        
        // 创建新token
        ReservationQrToken qrToken = new ReservationQrToken();
        qrToken.setReservationId(reservationId);
        qrToken.setToken(token);
        qrToken.setExpireTime(expireTime);
        qrToken.setCreateTime(LocalDateTime.now());
        qrToken.setDeleted(0);
        
        this.save(qrToken);
        
        return token;
    }

    @Override
    public boolean validateQrToken(String token, Long reservationId) {
        QueryWrapper<ReservationQrToken> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("token", token)
                   .eq("reservation_id", reservationId)
                   .eq("deleted", 0)
                   .gt("expire_time", LocalDateTime.now());
        
        // 使用list查询避免selectOne异常
        List<ReservationQrToken> tokens = this.list(queryWrapper);
        return !tokens.isEmpty();
    }

    @Override
    public ReservationQrToken getQrToken(Long reservationId) {
        QueryWrapper<ReservationQrToken> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("reservation_id", reservationId)
                   .eq("deleted", 0)
                   .gt("expire_time", LocalDateTime.now());
        
        // 使用list查询避免selectOne异常
        List<ReservationQrToken> tokens = this.list(queryWrapper);
        if (tokens.isEmpty()) {
            return null;
        } else if (tokens.size() == 1) {
            return tokens.get(0);
        } else {
            // 如果有多个重复token，返回第一个并记录警告
            System.err.println("警告：找到多个预约ID '" + reservationId + "' 的QR token记录，返回第一个");
            return tokens.get(0);
        }
    }

    @Override
    public boolean invalidateQrToken(String token) {
        QueryWrapper<ReservationQrToken> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("token", token)
                   .eq("deleted", 0);
        
        // 使用list查询避免selectOne异常
        List<ReservationQrToken> tokens = this.list(queryWrapper);
        if (!tokens.isEmpty()) {
            for (ReservationQrToken qrToken : tokens) {
                qrToken.setDeleted(1);
                this.updateById(qrToken);
            }
            return true;
        }
        return false;
    }

    @Override
    public void cleanExpiredTokens() {
        QueryWrapper<ReservationQrToken> queryWrapper = new QueryWrapper<>();
        queryWrapper.lt("expire_time", LocalDateTime.now())
                   .eq("deleted", 0);
        
        List<ReservationQrToken> expiredTokens = this.list(queryWrapper);
        for (ReservationQrToken token : expiredTokens) {
            token.setDeleted(1);
        }
        
        if (!expiredTokens.isEmpty()) {
            this.updateBatchById(expiredTokens);
        }
    }
    @Override
    public List<String> batchGenerateQrTokens(List<Long> reservationIds, LocalDateTime startTime) {
        return reservationIds.stream()
                .map(reservationId -> generateQrToken(reservationId, startTime))
                .collect(Collectors.toList());
    }

    @Override
    public boolean signByToken(String token) {
        QueryWrapper<ReservationQrToken> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("token", token)
                .eq("deleted", 0)
                .gt("expire_time", LocalDateTime.now());

        // 使用list查询避免selectOne异常
        List<ReservationQrToken> tokens = this.list(queryWrapper);
        if (!tokens.isEmpty()) {
            ReservationQrToken qrToken = tokens.get(0);
            if (qrToken.getSigned() == 1) {
                throw new RuntimeException("二维码已被使用");
            }

            qrToken.setSigned(1);
            qrToken.setSignTime(LocalDateTime.now());
            return this.updateById(qrToken);
        }
        throw new RuntimeException("二维码无效或已过期");
    }
}

