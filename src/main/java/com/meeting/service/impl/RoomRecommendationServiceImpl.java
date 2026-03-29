package com.meeting.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.meeting.dto.RecommendationRequestDTO;
import com.meeting.dto.RoomRecommendationDTO;
import com.meeting.dto.UserPreferenceDTO;
import com.meeting.entity.MeetingRoom;
import com.meeting.mapper.MeetingRoomMapper;
import com.meeting.service.IRoomRecommendationService;
import com.meeting.service.IUserBehaviorAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 会议室推荐服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoomRecommendationServiceImpl implements IRoomRecommendationService {

    private final MeetingRoomMapper meetingRoomMapper;
    private final IUserBehaviorAnalysisService userBehaviorAnalysisService;

    // 推荐算法权重配置
    @Value("${recommendation.weight.capacity:0.3}")
    private double capacityWeight;
    
    @Value("${recommendation.weight.location:0.2}")
    private double locationWeight;
    
    @Value("${recommendation.weight.equipment:0.2}")
    private double equipmentWeight;
    
    @Value("${recommendation.weight.userPreference:0.2}")
    private double userPreferenceWeight;
    
    @Value("${recommendation.weight.availability:0.1}")
    private double availabilityWeight;

    @Override
    public List<RoomRecommendationDTO> getRecommendedRooms(RecommendationRequestDTO request) {
        List<MeetingRoom> availableRooms = getAvailableRooms(request);
        List<RoomRecommendationDTO> recommendations = new ArrayList<>();

        for (MeetingRoom room : availableRooms) {
            RoomRecommendationDTO recommendation = new RoomRecommendationDTO();
            recommendation.setRoomId(room.getId());
            recommendation.setRoomName(room.getRoomName());
            recommendation.setCapacity(room.getCapacity());
            recommendation.setLocation(room.getLocation());
            
            // 计算匹配度
            double matchScore = calculateAdvancedRoomMatchScore(room, request);
            recommendation.setRecommendationScore(matchScore);
            
            // 生成推荐理由
            String reason = generateAdvancedRecommendationReason(room, request, matchScore);
            recommendation.setRecommendationReason(reason);
            
            recommendations.add(recommendation);
        }

        // 按匹配度排序
        recommendations.sort((a, b) -> Double.compare(b.getRecommendationScore(), a.getRecommendationScore()));

        // 限制返回数量
        int limit = request.getLimit() != null ? request.getLimit() : 5;
        return recommendations.stream().limit(limit).collect(Collectors.toList());
    }

    @Override
    public List<RoomRecommendationDTO> getBehaviorBasedRecommendations(Long userId, Integer attendeeCount) {
        // TODO: 基于用户行为的推荐逻辑
        return new ArrayList<>();
    }

    @Override
    public List<RoomRecommendationDTO> getHistoryBasedRecommendations(Long userId, RecommendationRequestDTO request) {
        // TODO: 基于历史预约的推荐逻辑
        return new ArrayList<>();
    }

    @Override
    public List<RoomRecommendationDTO> getSimilarUserRecommendations(Long userId, RecommendationRequestDTO request) {
        // TODO: 基于相似用户的推荐逻辑
        return new ArrayList<>();
    }

    @Override
    public double calculateRoomMatchScore(Long roomId, RecommendationRequestDTO request) {
        MeetingRoom room = meetingRoomMapper.selectById(roomId);
        if (room == null) return 0.0;

        double score = 0.0;

        // 容量匹配度 (40%)
        int attendeeCount = request.getAttendeeCount();
        if (room.getCapacity() >= attendeeCount) {
            double capacityRatio = (double) attendeeCount / room.getCapacity();
            score += (1.0 - Math.abs(capacityRatio - 0.7)) * 0.4; // 理想容量利用率70%
        }

        // 位置偏好 (20%)
        if (request.getPreferredLocations() != null && 
            !request.getPreferredLocations().isEmpty() &&
            request.getPreferredLocations().stream().anyMatch(loc -> room.getLocation().contains(loc))) {
            score += 0.2;
        }

        // 设备匹配度 (20%)
        if (request.getRequiredEquipment() != null && 
            !request.getRequiredEquipment().isEmpty()) {
            // TODO: 根据设备需求计算匹配度
            score += 0.2;
        }

        // 历史使用频率 (20%)
        // TODO: 根据用户历史使用频率计算
        score += 0.1;

        return Math.min(score, 1.0);
    }

    @Override
    public void updateRecommendationWeights() {
        // TODO: 更新推荐算法权重
        log.info("更新推荐算法权重");
    }

    private List<MeetingRoom> getAvailableRooms(RecommendationRequestDTO request) {
        QueryWrapper<MeetingRoom> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1)
                   .eq("deleted", 0);

        if (request.getAttendeeCount() != null) {
            queryWrapper.ge("capacity", request.getAttendeeCount());
        }

        if (request.getPreferredLocations() != null && !request.getPreferredLocations().isEmpty()) {
            for (String location : request.getPreferredLocations()) {
                queryWrapper.or().like("location", location);
            }
        }

        queryWrapper.orderByAsc("capacity");
        return meetingRoomMapper.selectList(queryWrapper);
    }

    /**
     * 高级会议室匹配度计算算法
     * 考虑用户偏好、历史行为、多维度特征
     */
    private double calculateAdvancedRoomMatchScore(MeetingRoom room, RecommendationRequestDTO request) {
        double score = 0.0;
        
        try {
            // 1. 容量匹配度 (30%)
            double capacityScore = calculateCapacityScore(room.getCapacity(), request.getAttendeeCount());
            score += capacityScore * capacityWeight;
            
            // 2. 位置匹配度 (20%)
            double locationScore = calculateLocationScore(room.getLocation(), request);
            score += locationScore * locationWeight;
            
            // 3. 设备匹配度 (20%)
            double equipmentScore = calculateEquipmentScore(room.getEquipment(), request);
            score += equipmentScore * equipmentWeight;
            
            // 4. 用户偏好匹配度 (20%)
            double userPreferenceScore = calculateUserPreferenceScore(room, request.getUserId());
            score += userPreferenceScore * userPreferenceWeight;
            
            // 5. 可用性匹配度 (10%)
            double availabilityScore = calculateAvailabilityScore(room, request);
            score += availabilityScore * availabilityWeight;
            
            log.debug("会议室 {} 匹配度计算: 容量={}, 位置={}, 设备={}, 偏好={}, 可用性={}, 总分={}", 
                    room.getRoomName(), capacityScore, locationScore, equipmentScore, userPreferenceScore, availabilityScore, score);
            
        } catch (Exception e) {
            log.error("计算会议室匹配度失败", e);
            return 0.0;
        }
        
        return Math.min(score, 100.0); // 限制最高100分
    }
    
    /**
     * 计算容量匹配度
     */
    private double calculateCapacityScore(int roomCapacity, int attendeeCount) {
        if (attendeeCount <= 0) return 0.0;
        
        double utilization = (double) attendeeCount / roomCapacity;
        
        if (utilization <= 0.5) return 60.0; // 空间太浪费
        if (utilization <= 0.7) return 90.0; // 适中
        if (utilization <= 0.9) return 100.0; // 最佳
        if (utilization <= 1.0) return 80.0; // 略拥挤
        return 0.0; // 容量不足
    }
    
    /**
     * 计算位置匹配度
     */
    private double calculateLocationScore(String roomLocation, RecommendationRequestDTO request) {
        if (request.getPreferredLocations() == null || request.getPreferredLocations().isEmpty()) {
            return 70.0; // 无偏好，给中等分数
        }
        
        boolean matches = request.getPreferredLocations().stream()
                .anyMatch(pref -> roomLocation.toLowerCase().contains(pref.toLowerCase()));
        
        return matches ? 100.0 : 40.0;
    }
    
    /**
     * 计算设备匹配度
     */
    private double calculateEquipmentScore(String roomEquipment, RecommendationRequestDTO request) {
        if (request.getRequiredEquipment() == null || request.getRequiredEquipment().isEmpty()) {
            return 70.0; // 无设备需求，给中等分数
        }
        
        int matchedEquipment = 0;
        int requiredEquipment = request.getRequiredEquipment().size();
        
        for (String equipment : request.getRequiredEquipment()) {
            if (roomEquipment != null && roomEquipment.toLowerCase().contains(equipment.toLowerCase())) {
                matchedEquipment++;
            }
        }
        
        if (matchedEquipment == 0) return 20.0;
        if (matchedEquipment == requiredEquipment) return 100.0;
        
        return (double) matchedEquipment / requiredEquipment * 80.0 + 20.0;
    }
    
    /**
     * 计算用户偏好匹配度
     */
    private double calculateUserPreferenceScore(MeetingRoom room, Long userId) {
        if (userId == null) return 70.0; // 无用户ID，给中等分数
        
        try {
            UserPreferenceDTO preference = userBehaviorAnalysisService.analyzeUserPreference(userId);
            double score = 70.0; // 基础分数
            
            // 会议室偏好匹配
            if (preference.getPreferredRoomIds() != null && preference.getPreferredRoomIds().contains(room.getId())) {
                score += 20.0;
            }
            
            // 楼层偏好匹配
            if (preference.getPreferredFloor() != null && room.getLocation() != null &&
                room.getLocation().contains(preference.getPreferredFloor())) {
                score += 10.0;
            }
            
            // 容量偏好匹配
            if (preference.getPreferredCapacity() != null) {
                int capacityDiff = Math.abs(room.getCapacity() - preference.getPreferredCapacity());
                if (capacityDiff <= 2) {
                    score += 15.0;
                } else if (capacityDiff <= 5) {
                    score += 8.0;
                }
            }
            
            return Math.min(score, 100.0);
        } catch (Exception e) {
            log.error("计算用户偏好匹配度失败", e);
            return 70.0;
        }
    }
    
    /**
     * 计算可用性匹配度
     */
    private double calculateAvailabilityScore(MeetingRoom room, RecommendationRequestDTO request) {
        // 这里可以集成会议室使用热度的计算
        // 暂时基于会议室状态给分
        if (room.getStatus() == null || room.getStatus() != 1) {
            return 0.0; // 会议室不可用
        }
        
        // 可以根据时间段的使用频率来调整分数
        // 使用频率低的会议室分数更高
        return 80.0; // 暂时给固定分数
    }
    
    /**
     * 生成高级推荐理由
     */
    private String generateAdvancedRecommendationReason(MeetingRoom room, RecommendationRequestDTO request, double matchScore) {
        List<String> reasons = new ArrayList<>();
        
        // 容量适配
        double utilization = (double) request.getAttendeeCount() / room.getCapacity() * 100;
        if (utilization >= 70 && utilization <= 90) {
            reasons.add("容量利用率最佳(" + String.format("%.0f", utilization) + "%)");
        } else if (utilization < 70) {
            reasons.add("空间宽敞舒适");
        } else if (utilization <= 100) {
            reasons.add("容量适中");
        }
        
        // 位置优势
        if (request.getPreferredLocations() != null && 
            !request.getPreferredLocations().isEmpty() &&
            request.getPreferredLocations().stream().anyMatch(loc -> room.getLocation().contains(loc))) {
            reasons.add("符合您的位置偏好");
        }
        
        // 设备匹配
        if (request.getRequiredEquipment() != null && !request.getRequiredEquipment().isEmpty()) {
            long matchedCount = request.getRequiredEquipment().stream()
                    .filter(e -> room.getEquipment() != null && room.getEquipment().toLowerCase().contains(e.toLowerCase()))
                    .count();
            if (matchedCount > 0) {
                reasons.add("设备匹配度高(" + matchedCount + "/" + request.getRequiredEquipment().size() + ")");
            }
        }
        
        // 用户偏好
        try {
            if (request.getUserId() != null) {
                UserPreferenceDTO preference = userBehaviorAnalysisService.analyzeUserPreference(request.getUserId());
                if (preference.getPreferredRoomIds() != null && preference.getPreferredRoomIds().contains(room.getId())) {
                    reasons.add("您经常使用此会议室");
                }
            }
        } catch (Exception e) {
            log.debug("获取用户偏好失败，跳过偏好理由生成");
        }
        
        // 匹配度说明
        if (matchScore >= 90) {
            reasons.add("综合匹配度极高");
        } else if (matchScore >= 80) {
            reasons.add("综合匹配度很高");
        } else if (matchScore >= 70) {
            reasons.add("综合匹配度较高");
        }
        
        return reasons.isEmpty() ? "推荐会议室" : String.join("，", reasons);
    }

    private String generateRecommendationReason(MeetingRoom room, RecommendationRequestDTO request) {
        List<String> reasons = new ArrayList<>();

        // 容量适配
        int attendeeCount = request.getAttendeeCount();
        if (room.getCapacity() >= attendeeCount) {
            double utilization = (double) attendeeCount / room.getCapacity() * 100;
            if (utilization >= 70 && utilization <= 90) {
                reasons.add("容量利用率适中(" + String.format("%.0f", utilization) + "%)");
            } else if (utilization < 70) {
                reasons.add("空间宽敞");
            }
        }

        // 位置优势
        if (request.getPreferredLocations() != null && 
            !request.getPreferredLocations().isEmpty() &&
            request.getPreferredLocations().stream().anyMatch(loc -> room.getLocation().contains(loc))) {
            reasons.add("位置符合偏好");
        }

        // 设备优势
        // TODO: 根据设备需求生成理由

        if (reasons.isEmpty()) {
            reasons.add("满足基本需求");
        }

        return String.join("，", reasons);
    }
}
