package com.meeting.util;

import com.meeting.enums.RoleEnum;

/**
 * 权限工具类
 */
public class PermissionUtil {

    /**
     * 检查是否有管理员权限
     */
    public static boolean hasAdminPermission(Integer userType) {
        RoleEnum role = RoleEnum.fromCode(userType);
        return role == RoleEnum.ADMIN || role == RoleEnum.SUPER_ADMIN;
    }

    /**
     * 检查是否有超级管理员权限
     */
    public static boolean hasSuperAdminPermission(Integer userType) {
        RoleEnum role = RoleEnum.fromCode(userType);
        return role == RoleEnum.SUPER_ADMIN;
    }

    /**
     * 检查是否可以管理指定用户
     */
    public static boolean canManageUser(Integer currentUserType, Integer targetUserType) {
        RoleEnum currentRole = RoleEnum.fromCode(currentUserType);
        RoleEnum targetRole = RoleEnum.fromCode(targetUserType);
        
        // 超级管理员可以管理所有用户
        if (currentRole == RoleEnum.SUPER_ADMIN) {
            return true;
        }
        
        // 普通管理员不能管理超级管理员和其他管理员
        if (currentRole == RoleEnum.ADMIN) {
            return targetRole == RoleEnum.USER;
        }
        
        // 普通用户不能管理其他用户
        return false;
    }

    /**
     * 获取角色描述
     */
    public static String getRoleDescription(Integer userType) {
        return RoleEnum.fromCode(userType).getDescription();
    }
}
