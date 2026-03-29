package com.meeting.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.meeting.entity.FaultReport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 故障上报Mapper接口
 */
@Mapper
public interface FaultReportMapper extends BaseMapper<FaultReport> {

    /**
     * 分页查询故障上报列表
     */
    IPage<FaultReport> getFaultReportPage(Page<FaultReport> page, @Param("roomId") Long roomId, 
                                          @Param("status") Integer status, @Param("faultType") Integer faultType);

    /**
     * 根据状态统计故障数量
     */
    List<Map<String, Object>> getFaultStatistics(@Param("roomId") Long roomId);

    /**
     * 获取最近的故障上报
     */
    List<FaultReport> getRecentFaultReports(@Param("limit") Integer limit);

    /**
     * 根据时间范围查询故障
     */
    List<FaultReport> getFaultReportsByTimeRange(@Param("startTime") LocalDateTime startTime,
                                              @Param("endTime") LocalDateTime endTime);

    /**
     * 获取处理中的故障
     */
    List<FaultReport> getProcessingFaultReports();

    /**
     * 获取超时未处理的故障
     */
    List<FaultReport> getOverdueFaultReports(@Param("hours") Integer hours);
}
