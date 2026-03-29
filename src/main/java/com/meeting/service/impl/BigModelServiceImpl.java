package com.meeting.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.meeting.service.IBigModelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 大模型服务实现类 - 接入通义千问API进行深度数据分析
 */
@Slf4j
@Service
@SuppressWarnings("unchecked")
public class BigModelServiceImpl implements IBigModelService {

    @Value("${bigmodel.api.url:https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation}")
    private String apiUrl;

    @Value("${bigmodel.api.key:}")
    private String apiKey;

    @Value("${bigmodel.enabled:false}")
    private boolean enabled;

    private final RestTemplate restTemplate;

    public BigModelServiceImpl() {
        this.restTemplate = new RestTemplate();
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public boolean isApiAvailable() {
        if (!enabled || apiKey == null || apiKey.trim().isEmpty()) {
            return false;
        }
        
        try {
            Map<String, Object> testRequest = new HashMap<>();
            testRequest.put("model", "qwen-turbo");
            
            Map<String, Object> input = new HashMap<>();
            input.put("messages", List.of(
                Map.of("role", "user", "content", "测试")
            ));
            testRequest.put("input", input);
            
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("max_tokens", 10);
            testRequest.put("parameters", parameters);

            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("Content-Type", "application/json");

            org.springframework.http.HttpEntity<Map<String, Object>> entity = 
                new org.springframework.http.HttpEntity<>(testRequest, headers);

            org.springframework.http.ResponseEntity<String> response = 
                restTemplate.postForEntity(apiUrl, entity, String.class);
            
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.warn("大模型API不可用: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public Map<String, Object> analyzeUserBehavior(List<Map<String, Object>> userBehaviors) {
        if (!enabled) {
            return getMockAnalysisResult("user_behavior");
        }

        try {
            String prompt = buildUserBehaviorPrompt(userBehaviors);
            String response = callBigModel(prompt);
            return parseAnalysisResponse(response);
        } catch (Exception e) {
            log.error("大模型分析用户行为失败", e);
            return getMockAnalysisResult("user_behavior");
        }
    }

    @Override
    public Map<String, Object> analyzeRoomUsage(List<Map<String, Object>> roomUsageData) {
        if (!enabled) {
            return getMockAnalysisResult("room_usage");
        }

        try {
            String prompt = buildRoomUsagePrompt(roomUsageData);
            String response = callBigModel(prompt);
            return parseAnalysisResponse(response);
        } catch (Exception e) {
            log.error("大模型分析会议室使用失败", e);
            return getMockAnalysisResult("room_usage");
        }
    }

    @Override
    public String generateRecommendationReason(Map<String, Object> userProfile, Map<String, Object> roomInfo, Map<String, Object> context) {
        if (!enabled) {
            return getMockRecommendationReason(userProfile, roomInfo);
        }

        try {
            String prompt = buildRecommendationPrompt(userProfile, roomInfo, context);
            return parseRecommendationResponse(callBigModel(prompt));
        } catch (Exception e) {
            log.error("大模型生成推荐理由失败", e);
            return getMockRecommendationReason(userProfile, roomInfo);
        }
    }

    @Override
    public Map<String, Object> predictRoomDemand(List<Map<String, Object>> historicalData) {
        if (!enabled) {
            return getMockAnalysisResult("demand_prediction");
        }

        try {
            String prompt = buildDemandPredictionPrompt(historicalData);
            String response = callBigModel(prompt);
            return parseAnalysisResponse(response);
        } catch (Exception e) {
            log.error("大模型预测需求失败", e);
            return getMockAnalysisResult("demand_prediction");
        }
    }

    @Override
    public Map<String, Object> generateDashboardReport(Map<String, Object> allAnalysisData) {
        if (!enabled) {
            return getMockAnalysisResult("dashboard_report");
        }

        try {
            String prompt = buildDashboardPrompt(allAnalysisData);
            String response = callBigModel(prompt);
            return parseAnalysisResponse(response);
        } catch (Exception e) {
            log.error("大模型生成报告失败", e);
            return getMockAnalysisResult("dashboard_report");
        }
    }

    @Override
    public Map<String, Object> batchGenerateRecommendationReasons(List<Map<String, Object>> requests) {
        Map<String, Object> results = new HashMap<>();
        
        for (Map<String, Object> request : requests) {
            try {
                Map<String, Object> userProfile = (Map<String, Object>) request.get("userProfile");
                Map<String, Object> roomInfo = (Map<String, Object>) request.get("roomInfo");
                Map<String, Object> context = (Map<String, Object>) request.get("context");
                
                String reason = generateRecommendationReason(userProfile, roomInfo, context);
                results.put(roomInfo.get("roomId").toString(), reason);
            } catch (Exception e) {
                log.error("批量生成推荐理由失败", e);
                results.put(request.get("roomId").toString(), "推荐理由生成失败");
            }
        }

        return results;
    }

    // 私有方法 - 调用大模型API
    private String callBigModel(String prompt) {
        Map<String, Object> request = new HashMap<>();
        request.put("model", "qwen-turbo");
        
        Map<String, Object> input = new HashMap<>();
        input.put("messages", List.of(
            Map.of("role", "user", "content", prompt)
        ));
        request.put("input", input);
        
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("max_tokens", 2000);
        parameters.put("temperature", 0.7);
        request.put("parameters", parameters);

        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.set("Authorization", "Bearer " + apiKey);
        headers.set("Content-Type", "application/json");

        org.springframework.http.HttpEntity<Map<String, Object>> entity = 
            new org.springframework.http.HttpEntity<>(request, headers);

        org.springframework.http.ResponseEntity<String> response = 
            restTemplate.postForEntity(apiUrl, entity, String.class);
        
        if (response.getStatusCode().is2xxSuccessful()) {
            return extractContentFromResponse(response.getBody());
        }
        
        throw new RuntimeException("API调用失败: " + response.getStatusCode());
    }

    // 私有方法 - 从响应中提取内容
    private String extractContentFromResponse(String response) {
        try {
            JSONObject json = JSON.parseObject(response);
            return json.getJSONObject("output")
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");
        } catch (Exception e) {
            log.warn("解析大模型响应失败", e);
            return "";
        }
    }

    // 构建提示词的方法
    private String buildUserBehaviorPrompt(List<Map<String, Object>> userBehaviors) {
        return "基于以下用户行为数据，分析用户偏好和使用模式：" + JSON.toJSONString(userBehaviors) + 
               "请返回JSON格式的分析结果，包含preferences、patterns、characteristics和suggestions字段。";
    }

    private String buildRoomUsagePrompt(List<Map<String, Object>> roomUsageData) {
        return "基于以下会议室使用数据，分析使用效率和优化建议：" + JSON.toJSONString(roomUsageData) + 
               "请返回JSON格式的分析结果，包含peakHours、efficientRooms、inefficientRooms和optimizationSuggestions字段。";
    }

    private String buildRecommendationPrompt(Map<String, Object> userProfile, Map<String, Object> roomInfo, Map<String, Object> context) {
        return "基于用户画像：" + JSON.toJSONString(userProfile) + 
               "和会议室信息：" + JSON.toJSONString(roomInfo) + 
               "以及上下文：" + JSON.toJSONString(context) + 
               "生成一个简洁的推荐理由，说明为什么推荐这个会议室给用户。";
    }

    private String buildDemandPredictionPrompt(List<Map<String, Object>> historicalData) {
        return "基于以下历史数据，预测未来会议室需求：" + JSON.toJSONString(historicalData) + 
               "请返回JSON格式的预测结果，包含nextWeekTrend、peakDays和resourceRecommendations字段。";
    }

    private String buildDashboardPrompt(Map<String, Object> allAnalysisData) {
        return "基于以下综合分析数据，生成完整的管理报告：" + JSON.toJSONString(allAnalysisData) + 
               "请返回JSON格式的报告，包含userBehaviorAnalysis、roomUsageAnalysis、demandPrediction和recommendations字段。";
    }

    // 解析响应的方法
    private Map<String, Object> parseAnalysisResponse(String response) {
        try {
            if (response == null || response.trim().isEmpty()) {
                return getMockAnalysisResult("default");
            }
            return JSON.parseObject(response);
        } catch (Exception e) {
            log.warn("解析大模型响应失败，使用Mock数据", e);
            return getMockAnalysisResult("default");
        }
    }

    private String parseRecommendationResponse(String response) {
        if (response == null || response.trim().isEmpty()) {
            return "基于您的使用习惯，这个会议室非常适合您的需求";
        }
        return response.trim().replaceAll("^\"|\"$", "").replaceAll("^```json|```$", "").trim();
    }

    // Mock数据方法
    private Map<String, Object> getMockAnalysisResult(String type) {
        Map<String, Object> result = new HashMap<>();
        
        switch (type) {
            case "user_behavior":
                result.put("preferences", Map.of(
                    "capacity", "8-12人",
                    "location", "2楼、3楼",
                    "equipment", "投影仪、空调"
                ));
                result.put("patterns", Map.of(
                    "timePattern", "上午9-11点，下午2-4点",
                    "frequency", "每周3-4次"
                ));
                result.put("characteristics", Map.of(
                    "activityLevel", "高活跃",
                    "loyalty", "中等忠诚"
                ));
                result.put("suggestions", List.of(
                    "推荐更多2楼会议室",
                    "增加设备提醒功能",
                    "优化预约流程"
                ));
                break;
                
            case "room_usage":
                result.put("peakHours", List.of("9:00-11:00", "14:00-16:00"));
                result.put("efficientRooms", List.of("会议室A", "会议室B"));
                result.put("inefficientRooms", List.of("会议室D"));
                result.put("optimizationSuggestions", List.of(
                    "调整会议室定价策略",
                    "优化清洁维护时间",
                    "增加小型会议室数量"
                ));
                break;
                
            case "demand_prediction":
                result.put("nextWeekTrend", "稳步上升");
                result.put("peakDays", List.of("周二", "周三", "周四"));
                result.put("resourceRecommendations", List.of(
                    "增加2楼会议室供给",
                    "优化3楼设备配置"
                ));
                break;
                
            default:
                result.put("analysis", "Mock数据分析结果");
                break;
        }
        
        return result;
    }

    private String getMockRecommendationReason(Map<String, Object> userProfile, Map<String, Object> roomInfo) {
        String roomName = roomInfo.get("roomName").toString();
        String location = roomInfo.get("location").toString();
        Integer capacity = (Integer) roomInfo.get("capacity");
        
        if (location.contains("2楼")) {
            return "基于您的历史偏好，您经常使用2楼的会议室，" + roomName + "位于您熟悉的位置，便于快速找到。";
        } else if (capacity <= 10) {
            return "根据您的小型会议偏好，" + roomName + "的" + capacity + "人容量非常适合您的团队规模。";
        } else if (capacity >= 20) {
            return "考虑到您偶尔需要举办大型会议，" + roomName + "的" + capacity + "人容量能满足您的扩展需求。";
        } else {
            return "基于您的使用习惯，" + roomName + "的设备配置和位置都很符合您的需求。";
        }
    }
}
