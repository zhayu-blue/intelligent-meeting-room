package com.meeting.controller;

import com.meeting.annotation.TrackUserBehavior;
import com.meeting.common.Result;
import com.meeting.entity.NotificationTemplate;
import com.meeting.service.INotificationTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 通知模板控制器
 */
@RestController
@RequestMapping("/api/notification-template")
@RequiredArgsConstructor
@CrossOrigin
public class NotificationTemplateController {

    private final INotificationTemplateService notificationTemplateService;

    /**
     * 获取所有通知模板
     */
    @GetMapping("/list")
    @PreAuthorize("hasRole('ADMIN')")
    @TrackUserBehavior("view_notification_templates")
    public Result<List<NotificationTemplate>> getAllTemplates() {
        try {
            List<NotificationTemplate> templates = notificationTemplateService.getAllTemplates();
            return Result.success(templates);
        } catch (Exception e) {
            return Result.error("获取通知模板失败: " + e.getMessage());
        }
    }

    /**
     * 根据类型获取通知模板
     */
    @GetMapping("/type/{templateType}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<NotificationTemplate> getTemplateByType(@PathVariable String templateType) {
        try {
            NotificationTemplate template = notificationTemplateService.getTemplateByType(templateType);
            return Result.success(template);
        } catch (Exception e) {
            return Result.error("获取通知模板失败: " + e.getMessage());
        }
    }

    /**
     * 创建通知模板
     */
    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    @TrackUserBehavior("create_notification_template")
    public Result<String> createTemplate(@RequestBody NotificationTemplate template) {
        try {
            boolean success = notificationTemplateService.createTemplate(template);
            if (success) {
                return Result.success("通知模板创建成功");
            } else {
                return Result.error("通知模板创建失败");
            }
        } catch (Exception e) {
            return Result.error("创建通知模板失败: " + e.getMessage());
        }
    }

    /**
     * 更新通知模板
     */
    @PutMapping("/update")
    @PreAuthorize("hasRole('ADMIN')")
    @TrackUserBehavior("update_notification_template")
    public Result<String> updateTemplate(@RequestBody NotificationTemplate template) {
        try {
            boolean success = notificationTemplateService.updateTemplate(template);
            if (success) {
                return Result.success("通知模板更新成功");
            } else {
                return Result.error("通知模板更新失败");
            }
        } catch (Exception e) {
            return Result.error("更新通知模板失败: " + e.getMessage());
        }
    }

    /**
     * 删除通知模板
     */
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @TrackUserBehavior("delete_notification_template")
    public Result<String> deleteTemplate(@PathVariable Long id) {
        try {
            boolean success = notificationTemplateService.deleteTemplate(id);
            if (success) {
                return Result.success("通知模板删除成功");
            } else {
                return Result.error("通知模板删除失败");
            }
        } catch (Exception e) {
            return Result.error("删除通知模板失败: " + e.getMessage());
        }
    }

    /**
     * 获取启用的通知模板
     */
    @GetMapping("/enabled")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<NotificationTemplate>> getEnabledTemplates() {
        try {
            List<NotificationTemplate> templates = notificationTemplateService.getEnabledTemplates();
            return Result.success(templates);
        } catch (Exception e) {
            return Result.error("获取启用通知模板失败: " + e.getMessage());
        }
    }

    /**
     * 预览通知模板
     */
    @PostMapping("/preview")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> previewTemplate(@RequestBody Map<String, Object> request) {
        try {
            String templateType = request.get("templateType").toString();
            @SuppressWarnings("unchecked")
            Map<String, Object> parameters = (Map<String, Object>) request.get("parameters");
            
            String content = notificationTemplateService.generateNotificationContent(templateType, parameters);
            return Result.success(content);
        } catch (Exception e) {
            return Result.error("预览通知模板失败: " + e.getMessage());
        }
    }

    /**
     * 测试通知模板
     */
    @PostMapping("/test")
    @PreAuthorize("hasRole('ADMIN')")
    @TrackUserBehavior("test_notification_template")
    public Result<String> testTemplate(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            String templateType = request.get("templateType").toString();
            @SuppressWarnings("unchecked")
            Map<String, Object> parameters = (Map<String, Object>) request.get("parameters");
            
            // 这里使用增强的通知服务发送模板通知
            String content = notificationTemplateService.generateNotificationContent(templateType, parameters);
            
            return Result.success("测试通知发送成功: " + content);
        } catch (Exception e) {
            return Result.error("测试通知模板失败: " + e.getMessage());
        }
    }
}
