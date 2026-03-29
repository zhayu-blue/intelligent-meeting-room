package com.meeting.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.meeting.entity.FaultReport;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 故障上报服务接口
 */
public interface IFaultReportService {

    /**
     * 创建故障上报
     */
    boolean createFaultReport(FaultReport faultReport);

    /**
     * 分页查询故障上报
     */
    IPage<FaultReport> getFaultReportPage(int page, int size, Long roomId, Integer status, Integer faultType);

    /**
     * 根据ID获取故障上报详情
     */
    FaultReport getFaultReportById(Long id);

    /**
     * 更新故障状态
     */
    boolean updateFaultStatus(Long id, Integer status, Long handlerId, String handlerName, String handleDescription);

    /**
     * 分配故障处理人
     */
    boolean assignFaultHandler(Long id, Long handlerId, String handlerName);

    /**
     * 获取故障统计信息
     */
    Map<String, Object> getFaultStatistics(Long roomId);

    /**
     * 获取最近的故障上报
     */
    List<FaultReport> getRecentFaultReports(int limit);

    /**
     * 根据时间范围查询故障
     */
    List<FaultReport> getFaultReportsByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取处理中的故障
     */
    List<FaultReport> getProcessingFaultReports();

    /**
     * 获取超时未处理的故障
     */
    List<FaultReport> getOverdueFaultReports(int hours);

    /**
     * 删除故障上报
     */
    boolean deleteFaultReport(Long id);

    /**
     * 批量更新故障状态
     */
    boolean batchUpdateFaultStatus(List<Long> ids, Integer status);

    /**
     * 获取故障处理进度
     */
    Map<String, Object> getFaultProgress();
}
