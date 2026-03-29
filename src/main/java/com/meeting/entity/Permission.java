package com.meeting.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 权限实体类
 */
@Data
@TableName("permission")
public class Permission {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 权限编码
     */
    @TableField("permission_code")
    private String permissionCode;
    
    /**
     * 权限名称
     */
    @TableField("permission_name")
    private String permissionName;
    
    /**
     * 权限描述
     */
    @TableField("description")
    private String description;
    
    /**
     * 权限类型：MENU-菜单，BUTTON-按钮，API-接口
     */
    @TableField("permission_type")
    private String permissionType;
    
    /**
     * 父权限ID
     */
    @TableField("parent_id")
    private Long parentId;
    
    /**
     * 权限路径
     */
    @TableField("path")
    private String path;
    
    /**
     * 排序
     */
    @TableField("sort_order")
    private Integer sortOrder;
    
    /**
     * 是否启用
     */
    @TableField("enabled")
    private Boolean enabled;
    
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
}
