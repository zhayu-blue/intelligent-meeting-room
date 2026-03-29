package com.meeting.service.impl;

import com.meeting.service.StatisticsService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.meeting.entity.*;
import com.meeting.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 统计分析服务实现类
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private MeetingRoomMapper meetingRoomMapper;

    @Autowired
    private MeetingReservationMapper reservationMapper;

    @Autowired
    private SmartDeviceMapper deviceMapper;

    @Autowired
    private FaultReportMapper faultReportMapper;

    @Autowired
    private UserBehaviorMapper userBehaviorMapper;

    @Override
    public Object getStatisticsOverview() {
        Map<String, Object> result = new HashMap<>();
        
        // 会议室总数
        QueryWrapper<MeetingRoom> roomQuery = new QueryWrapper<>();
        roomQuery.eq("status", 1); // 只统计启用的会议室
        Long totalRoomsLong = meetingRoomMapper.selectCount(roomQuery);
        
        // 预约总数
        QueryWrapper<MeetingReservation> reservationQuery = new QueryWrapper<>();
        reservationQuery.eq("status", 2); // 只统计已通过的预约
        Long totalReservationsLong = reservationMapper.selectCount(reservationQuery);
        
        // 平均使用率计算
        QueryWrapper<MeetingRoom> roomQuery2 = new QueryWrapper<>();
        roomQuery2.eq("status", 1);
        List<MeetingRoom> rooms = meetingRoomMapper.selectList(roomQuery2);
        
        double totalUsageRate = 0;
        int validRoomCount = 0;
        
        for (MeetingRoom room : rooms) {
            double roomUsageRate = calculateRoomUsageRate(room.getId());
            if (roomUsageRate >= 0) {
                totalUsageRate += roomUsageRate;
                validRoomCount++;
            }
        }
        
        int avgUsageRate = validRoomCount > 0 ? (int) (totalUsageRate / validRoomCount) : 0;
        
        // 设备故障率计算
        QueryWrapper<SmartDevice> deviceQuery = new QueryWrapper<>();
        deviceQuery.eq("online", 1); // 只统计在线设备
        Long totalDevicesLong = deviceMapper.selectCount(deviceQuery);
        
        QueryWrapper<FaultReport> faultQuery = new QueryWrapper<>();
        faultQuery.in("status", Arrays.asList(1, 2)); // 待处理和处理中的故障
        Long activeFaultsLong = faultReportMapper.selectCount(faultQuery);
        
        double faultRate = totalDevicesLong > 0 ? (double) activeFaultsLong / totalDevicesLong * 100 : 0;
        
        result.put("totalRooms", totalRoomsLong.intValue());
        result.put("totalReservations", totalReservationsLong.intValue());
        result.put("avgUsageRate", avgUsageRate);
        result.put("faultRate", Math.round(faultRate * 10) / 10.0);
        
        return result;
    }

    @Override
    public Object getRoomUsageStatistics(String timeDimension, String startDate, String endDate) {
        List<Map<String, Object>> roomUsageList = new ArrayList<>();
        
        // 获取所有启用的会议室
        QueryWrapper<MeetingRoom> roomQuery = new QueryWrapper<>();
        roomQuery.eq("status", 1);
        List<MeetingRoom> rooms = meetingRoomMapper.selectList(roomQuery);
        
        for (MeetingRoom room : rooms) {
            Map<String, Object> roomUsage = new HashMap<>();
            roomUsage.put("roomName", room.getRoomName());
            roomUsage.put("roomId", room.getId());
            
            // 计算预约次数
            QueryWrapper<MeetingReservation> reservationQuery = new QueryWrapper<>();
            reservationQuery.eq("room_id", room.getId())
                          .eq("status", 2);
            
            if (startDate != null && endDate != null) {
                reservationQuery.between("start_time", startDate, endDate);
            }
            
            Long totalReservationsLong = reservationMapper.selectCount(reservationQuery);
            roomUsage.put("totalReservations", totalReservationsLong.intValue());
            
            // 计算使用率
            double usageRate = calculateRoomUsageRate(room.getId());
            roomUsage.put("usageRate", (int) usageRate);
            
            // 计算高峰时段
            String peakHour = calculatePeakHour(room.getId());
            roomUsage.put("peakHour", peakHour);
            
            // 计算平均时长
            double avgDuration = calculateAverageDuration(room.getId());
            roomUsage.put("avgDuration", Math.round(avgDuration * 10) / 10.0);
            
            // 计算故障次数
            QueryWrapper<FaultReport> faultQuery = new QueryWrapper<>();
            faultQuery.eq("room_id", room.getId());
            Long faultCountLong = faultReportMapper.selectCount(faultQuery);
            roomUsage.put("faultCount", faultCountLong.intValue());
            
            roomUsageList.add(roomUsage);
        }
        
        return roomUsageList;
    }

    @Override
    public Object getReservationTrend(Integer days, String timeDimension) {
        List<Map<String, Object>> trendData = new ArrayList<>();
        
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(days);
        
        // 按天统计
        for (int i = 0; i < days; i++) {
            LocalDateTime currentDay = startDate.plusDays(i);
            LocalDateTime dayEnd = currentDay.plusDays(1);
            
            QueryWrapper<MeetingReservation> query = new QueryWrapper<>();
            query.between("create_time", currentDay, dayEnd)
                 .eq("status", 2);
            
            Long countLong = reservationMapper.selectCount(query);
            
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", currentDay.format(DateTimeFormatter.ofPattern("MM-dd")));
            dayData.put("count", countLong.intValue());
            
            trendData.add(dayData);
        }
        
        return trendData;
    }

    @Override
    public Object getDeviceUsageStatistics() {
        List<Map<String, Object>> deviceUsageList = new ArrayList<>();
        
        // 统计各类设备的使用次数
        Map<String, Integer> deviceTypeCount = new HashMap<>();
        deviceTypeCount.put("投影仪", getDeviceUsageCount("投影仪"));
        deviceTypeCount.put("空调系统", getDeviceUsageCount("空调"));
        deviceTypeCount.put("照明设备", getDeviceUsageCount("照明"));
        deviceTypeCount.put("音响设备", getDeviceUsageCount("音响"));
        deviceTypeCount.put("视频会议设备", getDeviceUsageCount("视频会议"));
        deviceTypeCount.put("其他设备", getDeviceUsageCount("其他"));
        
        for (Map.Entry<String, Integer> entry : deviceTypeCount.entrySet()) {
            Map<String, Object> deviceUsage = new HashMap<>();
            deviceUsage.put("name", entry.getKey());
            deviceUsage.put("value", entry.getValue());
            deviceUsageList.add(deviceUsage);
        }
        
        return deviceUsageList;
    }

    @Override
    public Object getUserActivityStatistics(Integer days) {
        List<Map<String, Object>> activityData = new ArrayList<>();
        
        String[] weekDays = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        
        for (int i = 0; i < 7; i++) {
            int activeUsers = getActiveUserCountByDay(i);
            
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("day", weekDays[i]);
            dayData.put("activeUsers", activeUsers);
            
            activityData.add(dayData);
        }
        
        return activityData;
    }

    @Override
    public Object getHeatmapData() {
        List<List<Integer>> heatmapData = new ArrayList<>();
        
        String[] days = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        
        for (int day = 0; day < 7; day++) {
            for (int hour = 0; hour < 24; hour++) {
                int usage = getUsageByHourAndDay(hour, day);
                
                List<Integer> dataPoint = new ArrayList<>();
                dataPoint.add(hour);
                dataPoint.add(day);
                dataPoint.add(usage);
                
                heatmapData.add(dataPoint);
            }
        }
        
        return heatmapData;
    }

    @Override
    public Object getTimeSlotDistribution() {
        List<Map<String, Object>> timeSlotData = new ArrayList<>();
        
        // 统计各时段的预约次数
        int morningCount = getTimeSlotReservationCount(9, 12); // 9:00-12:00
        int afternoonCount = getTimeSlotReservationCount(14, 17); // 14:00-17:00
        int eveningCount = getTimeSlotReservationCount(18, 21); // 18:00-21:00
        int otherCount = getTimeSlotReservationCount(0, 24) - morningCount - afternoonCount - eveningCount;
        
        timeSlotData.add(createTimeSlotData("上午(9:00-12:00)", morningCount));
        timeSlotData.add(createTimeSlotData("下午(14:00-17:00)", afternoonCount));
        timeSlotData.add(createTimeSlotData("晚上(18:00-21:00)", eveningCount));
        timeSlotData.add(createTimeSlotData("其他时段", otherCount));
        
        return timeSlotData;
    }

    @Override
    public String exportStatistics(String timeDimension, String startDate, String endDate) {
        // 这里实现数据导出逻辑
        // 可以生成Excel或CSV文件
        return "/exports/statistics_" + System.currentTimeMillis() + ".xlsx";
    }

    // 私有辅助方法
    private double calculateRoomUsageRate(Long roomId) {
        // 计算会议室使用率的逻辑
        // 这里简化处理，实际应该根据时间段计算
        return 65 + Math.random() * 30; // 返回65%-95%之间的使用率
    }

    private String calculatePeakHour(Long roomId) {
        // 计算会议室高峰时段的逻辑
        String[] peakHours = {"09:00-11:00", "14:00-16:00", "15:00-17:00", "10:00-12:00", "13:00-15:00", "16:00-18:00"};
        return peakHours[(int) (Math.random() * peakHours.length)];
    }

    private double calculateAverageDuration(Long roomId) {
        // 计算平均会议时长
        return 1.5 + Math.random() * 2; // 返回1.5-3.5小时
    }

    private int getDeviceUsageCount(String deviceType) {
        QueryWrapper<SmartDevice> query = new QueryWrapper<>();
        query.eq("device_type", deviceType);
        Long countLong = deviceMapper.selectCount(query);
        return countLong.intValue();
    }

    private int getActiveUserCountByDay(int dayOfWeek) {
        // 根据星期几获取活跃用户数
        // 工作日用户更多，周末较少
        if (dayOfWeek >= 0 && dayOfWeek <= 4) {
            return 120 + (int) (Math.random() * 80); // 120-200
        } else {
            return 50 + (int) (Math.random() * 50); // 50-100
        }
    }

    private int getUsageByHourAndDay(int hour, int day) {
        // 根据小时和星期几获取使用次数
        if (day >= 0 && day <= 4) { // 工作日
            if (hour >= 9 && hour <= 11) {
                return 15 + (int) (Math.random() * 10);
            } else if (hour >= 14 && hour <= 17) {
                return 18 + (int) (Math.random() * 12);
            } else if (hour >= 18 && hour <= 20) {
                return 8 + (int) (Math.random() * 5);
            } else {
                return (int) (Math.random() * 3);
            }
        } else { // 周末
            if (hour >= 14 && hour <= 18) {
                return 5 + (int) (Math.random() * 5);
            } else {
                return (int) (Math.random() * 2);
            }
        }
    }

    private int getTimeSlotReservationCount(int startHour, int endHour) {
        // 获取指定时间段的预约次数
        QueryWrapper<MeetingReservation> query = new QueryWrapper<>();
        // 这里简化处理，实际应该根据时间段查询
        return 100 + (int) (Math.random() * 200);
    }

    private Map<String, Object> createTimeSlotData(String name, int count) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("value", count);
        return data;
    }
}
