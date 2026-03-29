import { defineStore } from 'pinia'
import { safeLocalStorage } from '../utils/localStorage'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: safeLocalStorage.getItem('token') || '',
    user: safeLocalStorage.getJSON('user')
  }),
  
  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => state.user?.userType === 1
  },
  
  actions: {
    setToken(token) {
      this.token = token
      safeLocalStorage.setItem('token', token)
    },
    
    setUser(user) {
      this.user = user
      safeLocalStorage.setJSON('user', user)
    },
    
    logout() {
      this.token = ''
      this.user = null
      safeLocalStorage.removeItem('token')
      safeLocalStorage.removeItem('user')
    }
  }
})
