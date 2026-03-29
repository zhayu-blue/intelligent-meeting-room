import { useUserStore } from '../stores/user'

/**
 * 权限指令
 * 使用方法：
 * v-permission="1" - 需要管理员权限
 * v-permission="[1, 2]" - 需要管理员或超级管理员权限
 * v-permission.super - 需要超级管理员权限
 */
export const permission = {
  mounted(el, binding) {
    const userStore = useUserStore()
    const { value } = binding
    
    // 检查权限
    const hasPermission = checkPermission(userStore.user?.userType, value)
    
    if (!hasPermission) {
      // 如果没有权限，隐藏元素
      el.style.display = 'none'
      // 或者移除元素
      // el.parentNode && el.parentNode.removeChild(el)
    }
  },
  
  updated(el, binding) {
    const userStore = useUserStore()
    const { value } = binding
    
    const hasPermission = checkPermission(userStore.user?.userType, value)
    
    if (!hasPermission) {
      el.style.display = 'none'
    } else {
      el.style.display = ''
    }
  }
}

/**
 * 检查权限
 */
function checkPermission(userType, requiredPermission) {
  if (!userType) return false
  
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
 * 角色指令
 * 使用方法：
 * v-role="admin" - 只有管理员可见
 * v-role="super" - 只有超级管理员可见
 */
export const role = {
  mounted(el, binding) {
    const userStore = useUserStore()
    const { value } = binding
    
    const hasRole = checkRole(userStore.user?.userType, value)
    
    if (!hasRole) {
      el.style.display = 'none'
    }
  },
  
  updated(el, binding) {
    const userStore = useUserStore()
    const { value } = binding
    
    const hasRole = checkRole(userStore.user?.userType, value)
    
    if (!hasRole) {
      el.style.display = 'none'
    } else {
      el.style.display = ''
    }
  }
}

/**
 * 检查角色
 */
function checkRole(userType, requiredRole) {
  if (!userType) return false
  
  const roleMap = {
    'user': 0,
    'admin': 1,
    'super': 2
  }
  
  const requiredRoleType = roleMap[requiredRole]
  if (requiredRoleType === undefined) return false
  
  return userType === requiredRoleType
}
