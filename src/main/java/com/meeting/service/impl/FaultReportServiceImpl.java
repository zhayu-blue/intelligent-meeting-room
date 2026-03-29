package com.meeting.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.meeting.entity.FaultReport;
import com.meeting.mapper.FaultReportMapper;
import com.meeting.service.IFaultReportService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 故障上报服务实现类
 */
@Service
public class FaultReportServiceImpl extends ServiceImpl<FaultReportMapper, FaultReport> implements IFaultReportService {

    @Override
    public boolean createFaultReport(FaultReport faultReport) {
        if (faultReport.getCreateTime() == null) {
            faultReport.setCreateTime(LocalDateTime.now());
        }
        faultReport.setUpdateTime(LocalDateTime.now());
        faultReport.setStatus(FaultReport.FaultStatus.PENDING.getCode());
        
        return this.save(faultReport);
    }

    @Override
    public IPage<FaultReport> getFaultReportPage(int page, int size, Long roomId, Integer status, Integer faultType) {
        Page<FaultReport> pageParam = new Page<>(page, size);
        return baseMapper.getFaultReportPage(pageParam, roomId, status, faultType);
    }

    @Override
    public FaultReport getFaultReportById(Long id) {
        QueryWrapper<FaultReport> wrapper = new QueryWrapper<>();
        wrapper.eq("id", id).eq("deleted", 0);
        return this.getOne(wrapper);
    }

    @Override
    public boolean updateFaultStatus(Long id, Integer status, Long handlerId, String handlerName, String handleDescription) {
        FaultReport faultReport = this.getFaultReportById(id);
        if (faultReport == null) {
            return false;
        }

        faultReport.setStatus(status);
        
        // 只有当handlerId不为null时才设置处理人信息
        if (handlerId != null) {
            faultReport.setHandlerId(handlerId);
        }
        if (handlerName != null && !handlerName.trim().isEmpty()) {
            faultReport.setHandlerName(handlerName);
        }
        if (handleDescription != null && !handleDescription.trim().isEmpty()) {
            faultReport.setHandleDescription(handleDescription);
        }
        
        faultReport.setHandleTime(LocalDateTime.now());
        faultReport.setUpdateTime(LocalDateTime.now());

        // 如果状态为已解决，设置实际修复时间
        if (status.equals(FaultReport.FaultStatus.RESOLVED.getCode())) {
            faultReport.setActualFixTime(LocalDateTime.now());
        }

        return this.updateById(faultReport);
    }

    @Override
    public boolean assignFaultHandler(Long id, Long handlerId, String handlerName) {
        FaultReport faultReport = this.getFaultReportById(id);
        if (faultReport == null) {
            return false;
        }

        faultReport.setHandlerId(handlerId);
        faultReport.setHandlerName(handlerName);
        faultReport.setStatus(FaultReport.FaultStatus.PROCESSING.getCode());
        faultReport.setUpdateTime(LocalDateTime.now());

        return this.updateById(faultReport);
    }

    @Override
    public Map<String, Object> getFaultStatistics(Long roomId) {
        List<Map<String, Object>> statistics = baseMapper.getFaultStatistics(roomId);
        
        Map<String, Object> result = new HashMap<>();
        
        // 按状态统计
        Map<Integer, Integer> statusCount = new HashMap<>();
        Map<Integer, String> statusNames = new HashMap<>();
        statusNames.put(FaultReport.FaultStatus.PENDING.getCode(), "待处理");
        statusNames.put(FaultReport.FaultStatus.PROCESSING.getCode(), "处理中");
        statusNames.put(FaultReport.FaultStatus.RESOLVED.getCode(), "已解决");
        statusNames.put(FaultReport.FaultStatus.CLOSED.getCode(), "已关闭");

        for (Map<String, Object> stat : statistics) {
            Integer statusValue = (Integer) stat.get("status");
            Integer count = ((Number) stat.get("count")).intValue();
            statusCount.put(statusValue, count);
        }

        result.put("statusStatistics", statusCount);
        result.put("statusNames", statusNames);
        result.put("totalCount", statistics.stream().mapToInt(s -> ((Number) s.get("count")).intValue()).sum());

        // 按故障类型统计
        Map<Integer, Integer> typeCount = new HashMap<>();
        Map<Integer, String> typeNames = new HashMap<>();
        typeNames.put(FaultReport.FaultType.DEVICE_FAULT.getCode(), "设备故障");
        typeNames.put(FaultReport.FaultType.NETWORK_ISSUE.getCode(), "网络问题");
        typeNames.put(FaultReport.FaultType.POWER_ISSUE.getCode(), "电源问题");
        typeNames.put(FaultReport.FaultType.OTHER.getCode(), "其他");

        QueryWrapper<FaultReport> typeWrapper = new QueryWrapper<>();
        if (roomId != null) {
            typeWrapper.eq("room_id", roomId);
        }
        typeWrapper.eq("deleted", 0);
        List<FaultReport> allFaults = this.list(typeWrapper);
        
        for (FaultReport fault : allFaults) {
            typeCount.merge(fault.getFaultType(), 1, Integer::sum);
        }

        result.put("typeStatistics", typeCount);
        result.put("typeNames", typeNames);

        return result;
    }

    @Override
    public List<FaultReport> getRecentFaultReports(int limit) {
        return baseMapper.getRecentFaultReports(limit);
    }

    @Override
    public List<FaultReport> getFaultReportsByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return baseMapper.getFaultReportsByTimeRange(startTime, endTime);
    }

    @Override
    public List<FaultReport> getProcessingFaultReports() {
        return baseMapper.getProcessingFaultReports();
    }

    @Override
    public List<FaultReport> getOverdueFaultReports(int hours) {
        return baseMapper.getOverdueFaultReports(hours);
    }

    @Override
    public boolean deleteFaultReport(Long id) {
        FaultReport faultReport = this.getFaultReportById(id);
        if (faultReport == null) {
            return false;
        }

        faultReport.setDeleted(1);
        faultReport.setUpdateTime(LocalDateTime.now());
        return this.updateById(faultReport);
    }

    @Override
    public boolean batchUpdateFaultStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }

        boolean allSuccess = true;
        for (Long id : ids) {
            boolean success = updateFaultStatus(id, status, null, null, "批量处理");
            if (!success) {
                allSuccess = false;
            }
        }

        return allSuccess;
    }

    @Override
    public Map<String, Object> getFaultProgress() {
        Map<String, Object> progress = new HashMap<>();
        
        QueryWrapper<FaultReport> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        
        List<FaultReport> allFaults = this.list(wrapper);
        
        int total = allFaults.size();
        int pending = 0, processing = 0, resolved = 0, closed = 0;
        
        for (FaultReport fault : allFaults) {
            switch (fault.getStatus()) {
                case 1:
                    pending++;
                    break;
                case 2:
                    processing++;
                    break;
                case 3:
                    resolved++;
                    break;
                case 4:
                    closed++;
                    break;
            }
        }
        
        progress.put("total", total);
        progress.put("pending", pending);
        progress.put("processing", processing);
        progress.put("resolved", resolved);
        progress.put("closed", closed);
        
        if (total > 0) {
            progress.put("pendingRate", Math.round((double) pending / total * 100));
            progress.put("processingRate", Math.round((double) processing / total * 100));
            progress.put("resolvedRate", Math.round((double) resolved / total * 100));
            progress.put("closedRate", Math.round((double) closed / total * 100));
        }
        
        return progress;
    }
}
