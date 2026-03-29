import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('admin_token') || '',
    user: JSON.parse(localStorage.getItem('admin_user') || 'null')
  }),
  
  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => state.user?.userType === 1,
    isSuperAdmin: (state) => state.user?.userType === 2,
    hasAdminPermission: (state) => state.user?.userType >= 1,
    canManageUsers: (state) => state.user?.userType >= 1,
    canManageRoles: (state) => state.user?.userType === 2,
    userRole: (state) => {
      const roleMap = {
        0: '普通用户',
        1: '管理员',
        2: '超级管理员'
      }
      return roleMap[state.user?.userType] || '未知'
    }
  },
  
  actions: {
    setToken(token) {
      this.token = token
      localStorage.setItem('admin_token', token)
    },
    
    setUser(user) {
      this.user = user
      localStorage.setItem('admin_user', JSON.stringify(user))
    },
    
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('admin_token')
      localStorage.removeItem('admin_user')
    },
    
    // 检查权限
    hasPermission(requiredRole) {
      if (!this.user) return false
      
      const userRole = this.user.userType
      return userRole >= requiredRole
    },
    
    // 检查是否可以管理指定用户
    canManageUser(targetUserType) {
      if (!this.user) return false
      
      const currentUserType = this.user.userType
      
      // 超级管理员可以管理所有用户
      if (currentUserType === 2) return true
      
      // 普通管理员不能管理超级管理员和其他管理员
      if (currentUserType === 1) {
        return targetUserType === 0
      }
      
      // 普通用户不能管理其他用户
      return false
    }
  }
})
