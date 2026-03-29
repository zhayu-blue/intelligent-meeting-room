package com.meeting.service;

import com.meeting.entity.NotificationTemplate;
import java.util.List;
import java.util.Map;

/**
 * 通知模板服务接口
 */
public interface INotificationTemplateService {
    
    /**
     * 获取所有通知模板
     */
    List<NotificationTemplate> getAllTemplates();
    
    /**
     * 根据类型获取通知模板
     */
    NotificationTemplate getTemplateByType(String type);
    
    /**
     * 创建通知模板
     */
    boolean createTemplate(NotificationTemplate template);
    
    /**
     * 更新通知模板
     */
    boolean updateTemplate(NotificationTemplate template);
    
    /**
     * 删除通知模板
     */
    boolean deleteTemplate(Long id);
    
    /**
     * 根据模板生成通知内容
     */
    String generateNotificationContent(String templateType, Map<String, Object> parameters);
    
    /**
     * 获取启用的通知模板
     */
    List<NotificationTemplate> getEnabledTemplates();
}
