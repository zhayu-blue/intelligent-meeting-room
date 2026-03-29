import { ref } from 'vue'
import api from '../utils/api'

/**
 * 大模型数据分析Composable
 */
export function useBigModelAnalysis() {
  const analysisLoading = ref(false)
  const analysisData = ref({
    userBehaviorAnalysis: null,
    roomUsageAnalysis: null,
    demandPrediction: null,
    dashboardReport: null
  })
  const bigModelStatus = ref({
    enabled: false,
    apiAvailable: false,
    model: 'qwen-turbo',
    lastCheck: null
  })

  /**
   * 分析用户行为数据
   */
  const analyzeUserBehavior = async (userId, limit = 50) => {
    analysisLoading.value = true
    try {
      const response = await api.post('/bigmodel/analyze/user-behavior', {
        userId,
        limit
      })
      
      if (response.code === 200) {
        analysisData.value.userBehaviorAnalysis = response.data
        return response.data
      } else {
        throw new Error(response.message || '分析失败')
      }
    } catch (error) {
      console.error('用户行为分析失败:', error)
      throw error
    } finally {
      analysisLoading.value = false
    }
  }

  /**
   * 分析会议室使用趋势
   */
  const analyzeRoomUsage = async (days = 30) => {
    analysisLoading.value = true
    try {
      const response = await api.post('/bigmodel/analyze/room-usage', {
        days
      })
      
      if (response.code === 200) {
        analysisData.value.roomUsageAnalysis = response.data
        return response.data
      } else {
        throw new Error(response.message || '分析失败')
      }
    } catch (error) {
      console.error('会议室使用分析失败:', error)
      throw error
    } finally {
      analysisLoading.value = false
    }
  }

  /**
   * 生成智能推荐理由
   */
  const generateRecommendationReason = async (userProfile, roomInfo, context) => {
    try {
      const response = await api.post('/bigmodel/generate/recommendation-reason', {
        userProfile,
        roomInfo,
        context
      })
      
      if (response.code === 200) {
        return response.data
      } else {
        throw new Error(response.message || '生成推荐理由失败')
      }
    } catch (error) {
      console.error('生成推荐理由失败:', error)
      // 返回默认推荐理由
      return generateDefaultRecommendationReason(userProfile, roomInfo, context)
    }
  }

  /**
   * 预测会议室需求
   */
  const predictRoomDemand = async (days = 7) => {
    analysisLoading.value = true
    try {
      const response = await api.post('/bigmodel/predict/demand', {
        days
      })
      
      if (response.code === 200) {
        analysisData.value.demandPrediction = response.data
        return response.data
      } else {
        throw new Error(response.message || '预测失败')
      }
    } catch (error) {
      console.error('需求预测失败:', error)
      throw error
    } finally {
      analysisLoading.value = false
    }
  }

  /**
   * 获取大模型分析报告
   */
  const getDashboardReport = async () => {
    analysisLoading.value = true
    try {
      const response = await api.get('/bigmodel/report/dashboard')
      
      if (response.code === 200) {
        analysisData.value.dashboardReport = response.data
        return response.data
      } else {
        throw new Error(response.message || '获取报告失败')
      }
    } catch (error) {
      console.error('获取分析报告失败:', error)
      throw error
    } finally {
      analysisLoading.value = false
    }
  }

  /**
   * 批量生成推荐理由
   */
  const batchGenerateRecommendationReasons = async (userProfiles, roomInfos, context) => {
    try {
      const response = await api.post('/bigmodel/batch/recommendation-reasons', {
        userProfiles,
        roomInfos,
        context
      })
      
      if (response.code === 200) {
        return response.data
      } else {
        throw new Error(response.message || '批量生成失败')
      }
    } catch (error) {
      console.error('批量生成推荐理由失败:', error)
      throw error
    }
  }

  /**
   * 检查大模型状态
   */
  const checkBigModelStatus = async () => {
    try {
      const response = await api.get('/bigmodel/status')
      
      if (response.code === 200) {
        bigModelStatus.value = response.data
        return response.data
      } else {
        throw new Error(response.message || '获取状态失败')
      }
    } catch (error) {
      console.error('获取大模型状态失败:', error)
      bigModelStatus.value = {
        enabled: false,
        apiAvailable: false,
        model: 'mock',
        lastCheck: new Date().toISOString()
      }
    }
  }

  /**
   * 生成默认推荐理由（降级方案）
   */
  const generateDefaultRecommendationReason = (userProfile, roomInfo, context) => {
    const roomName = roomInfo.roomName || '会议室'
    const location = roomInfo.location || ''
    const capacity = roomInfo.capacity || 0
    const attendeeCount = context?.attendeeCount || 5

    const reasons = []
    
    // 容量匹配
    if (capacity >= attendeeCount) {
      reasons.push(`容量匹配：${capacity}人会议室满足${attendeeCount}人需求`)
    }
    
    // 位置优势
    if (location) {
      reasons.push(`位置优越：${location}，交通便利`)
    }
    
    // 用户偏好匹配
    if (userProfile?.preferredLocation && location.includes(userProfile.preferredLocation)) {
      reasons.push('符合您的位置偏好')
    }
    
    if (userProfile?.preferredCapacity && 
        Math.abs(capacity - userProfile.preferredCapacity) <= 2) {
      reasons.push('符合您的容量偏好')
    }
    
    if (reasons.length === 0) {
      reasons.push('基本条件符合：满足您的会议需求')
    }
    
    return reasons.join('；')
  }

  /**
   * 格式化分析结果
   */
  const formatAnalysisData = (data, type) => {
    if (!data) return null

    switch (type) {
      case 'user_behavior':
        return {
          preferences: data.preferences || {},
          patterns: data.patterns || {},
          characteristics: data.characteristics || {},
          suggestions: data.suggestions || []
        }
      
      case 'room_usage':
        return {
          peakHours: data.peakHours || [],
          efficientRooms: data.efficientRooms || [],
          inefficientRooms: data.inefficientRooms || [],
          optimizationSuggestions: data.optimizationSuggestions || []
        }
      
      case 'demand_prediction':
        return {
          trend: data.nextWeekTrend || '',
          peakDays: data.peakDays || [],
          recommendations: data.resourceRecommendations || []
        }
      
      default:
        return data
    }
  }

  /**
   * 重置分析数据
   */
  const resetAnalysisData = () => {
    analysisData.value = {
      userBehaviorAnalysis: null,
      roomUsageAnalysis: null,
      demandPrediction: null,
      dashboardReport: null
    }
  }

  /**
   * 获取分析摘要
   */
  const getAnalysisSummary = () => {
    const summary = {
      totalAnalyses: 0,
      completedAnalyses: 0,
      lastAnalysisTime: null
    }

    if (analysisData.value.userBehaviorAnalysis) {
      summary.totalAnalyses++
      summary.completedAnalyses++
    }
    
    if (analysisData.value.roomUsageAnalysis) {
      summary.totalAnalyses++
      summary.completedAnalyses++
    }
    
    if (analysisData.value.demandPrediction) {
      summary.totalAnalyses++
      summary.completedAnalyses++
    }
    
    if (analysisData.value.dashboardReport) {
      summary.totalAnalyses++
      summary.completedAnalyses++
    }

    summary.lastAnalysisTime = new Date().toLocaleString()
    
    return summary
  }

  // 初始化时检查状态
  checkBigModelStatus()

  return {
    analysisLoading,
    analysisData,
    bigModelStatus,
    analyzeUserBehavior,
    analyzeRoomUsage,
    generateRecommendationReason,
    predictRoomDemand,
    getDashboardReport,
    batchGenerateRecommendationReasons,
    checkBigModelStatus,
    formatAnalysisData,
    resetAnalysisData,
    getAnalysisSummary
  }
}
