package com.meeting.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.meeting.common.Result;
import com.meeting.entity.FaultReport;
import com.meeting.service.IFaultReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 故障上报控制器
 */
@RestController
@RequestMapping("/api/fault-report")
@CrossOrigin(origins = "*")
public class FaultReportController {

    @Autowired
    private IFaultReportService faultReportService;

    /**
     * 创建故障上报
     */
    @PostMapping("/create")
    public Result<String> createFaultReport(@RequestBody FaultReport faultReport) {
        try {
            boolean success = faultReportService.createFaultReport(faultReport);
            if (success) {
                return Result.success("故障上报成功");
            } else {
                return Result.error("故障上报失败");
            }
        } catch (Exception e) {
            return Result.error("故障上报失败: " + e.getMessage());
        }
    }

    /**
     * 分页查询故障上报列表
     */
    @GetMapping("/list")
    public Result<IPage<FaultReport>> getFaultReportList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer faultType) {
        try {
            IPage<FaultReport> result = faultReportService.getFaultReportPage(page, size, roomId, status, faultType);
            return Result.success("查询成功", result);
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取故障上报详情
     */
    @GetMapping("/detail/{id}")
    public Result<FaultReport> getFaultReportDetail(@PathVariable Long id) {
        try {
            FaultReport faultReport = faultReportService.getFaultReportById(id);
            if (faultReport != null) {
                return Result.success("查询成功", faultReport);
            } else {
                return Result.error("故障记录不存在");
            }
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 更新故障状态
     */
    @PutMapping("/update-status")
    public Result<String> updateFaultStatus(@RequestBody Map<String, Object> updateData) {
        try {
            // 安全获取参数，防止null值
            Object idObj = updateData.get("id");
            Object statusObj = updateData.get("status");
            Object handlerIdObj = updateData.get("handlerId");
            Object handlerNameObj = updateData.get("handlerName");
            Object handleDescriptionObj = updateData.get("handleDescription");
            
            if (idObj == null) {
                return Result.error("故障ID不能为空");
            }
            if (statusObj == null) {
                return Result.error("故障状态不能为空");
            }
            
            Long id = Long.valueOf(idObj.toString());
            Integer status = Integer.valueOf(statusObj.toString());
            Long handlerId = handlerIdObj != null ? Long.valueOf(handlerIdObj.toString()) : null;
            String handlerName = handlerNameObj != null ? handlerNameObj.toString() : null;
            String handleDescription = handleDescriptionObj != null ? handleDescriptionObj.toString() : null;

            boolean success = faultReportService.updateFaultStatus(id, status, handlerId, handlerName, handleDescription);
            if (success) {
                return Result.success("状态更新成功");
            } else {
                return Result.error("状态更新失败");
            }
        } catch (Exception e) {
            return Result.error("状态更新失败: " + e.getMessage());
        }
    }

    /**
     * 分配故障处理人
     */
    @PutMapping("/assign-handler")
    public Result<String> assignFaultHandler(@RequestBody Map<String, Object> assignData) {
        try {
            // 安全获取参数，防止null值
            Object idObj = assignData.get("id");
            Object handlerIdObj = assignData.get("handlerId");
            Object handlerNameObj = assignData.get("handlerName");
            
            if (idObj == null) {
                return Result.error("故障ID不能为空");
            }
            if (handlerIdObj == null) {
                return Result.error("处理人ID不能为空");
            }
            if (handlerNameObj == null) {
                return Result.error("处理人姓名不能为空");
            }
            
            Long id = Long.valueOf(idObj.toString());
            Long handlerId = Long.valueOf(handlerIdObj.toString());
            String handlerName = handlerNameObj.toString();

            boolean success = faultReportService.assignFaultHandler(id, handlerId, handlerName);
            if (success) {
                return Result.success("分配成功");
            } else {
                return Result.error("分配失败");
            }
        } catch (Exception e) {
            return Result.error("分配失败: " + e.getMessage());
        }
    }

    /**
     * 获取故障统计信息
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getFaultStatistics(@RequestParam(required = false) Long roomId) {
        try {
            Map<String, Object> statistics = faultReportService.getFaultStatistics(roomId);
            return Result.success("查询成功", statistics);
        } catch (Exception e) {
            return Result.error("统计查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取最近的故障上报
     */
    @GetMapping("/recent")
    public Result<List<FaultReport>> getRecentFaultReports(
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<FaultReport> reports = faultReportService.getRecentFaultReports(limit);
            return Result.success("查询成功", reports);
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取处理中的故障
     */
    @GetMapping("/processing")
    public Result<List<FaultReport>> getProcessingFaultReports() {
        try {
            List<FaultReport> reports = faultReportService.getProcessingFaultReports();
            return Result.success("查询成功", reports);
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取超时未处理的故障
     */
    @GetMapping("/overdue")
    public Result<List<FaultReport>> getOverdueFaultReports(
            @RequestParam(defaultValue = "24") int hours) {
        try {
            List<FaultReport> reports = faultReportService.getOverdueFaultReports(hours);
            return Result.success("查询成功", reports);
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 批量更新故障状态
     */
    @PutMapping("/batch-update-status")
    public Result<String> batchUpdateFaultStatus(@RequestBody Map<String, Object> batchData) {
        try {
            // 安全获取参数，防止null值
            Object idsObj = batchData.get("ids");
            Object statusObj = batchData.get("status");
            
            if (idsObj == null) {
                return Result.error("故障ID列表不能为空");
            }
            if (statusObj == null) {
                return Result.error("故障状态不能为空");
            }
            
            @SuppressWarnings("unchecked")
            List<Long> ids = (List<Long>) idsObj;
            Integer status = Integer.valueOf(statusObj.toString());

            boolean success = faultReportService.batchUpdateFaultStatus(ids, status);
            if (success) {
                return Result.success("批量更新成功");
            } else {
                return Result.error("批量更新失败");
            }
        } catch (Exception e) {
            return Result.error("批量更新失败: " + e.getMessage());
        }
    }

    /**
     * 删除故障上报
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> deleteFaultReport(@PathVariable Long id) {
        try {
            boolean success = faultReportService.deleteFaultReport(id);
            if (success) {
                return Result.success("删除成功");
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            return Result.error("删除失败: " + e.getMessage());
        }
    }

    /**
     * 获取故障处理进度
     */
    @GetMapping("/progress")
    public Result<Map<String, Object>> getFaultProgress() {
        try {
            Map<String, Object> progress = faultReportService.getFaultProgress();
            return Result.success("查询成功", progress);
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据时间范围查询故障
     */
    @GetMapping("/by-time-range")
    public Result<List<FaultReport>> getFaultReportsByTimeRange(
            @RequestParam String startTime,
            @RequestParam String endTime) {
        try {
            LocalDateTime start = LocalDateTime.parse(startTime);
            LocalDateTime end = LocalDateTime.parse(endTime);
            
            List<FaultReport> reports = faultReportService.getFaultReportsByTimeRange(start, end);
            return Result.success("查询成功", reports);
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取故障类型枚举
     */
    @GetMapping("/fault-types")
    public Result<List<Map<String, Object>>> getFaultTypes() {
        try {
            List<Map<String, Object>> types = List.of(
                Map.of("code", FaultReport.FaultType.DEVICE_FAULT.getCode(), 
                       "description", FaultReport.FaultType.DEVICE_FAULT.getDescription()),
                Map.of("code", FaultReport.FaultType.NETWORK_ISSUE.getCode(), 
                       "description", FaultReport.FaultType.NETWORK_ISSUE.getDescription()),
                Map.of("code", FaultReport.FaultType.POWER_ISSUE.getCode(), 
                       "description", FaultReport.FaultType.POWER_ISSUE.getDescription()),
                Map.of("code", FaultReport.FaultType.OTHER.getCode(), 
                       "description", FaultReport.FaultType.OTHER.getDescription())
            );
            return Result.success("查询成功", types);
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取故障状态枚举
     */
    @GetMapping("/fault-status")
    public Result<List<Map<String, Object>>> getFaultStatus() {
        try {
            List<Map<String, Object>> statusList = List.of(
                Map.of("code", FaultReport.FaultStatus.PENDING.getCode(), 
                       "description", FaultReport.FaultStatus.PENDING.getDescription()),
                Map.of("code", FaultReport.FaultStatus.PROCESSING.getCode(), 
                       "description", FaultReport.FaultStatus.PROCESSING.getDescription()),
                Map.of("code", FaultReport.FaultStatus.RESOLVED.getCode(), 
                       "description", FaultReport.FaultStatus.RESOLVED.getDescription()),
                Map.of("code", FaultReport.FaultStatus.CLOSED.getCode(), 
                       "description", FaultReport.FaultStatus.CLOSED.getDescription())
            );
            return Result.success("查询成功", statusList);
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }
}
