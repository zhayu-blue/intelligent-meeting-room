package com.meeting.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.meeting.entity.DeviceControlLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 设备控制日志Mapper
 */
@Mapper
public interface DeviceControlLogMapper extends BaseMapper<DeviceControlLog> {

    /**
     * 批量插入控制日志
     */
    int insertBatch(List<DeviceControlLog> logs);

    /**
     * 按日期范围统计控制次数
     */
    @Select("SELECT DATE(create_time) as date, COUNT(*) as count " +
            "FROM device_control_log " +
            "WHERE create_time >= #{startDate} AND create_time <= #{endDate} " +
            "GROUP BY DATE(create_time) " +
            "ORDER BY date")
    List<Map<String, Object>> getControlCountByDate(String startDate, String endDate);

    /**
     * 按控制类型统计
     */
    @Select("SELECT control_type, COUNT(*) as count " +
            "FROM device_control_log " +
            "WHERE create_time >= #{startDate} AND create_time <= #{endDate} " +
            "GROUP BY control_type " +
            "ORDER BY count DESC")
    List<Map<String, Object>> getControlCountByType(String startDate, String endDate);

    /**
     * 按用户统计控制次数
     */
    @Select("SELECT user_id, user_name, COUNT(*) as count " +
            "FROM device_control_log " +
            "WHERE create_time >= #{startDate} AND create_time <= #{endDate} " +
            "GROUP BY user_id, user_name " +
            "ORDER BY count DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> getTopUsersByControlCount(String startDate, String endDate, int limit);

    /**
     * 按设备统计控制次数
     */
    @Select("SELECT device_id, COUNT(*) as count " +
            "FROM device_control_log " +
            "WHERE create_time >= #{startDate} AND create_time <= #{endDate} " +
            "GROUP BY device_id " +
            "ORDER BY count DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> getTopDevicesByControlCount(String startDate, String endDate, int limit);

    /**
     * 统计失败的控制操作
     */
    @Select("SELECT control_type, COUNT(*) as count " +
            "FROM device_control_log " +
            "WHERE result != 1 AND create_time >= #{startDate} AND create_time <= #{endDate} " +
            "GROUP BY control_type " +
            "ORDER BY count DESC")
    List<Map<String, Object>> getFailedControlCountByType(String startDate, String endDate);

    /**
     * 获取平均执行时间
     */
    @Select("SELECT AVG(execution_time) as avg_time " +
            "FROM device_control_log " +
            "WHERE execution_time IS NOT NULL AND create_time >= #{startDate} AND create_time <= #{endDate}")
    Double getAverageExecutionTime(String startDate, String endDate);

    /**
     * 获取最近N小时的错误统计
     */
    @Select("SELECT HOUR(create_time) as hour, COUNT(*) as count " +
            "FROM device_control_log " +
            "WHERE result != 1 AND create_time >= DATE_SUB(NOW(), INTERVAL #{hours} HOUR) " +
            "GROUP BY HOUR(create_time) " +
            "ORDER BY hour")
    List<Map<String, Object>> getRecentErrorCountByHour(int hours);
}
