// 安全的localStorage操作工具
export const safeLocalStorage = {
  getItem(key) {
    try {
      const value = localStorage.getItem(key)
      if (value === 'undefined' || value === 'null' || value === null) {
        return null
      }
      return value
    } catch (e) {
      console.warn('Failed to get item from localStorage:', e)
      return null
    }
  },

  setItem(key, value) {
    try {
      if (value === undefined || value === null) {
        localStorage.removeItem(key)
      } else {
        localStorage.setItem(key, String(value))
      }
    } catch (e) {
      console.warn('Failed to set item in localStorage:', e)
    }
  },

  removeItem(key) {
    try {
      localStorage.removeItem(key)
    } catch (e) {
      console.warn('Failed to remove item from localStorage:', e)
    }
  },

  getJSON(key) {
    try {
      const value = this.getItem(key)
      if (value) {
        return JSON.parse(value)
      }
      return null
    } catch (e) {
      console.warn('Failed to parse JSON from localStorage:', e)
      this.removeItem(key)
      return null
    }
  },

  setJSON(key, value) {
    try {
      this.setItem(key, JSON.stringify(value))
    } catch (e) {
      console.warn('Failed to set JSON in localStorage:', e)
    }
  }
}
