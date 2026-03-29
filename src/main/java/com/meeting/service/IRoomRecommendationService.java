package com.meeting.service;

import com.meeting.dto.RecommendationRequestDTO;
import com.meeting.dto.RoomRecommendationDTO;

import java.util.List;

/**
 * 会议室推荐服务接口
 */
public interface IRoomRecommendationService {

    /**
     * 获取推荐会议室
     */
    List<RoomRecommendationDTO> getRecommendedRooms(RecommendationRequestDTO request);

    /**
     * 基于用户行为的智能推荐
     */
    List<RoomRecommendationDTO> getBehaviorBasedRecommendations(Long userId, Integer attendeeCount);

    /**
     * 基于历史预约的推荐
     */
    List<RoomRecommendationDTO> getHistoryBasedRecommendations(Long userId, RecommendationRequestDTO request);

    /**
     * 获取相似用户推荐
     */
    List<RoomRecommendationDTO> getSimilarUserRecommendations(Long userId, RecommendationRequestDTO request);

    /**
     * 计算会议室匹配度
     */
    double calculateRoomMatchScore(Long roomId, RecommendationRequestDTO request);

    /**
     * 更新推荐算法权重
     */
    void updateRecommendationWeights();
}
