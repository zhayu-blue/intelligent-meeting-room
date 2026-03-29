<template>
  <div class="dashboard-monitor">
    <div class="monitor-header">
      <h2>系统实时监控看板</h2>
      <div class="header-controls">
        <el-button type="primary" @click="refreshData" :loading="loading">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
        <el-button type="success" @click="connectWebSocket" :disabled="connected">
          <el-icon><Connection /></el-icon>
          {{ connected ? '已连接' : '连接实时数据' }}
        </el-button>
      </div>
    </div>

    <!-- 系统总览统计 -->
    <div class="overview-cards">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="stat-card total">
            <div class="stat-content">
              <div class="stat-number">{{ statistics.totalRooms }}</div>
              <div class="stat-label">会议室总数</div>
            </div>
            <el-icon class="stat-icon"><OfficeBuilding /></el-icon>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card success">
            <div class="stat-content">
              <div class="stat-number">{{ statistics.todayReservations }}</div>
              <div class="stat-label">今日预约</div>
            </div>
            <el-icon class="stat-icon"><Calendar /></el-icon>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card active">
            <div class="stat-content">
              <div class="stat-number">{{ statistics.activeMeetings }}</div>
              <div class="stat-label">进行中会议</div>
            </div>
            <el-icon class="stat-icon"><VideoPlay /></el-icon>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card info">
            <div class="stat-content">
              <div class="stat-number">{{ statistics.onlineDevices }}</div>
              <div class="stat-label">在线设备</div>
            </div>
            <el-icon class="stat-icon"><Monitor /></el-icon>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 主要监控区域 -->
    <el-row :gutter="20" class="main-content">
      <el-col :span="16">
        <!-- 预约趋势图 -->
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>预约趋势分析</span>
              <el-radio-group v-model="chartType" size="small">
                <el-radio-button label="week">本周</el-radio-button>
                <el-radio-button label="month">本月</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="reservationChart" class="chart-container"></div>
        </el-card>

        <!-- 会议室使用率 -->
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>会议室使用率</span>
              <el-select v-model="selectedRoomId" size="small" style="width: 200px">
                <el-option label="所有会议室" value="" />
                <el-option 
                  v-for="room in rooms" 
                  :key="room.id" 
                  :label="room.roomName" 
                  :value="room.id"
                />
              </el-select>
            </div>
          </template>
          <div ref="usageChart" class="chart-container"></div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <!-- 实时动态 -->
        <el-card class="activity-card">
          <template #header>
            <div class="card-header">
              <span>实时动态</span>
              <el-tag :type="connected ? 'success' : 'danger'">
                {{ connected ? '实时' : '离线' }}
              </el-tag>
            </div>
          </template>
          <div class="activity-list">
            <div 
              v-for="activity in activities" 
              :key="activity.id" 
              class="activity-item"
            >
              <div class="activity-icon">
                <el-icon :color="getActivityColor(activity.type)">
                  <component :is="getActivityIcon(activity.type)" />
                </el-icon>
              </div>
              <div class="activity-content">
                <div class="activity-title">{{ activity.title }}</div>
                <div class="activity-time">{{ formatTime(activity.timestamp) }}</div>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 设备状态 -->
        <el-card class="device-status-card">
          <template #header>
            <span>设备状态总览</span>
          </template>
          <div class="device-summary">
            <div class="device-item">
              <div class="device-info">
                <span class="device-label">空调系统</span>
                <el-tag size="small" type="success">正常</el-tag>
              </div>
              <div class="device-value">26°C</div>
            </div>
            <div class="device-item">
              <div class="device-info">
                <span class="device-label">照明系统</span>
                <el-tag size="small" type="success">在线</el-tag>
              </div>
              <div class="device-value">85%</div>
            </div>
            <div class="device-item">
              <div class="device-info">
                <span class="device-label">投影设备</span>
                <el-tag size="small" type="warning">待机</el-tag>
              </div>
              <div class="device-value">3/5</div>
            </div>
            <div class="device-item">
              <div class="device-info">
                <span class="device-label">门禁系统</span>
                <el-tag size="small" type="success">正常</el-tag>
              </div>
              <div class="device-value">100%</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 通知消息 -->
    <div class="notifications" v-if="notifications.length > 0">
      <el-alert
        v-for="notification in notifications"
        :key="notification.timestamp"
        :title="notification.message"
        :type="notification.type"
        :closable="true"
        @close="removeNotification(notification.timestamp)"
        class="notification-item"
      />
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { Refresh, Connection, OfficeBuilding, Calendar, VideoPlay, Monitor, User, Setting } from '@element-plus/icons-vue'
import api from '../utils/api'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'

export default {
  name: 'DeviceMonitor',
  components: {
    Refresh,
    Connection,
    OfficeBuilding,
    Calendar,
    VideoPlay,
    Monitor,
    User,
    Setting
  },
  setup() {
    const loading = ref(false)
    const connected = ref(false)
    const chartType = ref('week')
    const selectedRoomId = ref('')
    const rooms = ref([])
    const activities = ref([])
    const statistics = reactive({
      totalRooms: 0,
      todayReservations: 0,
      activeMeetings: 0,
      onlineDevices: 0,
      roomUsage: {},
      deviceStats: {}
    })
    const notifications = ref([])

    let pollingTimer = null
    let reservationChart = null
    let usageChart = null

    // 加载统计数据
    const loadStatistics = async () => {
      try {
        const [roomsRes, reservationsRes] = await Promise.all([
          api.get('/room/list'),
          api.get('/reservation/all')
        ])
        
        if (roomsRes.code === 200) {
          rooms.value = roomsRes.data
          statistics.totalRooms = roomsRes.data.length
        }
        
        if (reservationsRes.code === 200) {
          const today = new Date().toDateString()
          const todayReservations = reservationsRes.data.filter(r => 
            new Date(r.startTime).toDateString() === today
          )
          const activeMeetings = reservationsRes.data.filter(r => 
            r.status === 2 && new Date(r.startTime) <= new Date() && new Date(r.endTime) >= new Date()
          )
          
          statistics.todayReservations = todayReservations.length
          statistics.activeMeetings = activeMeetings.length
        }
        
        // 模拟设备数据
        statistics.onlineDevices = Math.floor(Math.random() * 20) + 15
        
      } catch (error) {
        ElMessage.error('加载统计数据失败')
      }
    }

    // 生成模拟活动数据
    const generateActivities = () => {
      const activityTypes = ['reservation', 'meeting', 'device', 'user']
      const titles = [
        '用户张三预约了会议室A',
        '会议室B的会议已开始',
        '空调系统温度调整',
        '用户李四完成了签到',
        '投影设备已开启',
        '会议室C的会议结束'
      ]
      
      activities.value = Array.from({length: 8}, (_, i) => ({
        id: i + 1,
        type: activityTypes[Math.floor(Math.random() * activityTypes.length)],
        title: titles[Math.floor(Math.random() * titles.length)],
        timestamp: Date.now() - Math.random() * 3600000 // 最近1小时内
      }))
    }

    // 刷新数据
    const refreshData = async () => {
      loading.value = true
      try {
        await Promise.all([loadStatistics(), generateActivities()])
        await nextTick()
        updateCharts()
      } finally {
        loading.value = false
      }
    }

    // 连接实时数据（改为轮询）
    const connectWebSocket = () => {
      connected.value = true
      ElMessage.success('已启用实时监控（轮询模式）')
      startPolling()
    }

    // 断开连接
    const disconnectWebSocket = () => {
      connected.value = false
      if (pollingTimer) {
        clearInterval(pollingTimer)
        pollingTimer = null
      }
    }

    // 启动轮询
    const startPolling = () => {
      if (pollingTimer) {
        clearInterval(pollingTimer)
      }
      
      pollingTimer = setInterval(async () => {
        if (connected.value) {
          try {
            await loadStatistics()
            generateActivities()
            updateCharts()
            addNotification('数据已更新', 'success')
          } catch (error) {
            console.error('轮询失败:', error)
          }
        }
      }, 5000) // 每5秒轮询一次
    }

    // 获取活动图标
    const getActivityIcon = (type) => {
      const iconMap = {
        reservation: Calendar,
        meeting: VideoPlay,
        device: Monitor,
        user: User
      }
      return iconMap[type] || Setting
    }

    // 获取活动颜色
    const getActivityColor = (type) => {
      const colorMap = {
        reservation: '#67C23A',
        meeting: '#E6A23C',
        device: '#409EFF',
        user: '#F56C6C'
      }
      return colorMap[type] || '#909399'
    }

    // 格式化时间
    const formatTime = (timestamp) => {
      const date = new Date(timestamp)
      const now = new Date()
      const diff = now - date
      
      if (diff < 60000) return '刚刚'
      if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
      if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
      return date.toLocaleDateString()
    }

    // 初始化图表
    const initCharts = () => {
      nextTick(() => {
        const reservationChartEl = document.querySelector('[ref="reservationChart"]')
        if (reservationChartEl) {
          reservationChart = echarts.init(reservationChartEl)
        }

        const usageChartEl = document.querySelector('[ref="usageChart"]')
        if (usageChartEl) {
          usageChart = echarts.init(usageChartEl)
        }

        updateCharts()
      })
    }

    // 更新图表
    const updateCharts = () => {
      if (!reservationChart || !usageChart) return

      // 更新预约趋势图
      const reservationOption = {
        title: {
          text: '预约趋势',
          left: 'center'
        },
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ['预约数', '完成数'],
          top: 30
        },
        xAxis: {
          type: 'category',
          data: chartType.value === 'week' 
            ? ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
            : Array.from({length: 30}, (_, i) => `${i + 1}日`)
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '预约数',
            type: 'line',
            data: Array.from({length: chartType.value === 'week' ? 7 : 30}, () => 
              Math.floor(Math.random() * 20) + 5
            ),
            smooth: true,
            itemStyle: { color: '#409EFF' }
          },
          {
            name: '完成数',
            type: 'line',
            data: Array.from({length: chartType.value === 'week' ? 7 : 30}, () => 
              Math.floor(Math.random() * 15) + 3
            ),
            smooth: true,
            itemStyle: { color: '#67C23A' }
          }
        ]
      }

      reservationChart.setOption(reservationOption)

      // 更新使用率图
      const usageOption = {
        title: {
          text: '会议室使用率',
          left: 'center'
        },
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c}% ({d}%)'
        },
        series: [{
          name: '使用率',
          type: 'pie',
          radius: ['40%', '70%'],
          data: [
            { value: 35, name: '会议室A', itemStyle: { color: '#5470C6' } },
            { value: 25, name: '会议室B', itemStyle: { color: '#91CC75' } },
            { value: 20, name: '会议室C', itemStyle: { color: '#FAC858' } },
            { value: 15, name: '小会议室', itemStyle: { color: '#EE6666' } },
            { value: 5, name: '大会议室', itemStyle: { color: '#73C0DE' } }
          ],
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }]
      }

      usageChart.setOption(usageOption)
    }

    // 添加通知
    const addNotification = (message, type = 'info') => {
      notifications.value.unshift({
        message,
        type,
        timestamp: Date.now()
      })
      if (notifications.value.length > 5) {
        notifications.value = notifications.value.slice(0, 5)
      }
    }

    // 移除通知
    const removeNotification = (timestamp) => {
      const index = notifications.value.findIndex(n => n.timestamp === timestamp)
      if (index !== -1) {
        notifications.value.splice(index, 1)
      }
    }

    onMounted(() => {
      refreshData()
      initCharts()
      
      // 监听图表类型变化
      const unwatchChartType = () => {
        updateCharts()
      }
      
      // 窗口大小变化时重新调整图表
      const handleResize = () => {
        reservationChart?.resize()
        usageChart?.resize()
      }
      
      window.addEventListener('resize', handleResize)
      
      onUnmounted(() => {
        disconnectWebSocket()
        reservationChart?.dispose()
        usageChart?.dispose()
        window.removeEventListener('resize', handleResize)
      })
    })

    return {
      loading,
      connected,
      chartType,
      selectedRoomId,
      rooms,
      activities,
      statistics,
      notifications,
      refreshData,
      connectWebSocket,
      removeNotification,
      getActivityIcon,
      getActivityColor,
      formatTime
    }
  }
}
</script>

<style scoped>
.dashboard-monitor {
  padding: 0;
  background: transparent;
  min-height: 100vh;
}

.monitor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  padding: 24px 32px;
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.monitor-header h2 {
  margin: 0;
  color: #1e293b;
  font-size: 28px;
  font-weight: 700;
  background: linear-gradient(135deg, #6366F1 0%, #8b5cf6 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-controls {
  display: flex;
  gap: 12px;
}

.overview-cards {
  margin-bottom: 32px;
}

.stat-card {
  text-align: center;
  position: relative;
  overflow: hidden;
  border-radius: 16px;
  border: none;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  height: 140px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
}

.stat-card.total {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  color: white;
}

.stat-card.success {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
}

.stat-card.active {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  color: white;
}

.stat-card.info {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
  color: white;
}

.stat-content {
  position: relative;
  z-index: 2;
}

.stat-number {
  font-size: 36px;
  font-weight: 700;
  line-height: 1;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  font-weight: 500;
  opacity: 0.9;
}

.stat-icon {
  position: absolute;
  right: 20px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 48px;
  opacity: 0.2;
  color: white;
}

.main-content {
  margin-bottom: 32px;
}

.chart-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  margin-bottom: 24px;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.chart-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(226, 232, 240, 0.5);
}

.card-header span {
  font-weight: 600;
  color: #1e293b;
  font-size: 16px;
}

.chart-container {
  height: 320px;
  padding: 24px;
}

.activity-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  height: 420px;
  margin-bottom: 24px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.activity-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.activity-list {
  height: 340px;
  overflow-y: auto;
  padding: 16px 24px 24px;
}

.activity-item {
  display: flex;
  align-items: center;
  padding: 16px;
  border-radius: 12px;
  margin-bottom: 8px;
  transition: all 0.2s;
  background: #f8fafc;
  border: 1px solid transparent;
}

.activity-item:hover {
  background: #f1f5f9;
  border-color: #e2e8f0;
  transform: translateX(4px);
}

.activity-icon {
  margin-right: 16px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.activity-content {
  flex: 1;
}

.activity-title {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 4px;
}

.activity-time {
  font-size: 12px;
  color: #64748b;
}

.device-status-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  height: 320px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.device-status-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.device-summary {
  height: 240px;
  padding: 24px;
}

.device-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-radius: 12px;
  margin-bottom: 12px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  transition: all 0.2s;
}

.device-item:hover {
  background: #f1f5f9;
  border-color: #cbd5e1;
  transform: translateX(4px);
}

.device-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.device-label {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
}

.device-value {
  font-size: 18px;
  font-weight: 700;
  color: #6366F1;
}

.notifications {
  position: fixed;
  top: 20px;
  right: 20px;
  z-index: 1000;
  max-width: 400px;
}

.notification-item {
  margin-bottom: 12px;
  border-radius: 12px;
  backdrop-filter: blur(10px);
}

/* 滚动条样式 */
.activity-list::-webkit-scrollbar {
  width: 6px;
}

.activity-list::-webkit-scrollbar-track {
  background: #f1f5f9;
  border-radius: 3px;
}

.activity-list::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 3px;
}

.activity-list::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .chart-container {
    height: 280px;
  }
  
  .activity-card {
    height: 380px;
  }
  
  .activity-list {
    height: 300px;
  }
  
  .device-status-card {
    height: 280px;
  }
  
  .device-summary {
    height: 200px;
  }
}

@media (max-width: 768px) {
  .dashboard-monitor {
    padding: 0 16px;
  }
  
  .monitor-header {
    flex-direction: column;
    gap: 16px;
    padding: 20px;
  }
  
  .monitor-header h2 {
    font-size: 24px;
  }
  
  .stat-card {
    height: 120px;
  }
  
  .stat-number {
    font-size: 28px;
  }
  
  .chart-container {
    height: 240px;
    padding: 16px;
  }
  
  .card-header {
    padding: 16px;
  }
  
  .activity-card {
    height: 340px;
  }
  
  .activity-list {
    height: 260px;
    padding: 12px 16px 16px;
  }
  
  .device-status-card {
    height: 260px;
  }
  
  .device-summary {
    height: 180px;
    padding: 16px;
  }
  
  .device-item {
    padding: 12px;
  }
  
  .activity-item {
    padding: 12px;
  }
}
</style>
