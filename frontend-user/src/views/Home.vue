<template>
  <div class="modern-home">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <div class="welcome-content">
        <div class="welcome-text">
          <h1 class="welcome-title">
            欢迎使用<span class="gradient-text">智能会议系统</span>
          </h1>
          <p class="welcome-subtitle">
            高效管理会议室，智能预约，实时监控，让会议更简单
          </p>
        </div>
        <div class="welcome-stats">
          <div class="stat-item">
            <div class="stat-number">{{ stats.totalRooms }}</div>
            <div class="stat-label">会议室</div>
          </div>
          <div class="stat-item">
            <div class="stat-number">{{ stats.todayMeetings }}</div>
            <div class="stat-label">今日会议</div>
          </div>
          <div class="stat-item">
            <div class="stat-number">{{ stats.activeUsers }}</div>
            <div class="stat-label">活跃用户</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 智能推荐区域 -->
    <div class="smart-recommendation-hero">
      <div class="hero-header">
        <div class="hero-title">
          <el-icon class="hero-icon"><MagicStick /></el-icon>
          <h2>智能会议室推荐</h2>
        </div>
        <p class="hero-subtitle">基于您的使用习惯，为您推荐最合适的会议室</p>
        
        <!-- 用户画像摘要 -->
        <div v-if="profileSummary.preferredCapacity" class="profile-summary">
          <el-tag type="info" size="small">
            偏好容量：{{ profileSummary.preferredCapacity }}人
          </el-tag>
          <el-tag v-if="profileSummary.favoriteLocation" type="success" size="small">
            常用位置：{{ profileSummary.favoriteLocation }}
          </el-tag>
          <el-tag v-if="profileSummary.totalBookings > 0" type="warning" size="small">
            预约次数：{{ profileSummary.totalBookings }}
          </el-tag>
        </div>
      </div>
      
      <div class="quick-recommendation">
        <div class="recommendation-actions">
          <el-button 
            type="primary" 
            size="large" 
            @click="generateAutoRecommendations"
            :loading="recommendationLoading"
            class="recommend-btn"
          >
            <el-icon><MagicStick /></el-icon>
            智能推荐
          </el-button>
          
          <el-button 
            type="default" 
            size="large" 
            @click="showManualSearch = true"
            class="manual-btn"
          >
            <el-icon><Search /></el-icon>
            手动搜索
          </el-button>
        </div>
        
        <!-- 快速推荐结果 -->
        <div v-if="quickRecommendations.length > 0" class="quick-results">
          <div class="results-header">
            <h3>为您推荐以下会议室</h3>
            <el-button type="text" @click="$router.push('/room-recommendation')">
              查看更多推荐 <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
          
          <div class="recommendation-cards">
            <div 
              v-for="(room, index) in quickRecommendations" 
              :key="room.roomId"
              class="recommendation-card"
              :class="[`rank-${index + 1}`, room.recommendationType]"
              @click="selectRoom(room)"
            >
              <!-- 推荐类型标签 -->
              <div class="recommendation-type">
                <el-tag 
                  :type="getRecommendationTypeColor(room.recommendationType)"
                  size="small"
                >
                  {{ getRecommendationTypeName(room.recommendationType) }}
                </el-tag>
              </div>
              
              <div class="rank-badge">
                <span v-if="index === 0">🥇</span>
                <span v-else-if="index === 1">🥈</span>
                <span v-else-if="index === 2">🥉</span>
                <span v-else>{{ index + 1 }}</span>
              </div>
              
              <div class="room-info">
                <h4>{{ room.roomName }}</h4>
                <p class="location">{{ room.location }}</p>
                <p class="capacity">容量: {{ room.capacity }}人</p>
              </div>
              
              <div class="recommendation-score">
                <div class="score-circle">
                  <span class="score-text">{{ Math.round(room.recommendationScore) }}</span>
                </div>
                <span class="score-label">匹配度</span>
              </div>
              
              <div class="recommendation-reason">
                <el-icon><Sunny /></el-icon>
                <span>{{ room.recommendationReason }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 手动搜索对话框 -->
    <el-dialog 
      v-model="showManualSearch" 
      title="手动搜索会议室" 
      width="600px"
      :before-close="handleCloseSearch"
    >
      <div class="search-form">
        <el-form :model="searchForm" label-width="120px">
          <el-form-item label="参会人数：">
            <el-input-number 
              v-model="searchForm.attendeeCount" 
              :min="1" 
              :max="100" 
              placeholder="请输入参会人数"
              style="width: 100%"
            />
          </el-form-item>
          
          <el-form-item label="会议室位置：">
            <el-select 
              v-model="searchForm.location" 
              placeholder="请选择位置"
              clearable
              style="width: 100%"
            >
              <el-option label="1楼" value="1楼" />
              <el-option label="2楼" value="2楼" />
              <el-option label="3楼" value="3楼" />
              <el-option label="4楼" value="4楼" />
              <el-option label="5楼" value="5楼" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="设备需求：">
            <el-checkbox-group v-model="searchForm.equipment">
              <el-checkbox label="projector">投影仪</el-checkbox>
              <el-checkbox label="whiteboard">白板</el-checkbox>
              <el-checkbox label="ac">空调</el-checkbox>
              <el-checkbox label="wifi">WiFi</el-checkbox>
              <el-checkbox label="computer">电脑</el-checkbox>
              <el-checkbox label="phone">电话</el-checkbox>
            </el-checkbox-group>
          </el-form-item>
          
          <el-form-item label="容量范围：">
            <el-slider 
              v-model="searchForm.capacityRange" 
              range
              :min="1" 
              :max="100"
              :marks="{ 1: '1人', 25: '25人', 50: '50人', 100: '100人' }"
            />
          </el-form-item>
        </el-form>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleCloseSearch">取消</el-button>
          <el-button type="primary" @click="performManualSearch" :loading="recommendationLoading">
            开始搜索
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 快捷功能区 -->
    <div class="quick-actions">
      <h2 class="section-title">快捷功能</h2>
      <div class="action-cards">
        <el-row :gutter="24">
          <el-col :span="6" :xs="24" :sm="12" :md="12" :lg="6">
            <div class="modern-card primary-card" @click="$router.push('/rooms')">
              <div class="card-icon">
                <el-icon size="40"><OfficeBuilding /></el-icon>
              </div>
              <h3>会议室列表</h3>
              <p>查看所有可用会议室</p>
              <div class="card-arrow">
                <el-icon><ArrowRight /></el-icon>
              </div>
            </div>
          </el-col>
          
          <el-col :span="6" :xs="24" :sm="12" :md="12" :lg="6">
            <div class="modern-card success-card" @click="$router.push('/room-recommendation')">
              <div class="card-icon">
                <el-icon size="40"><MagicStick /></el-icon>
              </div>
              <h3>智能推荐</h3>
              <p>获取个性化会议室推荐</p>
              <div class="card-arrow">
                <el-icon><ArrowRight /></el-icon>
              </div>
            </div>
          </el-col>
          
          <el-col :span="6" :xs="24" :sm="12" :md="12" :lg="6">
            <div class="modern-card warning-card" @click="$router.push('/create-reservation')">
              <div class="card-icon">
                <el-icon size="40"><Calendar /></el-icon>
              </div>
              <h3>预约会议</h3>
              <p>快速预约会议室</p>
              <div class="card-arrow">
                <el-icon><ArrowRight /></el-icon>
              </div>
            </div>
          </el-col>
          
          <el-col :span="6" :xs="24" :sm="12" :md="12" :lg="6">
            <div class="modern-card info-card" @click="$router.push('/my-reservations')">
              <div class="card-icon">
                <el-icon size="40"><List /></el-icon>
              </div>
              <h3>我的预约</h3>
              <p>查看我的预约记录</p>
              <div class="card-arrow">
                <el-icon><ArrowRight /></el-icon>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>

    <!-- 最近活动 -->
    <div class="recent-activities">
      <h2 class="section-title">最近活动</h2>
      <div class="activity-list">
        <div 
          v-for="activity in recentActivities" 
          :key="activity.id"
          class="activity-item"
          :class="activity.type"
        >
          <div class="activity-icon">
            <el-icon v-if="activity.type === 'success'"><Check /></el-icon>
            <el-icon v-else-if="activity.type === 'warning'"><Calendar /></el-icon>
            <el-icon v-else><User /></el-icon>
          </div>
          <div class="activity-content">
            <h4>{{ activity.title }}</h4>
            <p class="activity-description">{{ activity.description }}</p>
            <span class="activity-time">{{ formatTime(activity.time) }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  OfficeBuilding, Calendar, List, ArrowRight, MagicStick, User, Search, Sunny, Check
} from '@element-plus/icons-vue'
import api from '../utils/api'
import { useUserBehaviorTracking } from '../composables/useUserBehaviorTracking'
import { useBigModelAnalysis } from '../composables/useBigModelAnalysis'

export default {
  name: 'Home',
  components: {
    OfficeBuilding,
    Calendar,
    List,
    ArrowRight,
    MagicStick,
    User,
    Search,
    Sunny,
    Check
  },
  setup() {
    const router = useRouter()
    const stats = ref({
      totalRooms: 0,
      todayMeetings: 0,
      activeUsers: 0
    })
    
    const recommendationLoading = ref(false)
    const quickRecommendations = ref([])
    const allRooms = ref([])
    const showManualSearch = ref(false)
    
    // 手动搜索表单
    const searchForm = ref({
      attendeeCount: 5,
      location: '',
      equipment: [],
      capacityRange: [1, 50]
    })
    
    // 使用行为追踪系统
    const {
      userProfile,
      trackView,
      trackClick,
      trackBooking,
      generateSmartRecommendations,
      getUserProfileSummary
    } = useUserBehaviorTracking()
    
    // 使用大模型分析
    const { generateRecommendationReason } = useBigModelAnalysis()
    
    // 用户画像摘要
    const profileSummary = computed(() => getUserProfileSummary())
    
    const recentActivities = ref([
      {
        id: 1,
        type: 'success',
        title: '会议室A预约成功',
        description: '张三预约了会议室A，时间：14:00-16:00',
        time: Date.now() - 300000
      },
      {
        id: 2,
        type: 'warning',
        title: '即将开始的会议',
        description: '您有一个会议将在30分钟后开始',
        time: Date.now() - 600000
      },
      {
        id: 3,
        type: 'info',
        title: '新用户注册',
        description: '李四注册了系统，欢迎使用',
        time: Date.now() - 1800000
      }
    ])
    
    const loadStats = async () => {
      try {
        // 模拟数据，实际应该从API获取
        stats.value = {
          totalRooms: 12,
          todayMeetings: 8,
          activeUsers: 25
        }
      } catch (error) {
        console.error('加载统计数据失败:', error)
      }
    }
    
    const formatTime = (time) => {
      const now = Date.now()
      const diff = now - time
      const minutes = Math.floor(diff / 60000)
      
      if (minutes < 1) return '刚刚'
      if (minutes < 60) return `${minutes}分钟前`
      if (minutes < 1440) return `${Math.floor(minutes / 60)}小时前`
      return `${Math.floor(minutes / 1440)}天前`
    }
    
    // 自动生成智能推荐（基于用户行为）
    const generateAutoRecommendations = async () => {
      recommendationLoading.value = true
      try {
        // 获取所有会议室数据
        if (allRooms.value.length === 0) {
          const roomsResponse = await api.get('/room/list')
          if (roomsResponse.code === 200) {
            allRooms.value = roomsResponse.data
          }
        }
        
        // 基于用户行为生成智能推荐
        const recommendations = await generateSmartRecommendations(allRooms.value)
        
        if (recommendations.length > 0) {
          quickRecommendations.value = recommendations
          ElMessage.success('为您生成智能推荐！')
        } else {
          ElMessage.info('暂无推荐数据，请先浏览会议室')
        }
      } catch (error) {
        console.error('生成智能推荐失败:', error)
        ElMessage.error('生成推荐失败，请稍后重试')
      } finally {
        recommendationLoading.value = false
      }
    }
    
    // 手动搜索（保留原有功能作为备选）
    const performManualSearch = async () => {
      recommendationLoading.value = true
      try {
        // 获取所有会议室数据
        if (allRooms.value.length === 0) {
          const roomsResponse = await api.get('/room/list')
          if (roomsResponse.code === 200) {
            allRooms.value = roomsResponse.data
          }
        }
        
        // 根据搜索条件筛选会议室
        let filteredRooms = allRooms.value
        
        // 按参会人数筛选
        if (searchForm.value.attendeeCount) {
          filteredRooms = filteredRooms.filter(room => 
            room.capacity >= searchForm.value.attendeeCount
          )
        }
        
        // 按位置筛选
        if (searchForm.value.location) {
          filteredRooms = filteredRooms.filter(room => 
            room.location.includes(searchForm.value.location)
          )
        }
        
        // 按容量范围筛选
        if (searchForm.value.capacityRange) {
          filteredRooms = filteredRooms.filter(room => 
            room.capacity >= searchForm.value.capacityRange[0] && 
            room.capacity <= searchForm.value.capacityRange[1]
          )
        }
        
        // 按设备需求筛选（简化处理）
        if (searchForm.value.equipment.length > 0) {
          filteredRooms = filteredRooms.filter(room => {
            // 假设设备字段是用逗号分隔的字符串
            const roomEquipment = room.equipment || ''
            return searchForm.value.equipment.some(eq => 
              roomEquipment.toLowerCase().includes(eq.toLowerCase())
            )
          })
        }
        
        // 生成推荐结果
        const recommendedRooms = await Promise.all(
          filteredRooms.slice(0, 5).map(async (room, index) => {
            const recommendationReason = await generateSearchReason(room, index)
            
            return {
              roomId: room.id,
              roomName: room.roomName,
              location: room.location,
              capacity: room.capacity,
              recommendationScore: Math.max(95 - index * 5, 75),
              recommendationReason: recommendationReason,
              matchDetails: {
                capacityScore: Math.min(100, (room.capacity / (searchForm.value.attendeeCount || 5)) * 80),
                locationScore: searchForm.value.location && room.location.includes(searchForm.value.location) ? 95 : 80,
                equipmentScore: searchForm.value.equipment.length > 0 ? 85 : 75
              },
              recommendationType: 'manual'
            }
          })
        )
        
        quickRecommendations.value = recommendedRooms
        showManualSearch.value = false
        
        if (recommendedRooms.length > 0) {
          ElMessage.success(`找到 ${recommendedRooms.length} 个符合条件的会议室`)
        } else {
          ElMessage.warning('未找到符合条件的会议室，请调整搜索条件')
        }
      } catch (error) {
        console.error('手动搜索失败:', error)
        ElMessage.error('搜索失败，请稍后重试')
      } finally {
        recommendationLoading.value = false
      }
    }
    
    // 关闭搜索对话框
    const handleCloseSearch = () => {
      showManualSearch.value = false
    }
    
    // 生成搜索推荐理由
    const generateSearchReason = async (room, rank) => {
      const attendeeCount = searchForm.value.attendeeCount
      const userProfile = profileSummary.value
      
      try {
        // 使用大模型生成推荐理由
        const reason = await generateRecommendationReason(
          userProfile,
          {
            roomName: room.roomName,
            location: room.location,
            capacity: room.capacity,
            equipment: room.equipment
          },
          {
            attendeeCount: attendeeCount,
            meetingType: 'regular'
          }
        )
        
        return reason
      } catch (error) {
        console.warn('大模型生成推荐理由失败，使用默认逻辑:', error)
        
        // 降级到默认逻辑
        const reasons = []
        
        if (attendeeCount && room.capacity >= attendeeCount) {
          reasons.push(`容量匹配：${room.capacity}人会议室满足${attendeeCount}人需求`)
        }
        
        if (searchForm.value.location && room.location.includes(searchForm.value.location)) {
          reasons.push(`位置匹配：位于${searchForm.value.location}`)
        }
        
        if (searchForm.value.equipment.length > 0) {
          reasons.push('设备齐全：配备所需设备')
        }
        
        if (reasons.length === 0) {
          reasons.push('基本条件符合：满足您的搜索要求')
        }
        
        return reasons.join('；')
      }
    }
    
    // 选择会议室
    const selectRoom = (room) => {
      ElMessage.success(`您选择了 ${room.roomName}，即将跳转到预约页面...`)
      setTimeout(() => {
        // 跳转到预约页面并传递参数
        router.push({ path: '/create-reservation', query: { roomId: room.roomId } })
      }, 1000)
    }
    
    // 获取推荐类型名称
    const getRecommendationTypeName = (type) => {
      const typeNames = {
        personalized: '个性化推荐',
        collaborative: '相似用户推荐',
        popular: '热门推荐',
        manual: '手动搜索'
      }
      return typeNames[type] || '智能推荐'
    }
    
    // 获取推荐类型颜色
    const getRecommendationTypeColor = (type) => {
      const typeColors = {
        personalized: 'success',
        collaborative: 'primary',
        popular: 'warning',
        manual: 'info'
      }
      return typeColors[type] || 'default'
    }
    
    onMounted(() => {
      loadStats()
      // 页面加载时自动生成智能推荐
      setTimeout(() => {
        generateAutoRecommendations()
      }, 1000)
    })
    
    return {
      stats,
      recentActivities,
      recommendationLoading,
      quickRecommendations,
      profileSummary,
      showManualSearch,
      searchForm,
      formatTime,
      generateAutoRecommendations,
      performManualSearch,
      handleCloseSearch,
      generateRecommendationReason,
      getRecommendationTypeName,
      getRecommendationTypeColor,
      selectRoom,
      trackView,
      trackClick
    }
  }
}
</script>

<style scoped>
/* 现代化首页 */
.modern-home {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
}

/* 欢迎区域 */
.welcome-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  padding: 40px;
  margin-bottom: 40px;
  color: white;
}

.welcome-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 30px;
}

.welcome-title {
  font-size: 36px;
  font-weight: 700;
  margin: 0 0 12px 0;
}

.gradient-text {
  background: linear-gradient(45deg, #fbbf24, #f59e0b);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.welcome-subtitle {
  font-size: 18px;
  opacity: 0.9;
  margin: 0;
}

.welcome-stats {
  display: flex;
  gap: 30px;
}

.stat-item {
  text-align: center;
}

.stat-number {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  opacity: 0.8;
}

/* 智能推荐英雄区域 */
.smart-recommendation-hero {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  padding: 40px;
  margin-bottom: 40px;
  color: white;
}

.hero-header {
  text-align: center;
  margin-bottom: 30px;
}

.hero-title {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 12px;
}

.hero-icon {
  font-size: 36px;
  color: #fbbf24;
}

.hero-title h2 {
  font-size: 32px;
  font-weight: 600;
  margin: 0;
}

.hero-subtitle {
  font-size: 16px;
  opacity: 0.9;
  margin: 0;
}

/* 用户画像摘要 */
.profile-summary {
  margin-top: 15px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  justify-content: center;
}

/* 推荐操作按钮 */
.recommendation-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  margin-bottom: 20px;
}

.recommend-btn {
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  border: none;
  color: white;
  height: 40px;
  padding: 0 24px;
  font-size: 16px;
  border-radius: 25px;
  transition: all 0.3s ease;
}

.recommend-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(99, 102, 241, 0.3);
}

.manual-btn {
  background: white;
  border: 2px solid #e5e7eb;
  color: #374151;
  height: 40px;
  padding: 0 24px;
  font-size: 16px;
  border-radius: 25px;
  transition: all 0.3s ease;
}

.manual-btn:hover {
  border-color: #6366f1;
  color: #6366f1;
}

/* 快速推荐结果 */
.quick-results {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  padding: 24px;
  backdrop-filter: blur(10px);
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.results-header h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}

/* 推荐卡片 */
.recommendation-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
}

.recommendation-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 16px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  color: #333;
}

.recommendation-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}

.recommendation-type {
  position: absolute;
  top: -8px;
  left: 10px;
  z-index: 2;
}

.rank-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  font-size: 24px;
  font-weight: bold;
}

.room-info h4 {
  margin: 0 0 8px 0;
  font-size: 18px;
  font-weight: 600;
}

.room-info p {
  margin: 4px 0;
  color: #666;
}

.recommendation-score {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 15px 0;
}

.score-circle {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: bold;
  font-size: 14px;
}

.score-label {
  font-size: 14px;
  color: #666;
}

.recommendation-reason {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #555;
}

/* 不同推荐类型的卡片样式 */
.recommendation-card.personalized {
  border-left: 4px solid #67c23a;
}

.recommendation-card.collaborative {
  border-left: 4px solid #409eff;
}

.recommendation-card.popular {
  border-left: 4px solid #e6a23c;
}

.recommendation-card.manual {
  border-left: 4px solid #909399;
}

/* 快捷功能区 */
.quick-actions {
  margin-bottom: 40px;
}

.section-title {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 20px;
  color: #333;
}

.action-cards .modern-card {
  background: white;
  border-radius: 16px;
  padding: 30px 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
  height: 100%;
}

.modern-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

.primary-card {
  border-color: #6366f1;
  background: linear-gradient(135deg, #f0f9ff, #e0f2fe);
}

.success-card {
  border-color: #10b981;
  background: linear-gradient(135deg, #f0fdf4, #dcfce7);
}

.warning-card {
  border-color: #f59e0b;
  background: linear-gradient(135deg, #fffbeb, #fef3c7);
}

.info-card {
  border-color: #3b82f6;
  background: linear-gradient(135deg, #eff6ff, #dbeafe);
}

.card-icon {
  margin-bottom: 16px;
  color: #6366f1;
}

.modern-card h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  font-weight: 600;
}

.modern-card p {
  margin: 0 0 16px 0;
  color: #666;
  font-size: 14px;
}

.card-arrow {
  color: #6366f1;
  font-size: 20px;
}

/* 最近活动 */
.recent-activities {
  background: white;
  border-radius: 16px;
  padding: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
}

.activity-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.activity-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border-radius: 12px;
  background: #f9fafb;
}

.activity-item.success {
  background: #f0fdf4;
  border-left: 4px solid #10b981;
}

.activity-item.warning {
  background: #fffbeb;
  border-left: 4px solid #f59e0b;
}

.activity-item.info {
  background: #eff6ff;
  border-left: 4px solid #3b82f6;
}

.activity-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
}

.activity-content {
  flex: 1;
}

.activity-content h4 {
  margin: 0 0 4px 0;
  font-size: 16px;
  font-weight: 600;
}

.activity-description {
  margin: 0 0 4px 0;
  color: #666;
  font-size: 14px;
}

.activity-time {
  font-size: 12px;
  color: #999;
}

/* 手动搜索对话框 */
.search-form {
  padding: 20px 0;
}

.search-form .el-form-item {
  margin-bottom: 24px;
}

.search-form .el-checkbox-group {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.search-form .el-slider {
  margin: 20px 0;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .welcome-content {
    flex-direction: column;
    text-align: center;
  }
  
  .welcome-stats {
    justify-content: center;
  }
  
  .recommendation-cards {
    grid-template-columns: 1fr;
  }
  
  .recommendation-actions {
    flex-direction: column;
    align-items: center;
  }
  
  .action-cards .el-col {
    margin-bottom: 16px;
  }
}
</style>
