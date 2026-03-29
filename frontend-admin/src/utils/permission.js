/**
 * 权限工具函数
 */

/**
 * 检查用户是否有指定权限
 * @param {Object} user - 用户对象
 * @param {Number|Array|String} requiredPermission - 所需权限
 * @returns {Boolean}
 */
export function hasPermission(user, requiredPermission) {
  if (!user) return false
  
  const userType = user.userType
  
  // 如果是数组，检查是否包含用户角色
  if (Array.isArray(requiredPermission)) {
    return requiredPermission.includes(userType)
  }
  
  // 如果是数字，检查用户角色是否大于等于所需角色
  if (typeof requiredPermission === 'number') {
    return userType >= requiredPermission
  }
  
  // 如果是字符串，检查特定角色
  if (typeof requiredPermission === 'string') {
    switch (requiredPermission) {
      case 'admin':
        return userType >= 1
      case 'super':
        return userType === 2
      case 'user':
        return userType >= 0
      default:
        return false
    }
  }
  
  return false
}

/**
 * 检查用户是否为指定角色
 * @param {Object} user - 用户对象
 * @param {String} role - 角色 ('user', 'admin', 'super')
 * @returns {Boolean}
 */
export function hasRole(user, role) {
  if (!user) return false
  
  const roleMap = {
    'user': 0,
    'admin': 1,
    'super': 2
  }
  
  const requiredRoleType = roleMap[role]
  if (requiredRoleType === undefined) return false
  
  return user.userType === requiredRoleType
}

/**
 * 检查用户是否可以管理指定用户
 * @param {Object} currentUser - 当前用户
 * @param {Object} targetUser - 目标用户
 * @returns {Boolean}
 */
export function canManageUser(currentUser, targetUser) {
  if (!currentUser || !targetUser) return false
  
  const currentUserType = currentUser.userType
  const targetUserType = targetUser.userType
  
  // 超级管理员可以管理所有用户
  if (currentUserType === 2) return true
  
  // 普通管理员不能管理超级管理员和其他管理员
  if (currentUserType === 1) {
    return targetUserType === 0
  }
  
  // 普通用户不能管理其他用户
  return false
}

/**
 * 获取角色文本
 * @param {Number} userType - 用户类型
 * @returns {String}
 */
export function getRoleText(userType) {
  const roleMap = {
    0: '普通用户',
    1: '管理员',
    2: '超级管理员'
  }
  return roleMap[userType] || '未知'
}

/**
 * 获取角色标签类型
 * @param {Number} userType - 用户类型
 * @returns {String}
 */
export function getRoleTagType(userType) {
  const typeMap = {
    0: 'primary',
    1: 'warning',
    2: 'danger'
  }
  return typeMap[userType] || 'info'
}

/**
 * 权限常量
 */
export const PERMISSIONS = {
  USER: 0,        // 普通用户
  ADMIN: 1,       // 管理员
  SUPER_ADMIN: 2   // 超级管理员
}

/**
 * 角色常量
 */
export const ROLES = {
  USER: 'user',
  ADMIN: 'admin',
  SUPER_ADMIN: 'super'
}
