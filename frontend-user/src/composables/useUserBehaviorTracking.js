import { ref, onMounted, onUnmounted } from 'vue'
import { useUserStore } from '../stores/user'
import api from '../utils/api'

/**
 * 用户行为追踪和智能推荐系统
 */
export function useUserBehaviorTracking() {
  const userStore = useUserStore()
  const userProfile = ref({
    preferredCapacity: null,
    preferredLocations: [],
    preferredRooms: [],
    meetingPatterns: {},
    behaviorData: {
      viewHistory: [],
      clickHistory: [],
      bookingHistory: [],
      timePatterns: []
    }
  })

  // 行为追踪配置
  const trackingConfig = {
    enableTracking: true,
    maxHistorySize: 100,
    trackingEndpoints: {
      view: '/api/user-behavior/track/view',
      click: '/api/user-behavior/track/click',
      booking: '/api/user-behavior/track/booking'
    }
  }

  /**
   * 追踪用户浏览行为
   */
  const trackView = (roomId, roomData) => {
    if (!trackingConfig.enableTracking) return

    const viewData = {
      userId: userStore.user?.id || 1,
      roomId,
      roomName: roomData.roomName,
      location: roomData.location,
      capacity: roomData.capacity,
      timestamp: new Date().toISOString(),
      sessionId: getSessionId(),
      userAgent: navigator.userAgent,
      page: 'room-list'
    }

    // 本地存储
    userProfile.value.behaviorData.viewHistory.push(viewData)
    if (userProfile.value.behaviorData.viewHistory.length > trackingConfig.maxHistorySize) {
      userProfile.value.behaviorData.viewHistory.shift()
    }

    // 发送到后端
    sendBehaviorData('view', viewData)
    
    // 更新用户画像
    updateUserProfile(viewData)
  }

  /**
   * 追踪用户点击行为
   */
  const trackClick = (roomId, action, roomData) => {
    if (!trackingConfig.enableTracking) return

    const clickData = {
      userId: userStore.user?.id || 1,
      roomId,
      action, // 'view-details', 'book', 'favorite', 'share'
      roomName: roomData.roomName,
      location: roomData.location,
      capacity: roomData.capacity,
      timestamp: new Date().toISOString(),
      sessionId: getSessionId()
    }

    userProfile.value.behaviorData.clickHistory.push(clickData)
    if (userProfile.value.behaviorData.clickHistory.length > trackingConfig.maxHistorySize) {
      userProfile.value.behaviorData.clickHistory.shift()
    }

    sendBehaviorData('click', clickData)
    updateUserProfile(clickData)
  }

  /**
   * 追踪预约行为
   */
  const trackBooking = (bookingData) => {
    if (!trackingConfig.enableTracking) return

    const bookingRecord = {
      userId: userStore.user?.id || 1,
      roomId: bookingData.roomId,
      roomName: bookingData.roomName,
      location: bookingData.location,
      capacity: bookingData.capacity,
      attendeeCount: bookingData.attendeeCount,
      meetingType: bookingData.meetingType || 'regular',
      duration: bookingData.duration,
      timestamp: new Date().toISOString(),
      sessionId: getSessionId()
    }

    userProfile.value.behaviorData.bookingHistory.push(bookingRecord)
    if (userProfile.value.behaviorData.bookingHistory.length > trackingConfig.maxHistorySize) {
      userProfile.value.behaviorData.bookingHistory.shift()
    }

    sendBehaviorData('booking', bookingRecord)
    updateUserProfile(bookingRecord)
    saveToLocalStorage()
  }

  /**
   * 更新用户画像
   */
  const updateUserProfile = (behaviorData) => {
    // 更新偏好容量
    if (behaviorData.attendeeCount || behaviorData.capacity) {
      const capacity = behaviorData.attendeeCount || behaviorData.capacity
      if (!userProfile.value.preferredCapacity) {
        userProfile.value.preferredCapacity = capacity
      } else {
        // 加权平均，新数据权重更高
        userProfile.value.preferredCapacity = Math.round(
          userProfile.value.preferredCapacity * 0.7 + capacity * 0.3
        )
      }
    }

    // 更新偏好位置
    if (behaviorData.location) {
      const locationIndex = userProfile.value.preferredLocations.findIndex(
        loc => loc.location === behaviorData.location
      )
      
      if (locationIndex >= 0) {
        userProfile.value.preferredLocations[locationIndex].count++
      } else {
        userProfile.value.preferredLocations.push({
          location: behaviorData.location,
          count: 1
        })
      }
      
      // 按使用频率排序
      userProfile.value.preferredLocations.sort((a, b) => b.count - a.count)
    }

    // 更新偏好会议室
    if (behaviorData.roomId) {
      const roomIndex = userProfile.value.preferredRooms.findIndex(
        room => room.roomId === behaviorData.roomId
      )
      
      if (roomIndex >= 0) {
        userProfile.value.preferredRooms[roomIndex].count++
      } else {
        userProfile.value.preferredRooms.push({
          roomId: behaviorData.roomId,
          roomName: behaviorData.roomName,
          count: 1
        })
      }
      
      userProfile.value.preferredRooms.sort((a, b) => b.count - a.count)
    }

    // 更新时间模式
    const hour = new Date(behaviorData.timestamp).getHours()
    if (!userProfile.value.meetingPatterns[hour]) {
      userProfile.value.meetingPatterns[hour] = 0
    }
    userProfile.value.meetingPatterns[hour]++
  }

  /**
   * 基于用户行为生成智能推荐
   */
  const generateSmartRecommendations = async (allRooms) => {
    if (!allRooms || allRooms.length === 0) return []

    // 如果用户历史数据不足，返回热门推荐
    if (userProfile.value.behaviorData.bookingHistory.length < 2) {
      return getPopularRecommendations(allRooms)
    }

    const recommendations = []
    const preferredCapacity = userProfile.value.preferredCapacity || 5
    const preferredLocations = userProfile.value.preferredLocations.slice(0, 2).map(loc => loc.location)
    const preferredRooms = userProfile.value.preferredRooms.slice(0, 3).map(room => room.roomId)

    // 算法1: 基于历史偏好的推荐
    allRooms.forEach(room => {
      let score = 0
      let reasons = []

      // 容量匹配评分 (40%权重)
      const capacityDiff = Math.abs(room.capacity - preferredCapacity)
      const capacityScore = Math.max(0, 100 - capacityDiff * 10)
      score += capacityScore * 0.4
      if (capacityDiff <= 2) {
        reasons.push(`容量匹配：${room.capacity}人会议室符合您的偏好`)
      }

      // 位置偏好评分 (30%权重)
      const locationIndex = preferredLocations.indexOf(room.location)
      if (locationIndex >= 0) {
        const locationScore = 100 - locationIndex * 20
        score += locationScore * 0.3
        reasons.push(`位置偏好：您经常使用${room.location}的会议室`)
      }

      // 历史使用评分 (20%权重)
      const roomIndex = preferredRooms.indexOf(room.id)
      if (roomIndex >= 0) {
        const historyScore = 100 - roomIndex * 15
        score += historyScore * 0.2
        reasons.push(`历史偏好：您之前使用过${room.roomName}`)
      }

      // 时间模式评分 (10%权重)
      const currentHour = new Date().getHours()
      const timePattern = userProfile.value.meetingPatterns[currentHour] || 0
      const timeScore = Math.min(100, timePattern * 20)
      score += timeScore * 0.1

      if (score > 30) { // 只推荐评分超过30分的会议室
        recommendations.push({
          roomId: room.id,
          roomName: room.roomName,
          location: room.location,
          capacity: room.capacity,
          recommendationScore: Math.round(score),
          recommendationReason: reasons.join('；') || '基于您的使用习惯推荐',
          matchDetails: {
            capacityScore: Math.round(capacityScore),
            locationScore: locationIndex >= 0 ? Math.round(100 - locationIndex * 20) : 0,
            historyScore: roomIndex >= 0 ? Math.round(100 - roomIndex * 15) : 0,
            timeScore: Math.round(timeScore)
          },
          recommendationType: 'personalized'
        })
      }
    })

    // 算法2: 协同过滤推荐（基于相似用户）
    const collaborativeRecommendations = await getCollaborativeRecommendations(allRooms)
    recommendations.push(...collaborativeRecommendations)

    // 去重并排序
    const uniqueRecommendations = recommendations.filter((rec, index, self) =>
      index === self.findIndex(r => r.roomId === rec.roomId)
    )
    
    return uniqueRecommendations
      .sort((a, b) => b.recommendationScore - a.recommendationScore)
      .slice(0, 5)
  }

  /**
   * 获取热门推荐（冷启动）
   */
  const getPopularRecommendations = (allRooms) => {
    return allRooms
      .sort((a, b) => b.capacity - a.capacity) // 按容量排序
      .slice(0, 3)
      .map((room, index) => ({
        roomId: room.id,
        roomName: room.roomName,
        location: room.location,
        capacity: room.capacity,
        recommendationScore: 85 - index * 10,
        recommendationReason: '热门推荐：这是最受欢迎的会议室之一',
        matchDetails: {
          capacityScore: 90,
          locationScore: 80,
          historyScore: 0,
          timeScore: 70
        },
        recommendationType: 'popular'
      }))
  }

  /**
   * 协同过滤推荐
   */
  const getCollaborativeRecommendations = async (allRooms) => {
    try {
      // 调用后端协同推荐API
      const response = await api.post('/api/recommendation/collaborative', {
        userId: userStore.user?.id || 1,
        limit: 2
      })
      
      if (response.code === 200) {
        return response.data.map(rec => ({
          ...rec,
          recommendationType: 'collaborative'
        }))
      }
    } catch (error) {
      console.warn('协同推荐API不可用:', error)
    }
    
    return []
  }

  /**
   * 发送行为数据到后端
   */
  const sendBehaviorData = async (type, data) => {
    try {
      await api.post(trackingConfig.trackingEndpoints[type], data)
    } catch (error) {
      console.warn(`发送${type}行为数据失败:`, error)
    }
  }

  /**
   * 获取会话ID
   */
  const getSessionId = () => {
    let sessionId = sessionStorage.getItem('userSessionId')
    if (!sessionId) {
      sessionId = 'session_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9)
      sessionStorage.setItem('userSessionId', sessionId)
    }
    return sessionId
  }

  /**
   * 保存用户画像到本地存储
   */
  const saveToLocalStorage = () => {
    try {
      localStorage.setItem('userProfile', JSON.stringify(userProfile.value))
    } catch (error) {
      console.warn('保存用户画像失败:', error)
    }
  }

  /**
   * 从本地存储加载用户画像
   */
  const loadFromLocalStorage = () => {
    try {
      const saved = localStorage.getItem('userProfile')
      if (saved) {
        const data = JSON.parse(saved)
        userProfile.value = { ...userProfile.value, ...data }
      }
    } catch (error) {
      console.warn('加载用户画像失败:', error)
    }
  }

  /**
   * 获取用户画像摘要
   */
  const getUserProfileSummary = () => {
    return {
      preferredCapacity: userProfile.value.preferredCapacity,
      favoriteLocation: userProfile.value.preferredLocations[0]?.location,
      favoriteRoom: userProfile.value.preferredRooms[0]?.roomName,
      totalBookings: userProfile.value.behaviorData.bookingHistory.length,
      mostActiveHour: Object.entries(userProfile.value.meetingPatterns)
        .sort(([,a], [,b]) => b - a)[0]?.[0]
    }
  }

  // 页面加载时恢复用户画像
  onMounted(() => {
    loadFromLocalStorage()
  })

  // 页面卸载时保存用户画像
  onUnmounted(() => {
    saveToLocalStorage()
  })

  return {
    userProfile,
    trackView,
    trackClick,
    trackBooking,
    generateSmartRecommendations,
    getUserProfileSummary
  }
}
