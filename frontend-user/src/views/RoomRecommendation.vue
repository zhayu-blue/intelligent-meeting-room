<template>
  <div class="recommendation-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">
        <el-icon><MagicStick /></el-icon>
        智能会议室推荐
      </h1>
      <p class="page-subtitle">基于您的使用习惯和需求，为您推荐最合适的会议室</p>
    </div>

    <!-- 推荐条件设置 -->
    <div class="recommendation-form">
      <el-card class="form-card">
        <template #header>
          <div class="card-header">
            <span>推荐条件</span>
            <el-button type="primary" @click="getRecommendations" :loading="loading">
              <el-icon><Search /></el-icon>
              获取推荐
            </el-button>
          </div>
        </template>
        
        <el-form :model="recommendForm" label-width="100px" class="recommend-form-content">
          <el-row :gutter="24">
            <el-col :span="8">
              <el-form-item label="参会人数">
                <el-input-number
                  v-model="recommendForm.attendeeCount"
                  :min="1"
                  :max="100"
                  placeholder="请输入参会人数"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="会议时间">
                <el-date-picker
                  v-model="meetingTimeRange"
                  type="datetimerange"
                  range-separator="至"
                  start-placeholder="开始时间"
                  end-placeholder="结束时间"
                  format="YYYY-MM-DD HH:mm"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  style="width: 100%"
                  @change="onTimeRangeChange"
                />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="推荐数量">
                <el-select v-model="recommendForm.limit" style="width: 100%">
                  <el-option label="3个" :value="3" />
                  <el-option label="5个" :value="5" />
                  <el-option label="8个" :value="8" />
                  <el-option label="10个" :value="10" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="所需设备">
                <el-select
                  v-model="recommendForm.requiredEquipment"
                  multiple
                  filterable
                  allow-create
                  default-first-option
                  placeholder="请输入所需设备"
                  style="width: 100%"
                >
                  <el-option label="投影仪" value="投影仪" />
                  <el-option label="白板" value="白板" />
                  <el-option label="电视" value="电视" />
                  <el-option label="音响" value="音响" />
                  <el-option label="麦克风" value="麦克风" />
                  <el-option label="网络" value="网络" />
                  <el-option label="空调" value="空调" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="期望位置">
                <el-select
                  v-model="recommendForm.preferredLocations"
                  multiple
                  filterable
                  allow-create
                  default-first-option
                  placeholder="请输入期望位置"
                  style="width: 100%"
                >
                  <el-option label="一楼" value="一楼" />
                  <el-option label="二楼" value="二楼" />
                  <el-option label="三楼" value="三楼" />
                  <el-option label="东区" value="东区" />
                  <el-option label="西区" value="西区" />
                  <el-option label="南区" value="南区" />
                  <el-option label="北区" value="北区" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </el-card>
    </div>

    <!-- 推荐结果 -->
    <div class="recommendation-results" v-if="recommendations.length > 0">
      <div class="results-header">
        <h2 class="results-title">推荐结果</h2>
        <div class="results-stats">
          <el-tag type="success">为您推荐了 {{ recommendations.length }} 个会议室</el-tag>
        </div>
      </div>

      <div class="recommendation-cards">
        <el-row :gutter="24">
          <el-col 
            v-for="(room, index) in recommendations" 
            :key="room.roomId"
            :span="8"
            :xs="24"
            :sm="12"
            :md="8"
            :lg="8"
          >
            <div class="recommendation-card" :class="getCardClass(index)">
              <!-- 推荐排名 -->
              <div class="recommendation-rank">
                <span class="rank-number">{{ index + 1 }}</span>
                <div class="rank-score">{{ room.recommendationScore }}分</div>
              </div>

              <!-- 会议室信息 -->
              <div class="room-info">
                <h3 class="room-name">{{ room.roomName }}</h3>
                <p class="room-location">
                  <el-icon><Location /></el-icon>
                  {{ room.location }}
                </p>
                <div class="room-details">
                  <div class="detail-item">
                    <el-icon><User /></el-icon>
                    <span>容量: {{ room.capacity }}人</span>
                  </div>
                  <div class="detail-item">
                    <el-icon><Clock /></el-icon>
                    <span>今日可用: {{ room.availableSlotsToday }}个时段</span>
                  </div>
                  <div class="detail-item" v-if="room.userHistoryCount > 0">
                    <el-icon><Star /></el-icon>
                    <span>您已使用{{ room.userHistoryCount }}次</span>
                  </div>
                </div>
              </div>

              <!-- 推荐理由 -->
              <div class="recommendation-reason">
                <el-icon><Sunny /></el-icon>
                <span>{{ room.recommendationReason }}</span>
              </div>

              <!-- 匹配度详情 -->
              <div class="match-details" v-if="room.matchDetails">
                <div class="match-item">
                  <span class="match-label">容量匹配</span>
                  <el-progress 
                    :percentage="room.matchDetails.capacityScore" 
                    :color="getProgressColor(room.matchDetails.capacityScore)"
                    :show-text="false"
                    :stroke-width="6"
                  />
                  <span class="match-score">{{ room.matchDetails.capacityScore }}%</span>
                </div>
                <div class="match-item">
                  <span class="match-label">设备匹配</span>
                  <el-progress 
                    :percentage="room.matchDetails.equipmentScore" 
                    :color="getProgressColor(room.matchDetails.equipmentScore)"
                    :show-text="false"
                    :stroke-width="6"
                  />
                  <span class="match-score">{{ room.matchDetails.equipmentScore }}%</span>
                </div>
                <div class="match-item">
                  <span class="match-label">时间可用</span>
                  <el-progress 
                    :percentage="room.matchDetails.availabilityScore" 
                    :color="getProgressColor(room.matchDetails.availabilityScore)"
                    :show-text="false"
                    :stroke-width="6"
                  />
                  <span class="match-score">{{ room.matchDetails.availabilityScore }}%</span>
                </div>
              </div>

              <!-- 操作按钮 -->
              <div class="card-actions">
                <el-button type="primary" size="small" @click="selectRoom(room)">
                  选择此会议室
                </el-button>
                <el-button size="small" @click="viewRoomDetail(room)">
                  查看详情
                </el-button>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>

    <!-- 空状态 -->
    <div class="empty-state" v-else-if="!loading && hasSearched">
      <el-empty description="暂无推荐结果">
        <template #image>
          <el-icon size="80" color="#d3d3d3"><Search /></el-icon>
        </template>
        <el-button type="primary" @click="resetForm">重新设置条件</el-button>
      </el-empty>
    </div>

    <!-- 初始状态 -->
    <div class="initial-state" v-else-if="!loading && !hasSearched">
      <el-card class="welcome-card">
        <div class="welcome-content">
          <el-icon size="60" color="#6366F1"><MagicStick /></el-icon>
          <h2>智能会议室推荐</h2>
          <p>设置您的会议需求，AI将为您推荐最合适的会议室</p>
          <el-button type="primary" size="large" @click="getQuickRecommendations">
            <el-icon><Lightning /></el-icon>
            快速推荐
          </el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  MagicStick, Search, Location, User, Clock, Star, 
  Sunny, Lightning 
} from '@element-plus/icons-vue'
import api from '../utils/api'

export default {
  name: 'RoomRecommendation',
  components: {
    MagicStick,
    Search,
    Location,
    User,
    Clock,
    Star,
    Sunny,
    Lightning
  },
  setup() {
    const router = useRouter()
    const loading = ref(false)
    const hasSearched = ref(false)
    const recommendations = ref([])
    const meetingTimeRange = ref([])

    const recommendForm = reactive({
      attendeeCount: 5,
      startTime: '',
      endTime: '',
      requiredEquipment: [],
      preferredLocations: [],
      limit: 5,
      sortBy: 'score'
    })

    // 获取推荐
    const getRecommendations = async () => {
      if (!validateForm()) return

      loading.value = true
      try {
        const response = await api.post('/room/recommend', recommendForm)
        if (response.code === 200) {
          console.log('推荐数据:', response.data)
          recommendations.value = response.data
          hasSearched.value = true
          ElMessage.success(`为您推荐了 ${response.data.length} 个会议室`)
        } else {
          ElMessage.error(response.message || '获取推荐失败')
        }
      } catch (error) {
        console.error('获取推荐失败:', error)
        ElMessage.error('获取推荐失败，请稍后重试')
      } finally {
        loading.value = false
      }
    }

    // 快速推荐
    const getQuickRecommendations = async () => {
      loading.value = true
      try {
        const response = await api.get('/room/recommend/quick', {
          params: { attendeeCount: recommendForm.attendeeCount }
        })
        if (response.code === 200) {
          recommendations.value = response.data
          hasSearched.value = true
          ElMessage.success('快速推荐完成')
        }
      } catch (error) {
        console.error('快速推荐失败:', error)
        ElMessage.error('快速推荐失败')
      } finally {
        loading.value = false
      }
    }

    // 时间范围变化
    const onTimeRangeChange = (timeRange) => {
      if (timeRange && timeRange.length === 2) {
        recommendForm.startTime = timeRange[0]
        recommendForm.endTime = timeRange[1]
      } else {
        recommendForm.startTime = ''
        recommendForm.endTime = ''
      }
    }

    // 表单验证
    const validateForm = () => {
      if (!recommendForm.attendeeCount || recommendForm.attendeeCount <= 0) {
        ElMessage.warning('请输入参会人数')
        return false
      }
      if (!recommendForm.startTime || !recommendForm.endTime) {
        ElMessage.warning('请选择会议时间')
        return false
      }
      return true
    }

    // 重置表单
    const resetForm = () => {
      recommendForm.attendeeCount = 5
      recommendForm.startTime = ''
      recommendForm.endTime = ''
      recommendForm.requiredEquipment = []
      recommendForm.preferredLocations = []
      recommendForm.limit = 5
      meetingTimeRange.value = []
      hasSearched.value = false
      recommendations.value = []
    }

    // 选择会议室
    const selectRoom = (room) => {
      console.log('选择会议室:', room)
      console.log('会议室ID:', room.id, 'roomId:', room.roomId)
      console.log('会议室名称:', room.roomName)
      
      ElMessage.success(`您选择了 ${room.roomName}，即将跳转到预约页面...`)
      
      // 使用正确的字段名
      const roomId = room.id || room.roomId
      
      // 跳转到预约页面，并传递会议室信息
      router.push({
        path: '/create-reservation',
        query: {
          roomId: roomId,
          roomName: room.roomName
        }
      })
    }

    // 查看会议室详情
    const viewRoomDetail = (room) => {
      // 可以跳转到会议室详情页或显示详情弹窗
      ElMessage.info(`查看 ${room.roomName} 详情`)
    }

    // 获取卡片样式类
    const getCardClass = (index) => {
      if (index === 0) return 'rank-first'
      if (index === 1) return 'rank-second'
      if (index === 2) return 'rank-third'
      return 'rank-normal'
    }

    // 获取进度条颜色
    const getProgressColor = (score) => {
      if (score >= 80) return '#67C23A'
      if (score >= 60) return '#E6A23C'
      return '#F56C6C'
    }

    onMounted(() => {
      // 设置默认时间范围（明天同一时间）
      const tomorrow = new Date()
      tomorrow.setDate(tomorrow.getDate() + 1)
      const startTime = new Date(tomorrow)
      const endTime = new Date(tomorrow)
      endTime.setHours(endTime.getHours() + 2)
      
      meetingTimeRange.value = [
        formatDateTime(startTime),
        formatDateTime(endTime)
      ]
      recommendForm.startTime = meetingTimeRange.value[0]
      recommendForm.endTime = meetingTimeRange.value[1]
    })

    const formatDateTime = (date) => {
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      const seconds = String(date.getSeconds()).padStart(2, '0')
      return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
    }

    return {
      loading,
      hasSearched,
      recommendations,
      recommendForm,
      meetingTimeRange,
      getRecommendations,
      getQuickRecommendations,
      onTimeRangeChange,
      resetForm,
      selectRoom,
      viewRoomDetail,
      getCardClass,
      getProgressColor
    }
  }
}
</script>

<style scoped>
.recommendation-page {
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 32px;
}

.page-title {
  font-size: 32px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.page-title .el-icon {
  color: #6366F1;
}

.page-subtitle {
  font-size: 16px;
  color: #64748b;
  margin: 0;
}

.recommendation-form {
  margin-bottom: 32px;
}

.form-card {
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  color: #1e293b;
}

.recommend-form-content {
  padding: 8px 0;
}

.recommendation-results {
  margin-bottom: 32px;
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.results-title {
  font-size: 24px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.recommendation-cards {
  margin-top: 24px;
}

.recommendation-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: 2px solid transparent;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.recommendation-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.recommendation-card.rank-first {
  border-color: #FFD700;
  background: linear-gradient(135deg, #FFFBF0 0%, #FFFFFF 100%);
}

.recommendation-card.rank-second {
  border-color: #C0C0C0;
  background: linear-gradient(135deg, #F8F9FA 0%, #FFFFFF 100%);
}

.recommendation-card.rank-third {
  border-color: #CD7F32;
  background: linear-gradient(135deg, #FFF5F0 0%, #FFFFFF 100%);
}

.recommendation-rank {
  position: absolute;
  top: 16px;
  right: 16px;
  text-align: center;
}

.rank-number {
  display: inline-block;
  width: 32px;
  height: 32px;
  line-height: 32px;
  text-align: center;
  border-radius: 50%;
  font-weight: 700;
  font-size: 14px;
  color: white;
}

.rank-first .rank-number {
  background: linear-gradient(135deg, #FFD700, #FFA500);
}

.rank-second .rank-number {
  background: linear-gradient(135deg, #C0C0C0, #808080);
}

.rank-third .rank-number {
  background: linear-gradient(135deg, #CD7F32, #8B4513);
}

.rank-normal .rank-number {
  background: linear-gradient(135deg, #6366F1, #8b5cf6);
}

.rank-score {
  font-size: 12px;
  color: #64748b;
  margin-top: 4px;
}

.room-info {
  margin-bottom: 20px;
}

.room-name {
  font-size: 20px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 8px 0;
}

.room-location {
  font-size: 14px;
  color: #64748b;
  margin: 0 0 16px 0;
  display: flex;
  align-items: center;
  gap: 6px;
}

.room-details {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #64748b;
}

.detail-item .el-icon {
  font-size: 14px;
  color: #94a3b8;
}

.recommendation-reason {
  background: #f8fafc;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #475569;
}

.recommendation-reason .el-icon {
  color: #6366F1;
  flex-shrink: 0;
}

.match-details {
  margin-bottom: 20px;
}

.match-item {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.match-label {
  font-size: 13px;
  color: #64748b;
  width: 60px;
  flex-shrink: 0;
}

.match-score {
  font-size: 12px;
  color: #64748b;
  width: 35px;
  text-align: right;
}

.card-actions {
  display: flex;
  gap: 8px;
}

.empty-state, .initial-state {
  margin-top: 60px;
}

.welcome-card {
  border-radius: 20px;
  text-align: center;
  padding: 60px 40px;
}

.welcome-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
}

.welcome-content h2 {
  font-size: 28px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.welcome-content p {
  font-size: 16px;
  color: #64748b;
  margin: 0;
  max-width: 400px;
}

@media (max-width: 768px) {
  .recommendation-page {
    padding: 0 16px;
  }
  
  .page-title {
    font-size: 24px;
  }
  
  .recommendation-card {
    padding: 20px;
  }
  
  .card-header {
    flex-direction: column;
    gap: 16px;
    align-items: stretch;
  }
  
  .results-header {
    flex-direction: column;
    gap: 16px;
    align-items: stretch;
  }
}
</style>
