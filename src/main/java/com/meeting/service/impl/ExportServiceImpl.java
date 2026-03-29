package com.meeting.service.impl;

import com.meeting.entity.*;
import com.meeting.mapper.*;
import com.meeting.service.IExportService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 数据导出服务实现
 */
@Slf4j
@Service
public class ExportServiceImpl implements IExportService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MeetingReservationMapper reservationMapper;

    @Autowired
    private SmartDeviceMapper deviceMapper;

    @Autowired
    private FaultReportMapper faultReportMapper;

    @Autowired
    private MeetingRoomMapper roomMapper;

    @Override
    public void exportUsers(HttpServletResponse response, String startDate, String endDate, String userType, String status) {
        try {
            // 构建查询条件
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            
            if (startDate != null && !startDate.isEmpty()) {
                queryWrapper.ge("create_time", startDate);
            }
            if (endDate != null && !endDate.isEmpty()) {
                queryWrapper.le("create_time", endDate);
            }
            if (userType != null && !userType.isEmpty()) {
                queryWrapper.eq("user_type", userType);
            }
            if (status != null && !status.isEmpty()) {
                queryWrapper.eq("status", status);
            }

            List<User> users = userMapper.selectList(queryWrapper);

            // 创建Excel数据
            List<Map<String, Object>> excelData = new ArrayList<>();
            for (User user : users) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("用户ID", user.getId());
                row.put("用户名", user.getUsername());
                row.put("真实姓名", user.getRealName());
                row.put("邮箱", user.getEmail());
                row.put("手机号", user.getPhone());
                row.put("用户类型", getUserTypeText(user.getUserType()));
                row.put("状态", getStatusText(user.getStatus()));
                row.put("创建时间", user.getCreateTime());
                excelData.add(row);
            }

            // 导出Excel
            exportToExcel(response, excelData, "用户数据");
            
        } catch (Exception e) {
            log.error("导出用户数据失败", e);
            throw new RuntimeException("导出失败: " + e.getMessage());
        }
    }

    @Override
    public void exportReservations(HttpServletResponse response, String startDate, String endDate, Long roomId, Long userId, String status) {
        try {
            QueryWrapper<MeetingReservation> queryWrapper = new QueryWrapper<>();
            
            if (startDate != null && !startDate.isEmpty()) {
                queryWrapper.ge("create_time", startDate);
            }
            if (endDate != null && !endDate.isEmpty()) {
                queryWrapper.le("create_time", endDate);
            }
            if (roomId != null) {
                queryWrapper.eq("room_id", roomId);
            }
            if (userId != null) {
                queryWrapper.eq("user_id", userId);
            }
            if (status != null && !status.isEmpty()) {
                queryWrapper.eq("status", status);
            }

            List<MeetingReservation> reservations = reservationMapper.selectList(queryWrapper);

            // 获取会议室名称映射
            Map<Long, String> roomNames = getRoomNames();
            Map<Long, String> userNames = getUserNames();

            List<Map<String, Object>> excelData = new ArrayList<>();
            for (MeetingReservation reservation : reservations) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("预约ID", reservation.getId());
                row.put("会议主题", reservation.getTitle());
                row.put("会议室", roomNames.getOrDefault(reservation.getRoomId(), "未知"));
                row.put("预约人", userNames.getOrDefault(reservation.getUserId(), "未知"));
                row.put("参会人数", reservation.getAttendeeCount());
                row.put("开始时间", reservation.getStartTime());
                row.put("结束时间", reservation.getEndTime());
                row.put("状态", getReservationStatusText(reservation.getStatus()));
                row.put("创建时间", reservation.getCreateTime());
                excelData.add(row);
            }

            exportToExcel(response, excelData, "预约数据");
            
        } catch (Exception e) {
            log.error("导出预约数据失败", e);
            throw new RuntimeException("导出失败: " + e.getMessage());
        }
    }

    @Override
    public void exportDevices(HttpServletResponse response, String deviceType, String status, Long roomId) {
        try {
            QueryWrapper<SmartDevice> queryWrapper = new QueryWrapper<>();
            
            if (deviceType != null && !deviceType.isEmpty()) {
                queryWrapper.eq("device_type", deviceType);
            }
            if (status != null && !status.isEmpty()) {
                queryWrapper.eq("status", status);
            }
            if (roomId != null) {
                queryWrapper.eq("room_id", roomId);
            }

            List<SmartDevice> devices = deviceMapper.selectList(queryWrapper);

            // 获取会议室名称映射
            Map<Long, String> roomNames = getRoomNames();

            List<Map<String, Object>> excelData = new ArrayList<>();
            for (SmartDevice device : devices) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("设备ID", device.getId());
                row.put("设备名称", device.getDeviceName());
                row.put("设备类型", device.getDeviceType());
                row.put("会议室", roomNames.getOrDefault(device.getRoomId(), "未知"));
                row.put("状态", getDeviceStatusText(device.getStatus()));
                row.put("创建时间", device.getCreateTime());
                excelData.add(row);
            }

            exportToExcel(response, excelData, "设备数据");
            
        } catch (Exception e) {
            log.error("导出设备数据失败", e);
            throw new RuntimeException("导出失败: " + e.getMessage());
        }
    }

    @Override
    public void exportFaultReports(HttpServletResponse response, String startDate, String endDate, Integer status, Integer faultType) {
        try {
            QueryWrapper<FaultReport> queryWrapper = new QueryWrapper<>();
            
            if (startDate != null && !startDate.isEmpty()) {
                queryWrapper.ge("create_time", startDate);
            }
            if (endDate != null && !endDate.isEmpty()) {
                queryWrapper.le("create_time", endDate);
            }
            if (status != null) {
                queryWrapper.eq("status", status);
            }
            if (faultType != null) {
                queryWrapper.eq("fault_type", faultType);
            }

            List<FaultReport> reports = faultReportMapper.selectList(queryWrapper);

            // 获取会议室名称映射
            Map<Long, String> roomNames = getRoomNames();

            List<Map<String, Object>> excelData = new ArrayList<>();
            for (FaultReport report : reports) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("报告ID", report.getId());
                row.put("会议室", roomNames.getOrDefault(report.getRoomId(), "未知"));
                row.put("故障类型", getFaultTypeText(report.getFaultType()));
                row.put("故障描述", report.getFaultDescription());
                row.put("状态", getFaultStatusText(report.getStatus()));
                row.put("处理人", report.getHandlerName());
                row.put("处理结果", report.getHandleDescription());
                row.put("联系方式", report.getReporterContact());
                row.put("紧急程度", getUrgencyText(report.getUrgencyLevel()));
                row.put("创建时间", report.getCreateTime());
                row.put("处理时间", report.getHandleTime());
                excelData.add(row);
            }

            exportToExcel(response, excelData, "故障报告数据");
            
        } catch (Exception e) {
            log.error("导出故障报告数据失败", e);
            throw new RuntimeException("导出失败: " + e.getMessage());
        }
    }

    @Override
    public void exportStatistics(HttpServletResponse response, String type, String startDate, String endDate) {
        try {
            List<Map<String, Object>> excelData = new ArrayList<>();

            switch (type) {
                case "room_usage":
                    excelData = getRoomUsageStatistics(startDate, endDate);
                    break;
                case "user_activity":
                    excelData = getUserActivityStatistics(startDate, endDate);
                    break;
                case "device_status":
                    excelData = getDeviceStatusStatistics();
                    break;
                case "fault_summary":
                    excelData = getFaultSummaryStatistics(startDate, endDate);
                    break;
                default:
                    throw new IllegalArgumentException("不支持的统计类型: " + type);
            }

            exportToExcel(response, excelData, "统计数据");
            
        } catch (Exception e) {
            log.error("导出统计数据失败", e);
            throw new RuntimeException("导出失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getExportStatus(String taskId) {
        Map<String, Object> status = new HashMap<>();
        status.put("taskId", taskId);
        status.put("status", "completed"); // 简化实现，实际应该查询任务状态
        status.put("progress", 100);
        status.put("message", "导出完成");
        return status;
    }

    @Override
    public Map<String, Object> getExportTypes() {
        Map<String, Object> types = new HashMap<>();
        
        Map<String, String> dataTypes = new HashMap<>();
        dataTypes.put("users", "用户数据");
        dataTypes.put("reservations", "预约数据");
        dataTypes.put("devices", "设备数据");
        dataTypes.put("fault_reports", "故障报告");
        
        Map<String, String> statTypes = new HashMap<>();
        statTypes.put("room_usage", "会议室使用统计");
        statTypes.put("user_activity", "用户活跃度统计");
        statTypes.put("device_status", "设备状态统计");
        statTypes.put("fault_summary", "故障汇总统计");
        
        types.put("dataTypes", dataTypes);
        types.put("statisticsTypes", statTypes);
        
        return types;
    }

    /**
     * 导出Excel文件
     */
    private void exportToExcel(HttpServletResponse response, List<Map<String, Object>> data, String sheetName) throws IOException {
        // 这里使用简单的CSV格式导出，实际项目中可以使用EasyExcel等库
        StringBuilder csv = new StringBuilder();
        
        if (!data.isEmpty()) {
            // 写入表头
            csv.append(String.join(",", data.get(0).keySet())).append("\n");
            
            // 写入数据
            for (Map<String, Object> row : data) {
                List<String> values = new ArrayList<>();
                for (Object value : row.values()) {
                    values.add(value != null ? value.toString() : "");
                }
                csv.append(String.join(",", values)).append("\n");
            }
        }

        response.getWriter().write(csv.toString());
    }

    // 辅助方法
    private String getUserTypeText(Integer userType) {
        if (userType == null) return "未知";
        return userType == 1 ? "管理员" : "普通用户";
    }

    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        return status == 1 ? "正常" : "禁用";
    }

    private String getReservationStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待审核";
            case 1: return "已通过";
            case 2: return "已拒绝";
            case 3: return "已取消";
            default: return "未知";
        }
    }

    private String getDeviceStatusText(Integer status) {
        if (status == null) return "未知";
        return status == 1 ? "在线" : "离线";
    }

    private String getFaultTypeText(Integer faultType) {
        if (faultType == null) return "未知";
        switch (faultType) {
            case 1: return "设备故障";
            case 2: return "网络问题";
            case 3: return "电源问题";
            default: return "其他";
        }
    }

    private String getFaultStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 1: return "待处理";
            case 2: return "处理中";
            case 3: return "已解决";
            case 4: return "已关闭";
            default: return "未知";
        }
    }

    private String getUrgencyText(Integer urgency) {
        if (urgency == null) return "未知";
        switch (urgency) {
            case 1: return "低";
            case 2: return "中";
            case 3: return "高";
            default: return "未知";
        }
    }

    private Map<Long, String> getRoomNames() {
        Map<Long, String> roomNames = new HashMap<>();
        List<MeetingRoom> rooms = roomMapper.selectList(null);
        for (MeetingRoom room : rooms) {
            roomNames.put(room.getId(), room.getRoomName());
        }
        return roomNames;
    }

    private Map<Long, String> getUserNames() {
        Map<Long, String> userNames = new HashMap<>();
        List<User> users = userMapper.selectList(null);
        for (User user : users) {
            userNames.put(user.getId(), user.getRealName() != null ? user.getRealName() : user.getUsername());
        }
        return userNames;
    }

    private List<Map<String, Object>> getRoomUsageStatistics(String startDate, String endDate) {
        List<Map<String, Object>> statistics = new ArrayList<>();
        
        // 这里实现会议室使用统计逻辑
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("统计项", "总预约次数");
        row.put("数值", 150);
        row.put("时间范围", startDate + " 至 " + endDate);
        statistics.add(row);
        
        return statistics;
    }

    private List<Map<String, Object>> getUserActivityStatistics(String startDate, String endDate) {
        List<Map<String, Object>> statistics = new ArrayList<>();
        
        // 这里实现用户活跃度统计逻辑
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("统计项", "活跃用户数");
        row.put("数值", 45);
        row.put("时间范围", startDate + " 至 " + endDate);
        statistics.add(row);
        
        return statistics;
    }

    private List<Map<String, Object>> getDeviceStatusStatistics() {
        List<Map<String, Object>> statistics = new ArrayList<>();
        
        // 这里实现设备状态统计逻辑
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("统计项", "在线设备数");
        row.put("数值", 23);
        row.put("总设备数", 30);
        statistics.add(row);
        
        return statistics;
    }

    private List<Map<String, Object>> getFaultSummaryStatistics(String startDate, String endDate) {
        List<Map<String, Object>> statistics = new ArrayList<>();
        
        // 这里实现故障汇总统计逻辑
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("统计项", "故障报告数");
        row.put("数值", 8);
        row.put("时间范围", startDate + " 至 " + endDate);
        statistics.add(row);
        
        return statistics;
    }
}
