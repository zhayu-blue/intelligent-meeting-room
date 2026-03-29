package com.meeting.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.meeting.entity.NotificationTemplate;
import com.meeting.mapper.NotificationTemplateMapper;
import com.meeting.service.INotificationTemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 通知模板服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationTemplateServiceImpl implements INotificationTemplateService {

    private final NotificationTemplateMapper notificationTemplateMapper;

    @Override
    public List<NotificationTemplate> getAllTemplates() {
        return notificationTemplateMapper.selectList(new QueryWrapper<NotificationTemplate>().orderByDesc("create_time"));
    }

    @Override
    public NotificationTemplate getTemplateByType(String type) {
        QueryWrapper<NotificationTemplate> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("template_type", type)
                   .eq("enabled", true);
        return notificationTemplateMapper.selectOne(queryWrapper);
    }

    @Override
    public boolean createTemplate(NotificationTemplate template) {
        try {
            template.setCreateTime(LocalDateTime.now());
            template.setUpdateTime(LocalDateTime.now());
            template.setEnabled(true);
            return notificationTemplateMapper.insert(template) > 0;
        } catch (Exception e) {
            log.error("创建通知模板失败", e);
            return false;
        }
    }

    @Override
    public boolean updateTemplate(NotificationTemplate template) {
        try {
            template.setUpdateTime(LocalDateTime.now());
            return notificationTemplateMapper.updateById(template) > 0;
        } catch (Exception e) {
            log.error("更新通知模板失败", e);
            return false;
        }
    }

    @Override
    public boolean deleteTemplate(Long id) {
        try {
            return notificationTemplateMapper.deleteById(id) > 0;
        } catch (Exception e) {
            log.error("删除通知模板失败", e);
            return false;
        }
    }

    @Override
    public String generateNotificationContent(String templateType, Map<String, Object> parameters) {
        try {
            NotificationTemplate template = getTemplateByType(templateType);
            if (template == null) {
                log.warn("未找到类型为 {} 的通知模板", templateType);
                return generateDefaultContent(templateType, parameters);
            }
            
            String title = replacePlaceholders(template.getTitleTemplate(), parameters);
            String content = replacePlaceholders(template.getContentTemplate(), parameters);
            
            return "标题：" + title + "\n内容：" + content;
        } catch (Exception e) {
            log.error("生成通知内容失败", e);
            return generateDefaultContent(templateType, parameters);
        }
    }

    @Override
    public List<NotificationTemplate> getEnabledTemplates() {
        QueryWrapper<NotificationTemplate> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("enabled", true).orderByDesc("create_time");
        return notificationTemplateMapper.selectList(queryWrapper);
    }
    
    /**
     * 替换模板中的占位符
     */
    private String replacePlaceholders(String template, Map<String, Object> parameters) {
        if (template == null || parameters == null) {
            return template;
        }
        
        Pattern pattern = Pattern.compile("\\{(\\w+)\\}");
        Matcher matcher = pattern.matcher(template);
        StringBuffer result = new StringBuffer();
        
        while (matcher.find()) {
            String key = matcher.group(1);
            Object value = parameters.get(key);
            matcher.appendReplacement(result, value != null ? value.toString() : "");
        }
        
        return result.toString();
    }
    
    /**
     * 生成默认通知内容
     */
    private String generateDefaultContent(String templateType, Map<String, Object> parameters) {
        switch (templateType) {
            case "reservation_approved":
                return "您的预约申请已通过";
            case "reservation_rejected":
                return "您的预约申请被拒绝";
            case "reservation_reminder":
                return "您的会议即将开始";
            case "reservation_cancelled":
                return "您的预约已取消";
            case "device_fault":
                return "设备出现故障，请及时处理";
            case "system_notification":
                return "系统通知";
            default:
                return "您有一条新的通知";
        }
    }
}
