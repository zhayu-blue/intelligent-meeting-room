package com.meeting.service;

import com.meeting.entity.Permission;
import com.meeting.entity.Role;
import com.meeting.entity.RolePermission;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 权限管理服务接口
 */
public interface IPermissionService {
    
    /**
     * 获取所有权限
     */
    List<Permission> getAllPermissions();
    
    /**
     * 获取权限树
     */
    List<Map<String, Object>> getPermissionTree();
    
    /**
     * 获取用户权限
     */
    Set<String> getUserPermissions(Long userId);
    
    /**
     * 获取用户角色
     */
    List<Role> getUserRoles(Long userId);
    
    /**
     * 检查用户是否有权限
     */
    boolean hasPermission(Long userId, String permissionCode);
    
    /**
     * 检查用户是否有角色
     */
    boolean hasRole(Long userId, String roleCode);
    
    /**
     * 创建权限
     */
    boolean createPermission(Permission permission);
    
    /**
     * 更新权限
     */
    boolean updatePermission(Permission permission);
    
    /**
     * 删除权限
     */
    boolean deletePermission(Long id);
    
    /**
     * 创建角色
     */
    boolean createRole(Role role);
    
    /**
     * 更新角色
     */
    boolean updateRole(Role role);
    
    /**
     * 删除角色
     */
    boolean deleteRole(Long id);
    
    /**
     * 分配角色权限
     */
    boolean assignRolePermissions(Long roleId, List<Long> permissionIds);
    
    /**
     * 分配用户角色
     */
    boolean assignUserRoles(Long userId, List<Long> roleIds);
    
    /**
     * 获取角色权限
     */
    List<Permission> getRolePermissions(Long roleId);
    
    /**
     * 获取所有角色
     */
    List<Role> getAllRoles();
    
    /**
     * 获取启用的角色
     */
    List<Role> getEnabledRoles();
}
