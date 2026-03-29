package com.meeting.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.meeting.entity.UserBehavior;
import com.meeting.mapper.UserBehaviorMapper;
import com.meeting.service.IUserBehaviorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 简化的用户行为服务实现
 */
@Slf4j
@Service
public class UserBehaviorServiceImpl extends ServiceImpl<UserBehaviorMapper, UserBehavior>
        implements IUserBehaviorService {

    @Override
    public void recordUserBehavior(Long userId, String actionType, Long targetId, String ipAddress) {
        UserBehavior behavior = new UserBehavior();
        behavior.setUserId(userId);
        behavior.setBehaviorType(actionType);
        behavior.setRoomId(targetId); // 使用 roomId 作为 targetId
        behavior.setIpAddress(ipAddress);
        behavior.setTimestamp(LocalDateTime.now());

        this.save(behavior);
        log.info("记录用户行为: 用户={}, 操作={}", userId, actionType);
    }

    @Override
    public List<UserBehavior> getUserBehaviors(Long userId, Integer limit) {
        QueryWrapper<UserBehavior> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .orderByDesc("timestamp");

        if (limit != null && limit > 0) {
            queryWrapper.last("LIMIT " + limit);
        }

        return this.list(queryWrapper);
    }

    @Override
    public Map<String, Object> getUserBehaviorStats(Long userId) {
        QueryWrapper<UserBehavior> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);

        List<UserBehavior> behaviors = this.list(queryWrapper);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalActions", behaviors.size());

        Map<String, Long> actionTypeStats = new HashMap<>();
        for (UserBehavior behavior : behaviors) {
            actionTypeStats.put(behavior.getBehaviorType(),
                actionTypeStats.getOrDefault(behavior.getBehaviorType(), 0L) + 1);
        }
        stats.put("actionTypeStats", actionTypeStats);

        return stats;
    }
    
    @Override
    public List<Map<String, Object>> getUserBehaviorForAnalysis(Long userId, int limit) {
        QueryWrapper<UserBehavior> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .orderByDesc("timestamp")
                   .last("LIMIT " + limit);
        
        List<UserBehavior> behaviors = this.list(queryWrapper);
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (UserBehavior behavior : behaviors) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", behavior.getId());
            item.put("userId", behavior.getUserId());
            item.put("behaviorType", behavior.getBehaviorType());
            item.put("roomId", behavior.getRoomId());
            item.put("action", behavior.getAction());
            item.put("timestamp", behavior.getTimestamp());
            result.add(item);
        }
        
        return result;
    }
    
    @Override
    public List<Map<String, Object>> getRoomUsageForAnalysis(int days) {
        // 简化实现，返回空列表
        return new ArrayList<>();
    }
    
    @Override
    public List<Map<String, Object>> getHistoricalDataForPrediction(int days) {
        // 简化实现，返回空列表
        return new ArrayList<>();
    }
    
    @Override
    public List<Map<String, Object>> getRecentUserBehaviors(int limit) {
        QueryWrapper<UserBehavior> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("timestamp")
                   .last("LIMIT " + limit);
        
        List<UserBehavior> behaviors = this.list(queryWrapper);
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (UserBehavior behavior : behaviors) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", behavior.getId());
            item.put("userId", behavior.getUserId());
            item.put("behaviorType", behavior.getBehaviorType());
            item.put("roomId", behavior.getRoomId());
            item.put("action", behavior.getAction());
            item.put("timestamp", behavior.getTimestamp());
            result.add(item);
        }
        
        return result;
    }
}
