package com.meeting.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.meeting.entity.DeviceControlLog;
import com.meeting.mapper.DeviceControlLogMapper;
import com.meeting.service.IDeviceControlLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 设备控制日志服务实现
 */
@Slf4j
@Service
public class DeviceControlLogServiceImpl implements IDeviceControlLogService {

    @Autowired
    private DeviceControlLogMapper deviceControlLogMapper;

    @Override
    public void logDeviceControl(Long deviceId, Long userId, String userName, String controlType, 
                                String controlData, Integer result, String errorMessage, 
                                Integer statusBefore, Integer statusAfter, String ipAddress, 
                                String userAgent, Long executionTime) {
        try {
            DeviceControlLog controlLog = new DeviceControlLog();
            controlLog.setDeviceId(deviceId);
            controlLog.setUserId(userId);
            controlLog.setUserName(userName);
            controlLog.setControlType(controlType);
            controlLog.setControlData(controlData);
            controlLog.setResult(result);
            controlLog.setErrorMessage(errorMessage);
            controlLog.setStatusBefore(statusBefore);
            controlLog.setStatusAfter(statusAfter);
            controlLog.setIpAddress(ipAddress);
            controlLog.setUserAgent(userAgent);
            controlLog.setExecutionTime(executionTime);
            controlLog.setCreateTime(LocalDateTime.now());

            deviceControlLogMapper.insert(controlLog);
            
            log.debug("设备控制日志记录成功: deviceId={}, userId={}, controlType={}, result={}", 
                    deviceId, userId, controlType, result);
        } catch (Exception e) {
            log.error("记录设备控制日志失败", e);
            // 不抛出异常，避免影响主要业务流程
        }
    }

    @Override
    public IPage<DeviceControlLog> getControlLogPage(int page, int size, Long deviceId, Long userId, 
                                                    String controlType, Integer result, String startDate, String endDate) {
        try {
            Page<DeviceControlLog> pageParam = new Page<>(page, size);
            QueryWrapper<DeviceControlLog> queryWrapper = buildQueryWrapper(deviceId, userId, controlType, result, startDate, endDate);
            
            queryWrapper.orderByDesc("create_time");
            
            return deviceControlLogMapper.selectPage(pageParam, queryWrapper);
        } catch (Exception e) {
            log.error("分页查询设备控制日志失败", e);
            throw new RuntimeException("查询失败: " + e.getMessage());
        }
    }

    @Override
    public List<DeviceControlLog> getControlLogList(Long deviceId, Long userId, String controlType, 
                                                    Integer result, String startDate, String endDate, int limit) {
        try {
            QueryWrapper<DeviceControlLog> queryWrapper = buildQueryWrapper(deviceId, userId, controlType, result, startDate, endDate);
            
            queryWrapper.orderByDesc("create_time");
            if (limit > 0) {
                queryWrapper.last("LIMIT " + limit);
            }
            
            return deviceControlLogMapper.selectList(queryWrapper);
        } catch (Exception e) {
            log.error("查询设备控制日志列表失败", e);
            throw new RuntimeException("查询失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getControlStatistics(String startDate, String endDate, Long deviceId) {
        try {
            Map<String, Object> statistics = new HashMap<>();
            
            QueryWrapper<DeviceControlLog> queryWrapper = new QueryWrapper<>();
            if (startDate != null && !startDate.isEmpty()) {
                queryWrapper.ge("create_time", startDate);
            }
            if (endDate != null && !endDate.isEmpty()) {
                queryWrapper.le("create_time", endDate);
            }
            if (deviceId != null) {
                queryWrapper.eq("device_id", deviceId);
            }

            // 总操作次数
            Long totalCount = deviceControlLogMapper.selectCount(queryWrapper);
            statistics.put("totalCount", totalCount);

            // 成功操作次数
            queryWrapper.eq("result", 1);
            Long successCount = deviceControlLogMapper.selectCount(queryWrapper);
            statistics.put("successCount", successCount);

            // 失败操作次数
            queryWrapper.clear();
            if (startDate != null && !startDate.isEmpty()) {
                queryWrapper.ge("create_time", startDate);
            }
            if (endDate != null && !endDate.isEmpty()) {
                queryWrapper.le("create_time", endDate);
            }
            if (deviceId != null) {
                queryWrapper.eq("device_id", deviceId);
            }
            queryWrapper.ne("result", 1);
            Long failureCount = deviceControlLogMapper.selectCount(queryWrapper);
            statistics.put("failureCount", failureCount);

            // 成功率
            double successRate = totalCount > 0 ? (double) successCount / totalCount * 100 : 0;
            statistics.put("successRate", Math.round(successRate * 100.0) / 100.0);

            // 平均执行时间
            queryWrapper.clear();
            if (startDate != null && !startDate.isEmpty()) {
                queryWrapper.ge("create_time", startDate);
            }
            if (endDate != null && !endDate.isEmpty()) {
                queryWrapper.le("create_time", endDate);
            }
            if (deviceId != null) {
                queryWrapper.eq("device_id", deviceId);
            }
            queryWrapper.isNotNull("execution_time");
            
            List<DeviceControlLog> logs = deviceControlLogMapper.selectList(queryWrapper);
            if (!logs.isEmpty()) {
                double avgExecutionTime = logs.stream()
                    .mapToLong(DeviceControlLog::getExecutionTime)
                    .average()
                    .orElse(0);
                statistics.put("avgExecutionTime", Math.round(avgExecutionTime * 100.0) / 100.0);
            } else {
                statistics.put("avgExecutionTime", 0);
            }

            return statistics;
        } catch (Exception e) {
            log.error("获取设备控制统计失败", e);
            throw new RuntimeException("统计查询失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getUserControlStatistics(Long userId, String startDate, String endDate) {
        try {
            Map<String, Object> statistics = new HashMap<>();
            
            QueryWrapper<DeviceControlLog> queryWrapper = new QueryWrapper<>();
            if (userId != null) {
                queryWrapper.eq("user_id", userId);
            }
            if (startDate != null && !startDate.isEmpty()) {
                queryWrapper.ge("create_time", startDate);
            }
            if (endDate != null && !endDate.isEmpty()) {
                queryWrapper.le("create_time", endDate);
            }

            // 用户操作总数
            Long totalCount = deviceControlLogMapper.selectCount(queryWrapper);
            statistics.put("totalCount", totalCount);

            // 按控制类型分组统计
            queryWrapper.select("control_type", "COUNT(*) as count");
            queryWrapper.groupBy("control_type");
            
            List<Map<String, Object>> typeStats = deviceControlLogMapper.selectMaps(queryWrapper);
            statistics.put("typeStatistics", typeStats);

            return statistics;
        } catch (Exception e) {
            log.error("获取用户控制统计失败", e);
            throw new RuntimeException("统计查询失败: " + e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> getControlTrend(String startDate, String endDate, String period) {
        try {
            List<Map<String, Object>> trend = new ArrayList<>();
            
            QueryWrapper<DeviceControlLog> queryWrapper = new QueryWrapper<>();
            if (startDate != null && !startDate.isEmpty()) {
                queryWrapper.ge("create_time", startDate);
            }
            if (endDate != null && !endDate.isEmpty()) {
                queryWrapper.le("create_time", endDate);
            }

            // 根据周期进行分组统计
            String dateFormat;
            switch (period) {
                case "hour":
                    dateFormat = "%Y-%m-%d %H:00:00";
                    break;
                case "day":
                    dateFormat = "%Y-%m-%d";
                    break;
                case "week":
                    dateFormat = "%Y-%u";
                    break;
                case "month":
                    dateFormat = "%Y-%m";
                    break;
                default:
                    dateFormat = "%Y-%m-%d";
            }

            queryWrapper.select("DATE_FORMAT(create_time, '" + dateFormat + "') as period, COUNT(*) as count");
            queryWrapper.groupBy("DATE_FORMAT(create_time, '" + dateFormat + "')");
            queryWrapper.orderByAsc("period");

            List<Map<String, Object>> results = deviceControlLogMapper.selectMaps(queryWrapper);
            
            for (Map<String, Object> result : results) {
                Map<String, Object> item = new HashMap<>();
                item.put("period", result.get("period"));
                item.put("count", result.get("count"));
                trend.add(item);
            }

            return trend;
        } catch (Exception e) {
            log.error("获取设备控制趋势失败", e);
            throw new RuntimeException("趋势查询失败: " + e.getMessage());
        }
    }

    @Override
    public boolean cleanExpiredLogs(int days) {
        try {
            LocalDateTime expireDate = LocalDateTime.now().minusDays(days);
            
            QueryWrapper<DeviceControlLog> queryWrapper = new QueryWrapper<>();
            queryWrapper.lt("create_time", expireDate);
            
            int deletedCount = deviceControlLogMapper.delete(queryWrapper);
            
            log.info("清理过期设备控制日志完成: 删除{}条记录", deletedCount);
            return true;
        } catch (Exception e) {
            log.error("清理过期设备控制日志失败", e);
            return false;
        }
    }

    @Override
    public void exportControlLogs(String startDate, String endDate, Long deviceId, Long userId, 
                                 String controlType, Integer result, String filePath) {
        try {
            QueryWrapper<DeviceControlLog> queryWrapper = buildQueryWrapper(deviceId, userId, controlType, result, startDate, endDate);
            queryWrapper.orderByDesc("create_time");
            
            List<DeviceControlLog> logs = deviceControlLogMapper.selectList(queryWrapper);
            
            // 这里可以导出到Excel或CSV文件
            // 实际实现可以使用EasyExcel等库
            log.info("导出设备控制日志: 文件路径={}, 记录数={}", filePath, logs.size());
            
        } catch (Exception e) {
            log.error("导出设备控制日志失败", e);
            throw new RuntimeException("导出失败: " + e.getMessage());
        }
    }

    @Override
    public List<DeviceControlLog> getRecentControls(int limit) {
        try {
            QueryWrapper<DeviceControlLog> queryWrapper = new QueryWrapper<>();
            queryWrapper.orderByDesc("create_time");
            if (limit > 0) {
                queryWrapper.last("LIMIT " + limit);
            }
            
            return deviceControlLogMapper.selectList(queryWrapper);
        } catch (Exception e) {
            log.error("获取最近控制操作失败", e);
            throw new RuntimeException("查询失败: " + e.getMessage());
        }
    }

    @Override
    public List<DeviceControlLog> getFailedControls(String startDate, String endDate) {
        try {
            QueryWrapper<DeviceControlLog> queryWrapper = new QueryWrapper<>();
            queryWrapper.ne("result", 1); // 非成功的操作
            
            if (startDate != null && !startDate.isEmpty()) {
                queryWrapper.ge("create_time", startDate);
            }
            if (endDate != null && !endDate.isEmpty()) {
                queryWrapper.le("create_time", endDate);
            }
            
            queryWrapper.orderByDesc("create_time");
            
            return deviceControlLogMapper.selectList(queryWrapper);
        } catch (Exception e) {
            log.error("获取失败控制操作失败", e);
            throw new RuntimeException("查询失败: " + e.getMessage());
        }
    }

    @Override
    public DeviceControlLog getControlLogById(Long id) {
        try {
            return deviceControlLogMapper.selectById(id);
        } catch (Exception e) {
            log.error("获取设备控制日志详情失败", e);
            throw new RuntimeException("查询失败: " + e.getMessage());
        }
    }

    @Override
    public void batchLogDeviceControls(List<DeviceControlLog> logs) {
        try {
            if (logs != null && !logs.isEmpty()) {
                // 设置创建时间
                LocalDateTime now = LocalDateTime.now();
                for (DeviceControlLog log : logs) {
                    if (log.getCreateTime() == null) {
                        log.setCreateTime(now);
                    }
                }
                
                deviceControlLogMapper.insertBatch(logs);
                log.debug("批量记录设备控制日志成功: {}条", logs.size());
            }
        } catch (Exception e) {
            log.error("批量记录设备控制日志失败", e);
            // 不抛出异常，避免影响主要业务流程
        }
    }

    /**
     * 构建查询条件
     */
    private QueryWrapper<DeviceControlLog> buildQueryWrapper(Long deviceId, Long userId, String controlType, 
                                                          Integer result, String startDate, String endDate) {
        QueryWrapper<DeviceControlLog> queryWrapper = new QueryWrapper<>();
        
        if (deviceId != null) {
            queryWrapper.eq("device_id", deviceId);
        }
        if (userId != null) {
            queryWrapper.eq("user_id", userId);
        }
        if (controlType != null && !controlType.isEmpty()) {
            queryWrapper.eq("control_type", controlType);
        }
        if (result != null) {
            queryWrapper.eq("result", result);
        }
        if (startDate != null && !startDate.isEmpty()) {
            queryWrapper.ge("create_time", startDate);
        }
        if (endDate != null && !endDate.isEmpty()) {
            queryWrapper.le("create_time", endDate);
        }
        
        return queryWrapper;
    }
}
