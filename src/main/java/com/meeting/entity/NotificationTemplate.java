package com.meeting.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通知模板实体类
 */
@Data
@TableName("notification_template")
public class NotificationTemplate {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 模板类型
     */
    @TableField("template_type")
    private String templateType;
    
    /**
     * 模板名称
     */
    @TableField("template_name")
    private String templateName;
    
    /**
     * 模板标题
     */
    @TableField("title_template")
    private String titleTemplate;
    
    /**
     * 模板内容
     */
    @TableField("content_template")
    private String contentTemplate;
    
    /**
     * 是否启用
     */
    @TableField("enabled")
    private Boolean enabled;
    
    /**
     * 描述
     */
    @TableField("description")
    private String description;
    
    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;
    
    /**
     * 创建人
     */
    @TableField("created_by")
    private Long createdBy;
    
    /**
     * 更新人
     */
    @TableField("updated_by")
    private Long updatedBy;
}
