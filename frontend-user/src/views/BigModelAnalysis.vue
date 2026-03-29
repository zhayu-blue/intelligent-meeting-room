<template>
  <div class="big-model-analysis">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>🤖 AI 智能数据分析</h2>
      <el-button type="primary" @click="refreshAllData" :loading="loading">
        <el-icon><Refresh /></el-icon>
        刷新数据
      </el-button>
    </div>

    <!-- AI 分析状态 -->
    <el-alert
      v-if="bigModelStatus.enabled"
      title="AI 大模型已启用"
      type="success"
      :closable="false"
      show-icon
      class="status-alert"
    >
      <template #default>
        <span>当前使用模型：{{ bigModelStatus.model }} | API 状态：{{ bigModelStatus.apiAvailable ? '可用' : '不可用' }}</span>
      </template>
    </el-alert>
    <el-alert
      v-else
      title="AI 大模型未启用"
      type="warning"
      :closable="false"
      show-icon
      class="status-alert"
    >
      <template #default>
        <span>当前显示为模拟数据。如需启用 AI 分析，请在配置文件中设置 bigmodel.enabled=true</span>
      </template>
    </el-alert>

    <!-- 核心分析卡片 -->
    <el-row :gutter="20" class="analysis-cards">
      <!-- 用户行为分析 -->
      <el-col :span="8">
        <el-card class="analysis-card">
          <template #header>
            <div class="card-header">
              <el-icon size="20" color="#409EFF"><DataLine /></el-icon>
              <span>用户行为分析</span>
            </div>
          </template>
          <div v-if="userBehaviorAnalysis" class="analysis-content">
            <div class="analysis-item">
              <div class="label">偏好容量</div>
              <div class="value">{{ userBehaviorAnalysis.preferences?.capacity || '-' }}</div>
            </div>
            <div class="analysis-item">
              <div class="label">偏好位置</div>
              <div class="value">{{ userBehaviorAnalysis.preferences?.location || '-' }}</div>
            </div>
            <div class="analysis-item">
              <div class="label">活跃时段</div>
              <div class="value">{{ userBehaviorAnalysis.patterns?.timePattern || '-' }}</div>
            </div>
            <div class="analysis-item">
              <div class="label">活跃度</div>
              <el-tag :type="getActivityLevelType(userBehaviorAnalysis.characteristics?.activityLevel)">
                {{ userBehaviorAnalysis.characteristics?.activityLevel || '-' }}
              </el-tag>
            </div>
            <el-divider />
            <div class="suggestions">
              <div class="label">💡 优化建议</div>
              <ul v-if="userBehaviorAnalysis.suggestions">
                <li v-for="(suggestion, index) in userBehaviorAnalysis.suggestions" :key="index">
                  {{ suggestion }}
                </li>
              </ul>
            </div>
          </div>
          <div v-else class="empty-data">暂无分析数据</div>
        </el-card>
      </el-col>

      <!-- 会议室使用分析 -->
      <el-col :span="8">
        <el-card class="analysis-card">
          <template #header>
            <div class="card-header">
              <el-icon size="20" color="#67C23A"><OfficeBuilding /></el-icon>
              <span>会议室使用分析</span>
            </div>
          </template>
          <div v-if="roomUsageAnalysis" class="analysis-content">
            <div class="analysis-item">
              <div class="label">高峰时段</div>
              <div class="value highlight">{{ roomUsageAnalysis.peakHours?.join('、') || '-' }}</div>
            </div>
            <div class="analysis-item">
              <div class="label">高效会议室</div>
              <div class="value success">{{ roomUsageAnalysis.efficientRooms?.join('、') || '-' }}</div>
            </div>
            <div class="analysis-item">
              <div class="label">低效会议室</div>
              <div class="value warning">{{ roomUsageAnalysis.inefficientRooms?.join('、') || '-' }}</div>
            </div>
            <el-divider />
            <div class="suggestions">
              <div class="label">⚙️ 优化建议</div>
              <ul v-if="roomUsageAnalysis.optimizationSuggestions">
                <li v-for="(suggestion, index) in roomUsageAnalysis.optimizationSuggestions" :key="index">
                  {{ suggestion }}
                </li>
              </ul>
            </div>
          </div>
          <div v-else class="empty-data">暂无分析数据</div>
        </el-card>
      </el-col>

      <!-- 需求预测 -->
      <el-col :span="8">
        <el-card class="analysis-card">
          <template #header>
            <div class="card-header">
              <el-icon size="20" color="#E6A23C"><TrendCharts /></el-icon>
              <span>需求预测</span>
            </div>
          </template>
          <div v-if="demandPrediction" class="analysis-content">
            <!-- 预测趋势图 -->
            <div class="prediction-chart">
              <div ref="demandChart" class="chart-container-small"></div>
            </div>
            
            <div class="analysis-item">
              <div class="label">下周趋势</div>
              <div class="value trend">{{ demandPrediction.nextWeekTrend || '-' }}</div>
            </div>
            <div class="analysis-item">
              <div class="label">高峰日期</div>
              <div class="value">{{ demandPrediction.peakDays?.join('、') || '-' }}</div>
            </div>
            <div class="analysis-item">
              <div class="label">预测准确率</div>
              <el-progress :percentage="85" :show-text="true" format="%">
                <template #default="{ percentage }">
                  <span class="percentage-value">{{ percentage }}%</span>
                </template>
              </el-progress>
            </div>
            <el-divider />
            <div class="suggestions">
              <div class="label">📋 资源配置建议</div>
              <ul v-if="demandPrediction.resourceRecommendations">
                <li v-for="(rec, index) in demandPrediction.resourceRecommendations" :key="index">
                  {{ rec }}
                </li>
              </ul>
            </div>
          </div>
          <div v-else class="empty-data">暂无预测数据</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- AI 生成完整报告 -->
    <el-row :gutter="20" class="report-row">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="report-header">
              <span>📄 AI 分析报告</span>
              <el-button type="primary" size="small" @click="generateFullReport" :loading="generatingReport">
                <el-icon><Document /></el-icon>
                生成完整报告
              </el-button>
            </div>
          </template>
          <div v-if="fullReport" class="report-content">
            <el-descriptions title="用户行为分析" :column="2" border>
              <el-descriptions-item label="偏好容量">
                {{ fullReport.userBehaviorAnalysis?.preferences?.capacity }}
              </el-descriptions-item>
              <el-descriptions-item label="偏好位置">
                {{ fullReport.userBehaviorAnalysis?.preferences?.location }}
              </el-descriptions-item>
              <el-descriptions-item label="时间规律" :span="2">
                {{ fullReport.userBehaviorAnalysis?.patterns?.timePattern }}
              </el-descriptions-item>
              <el-descriptions-item label="活跃度" :span="2">
                <el-tag :type="getActivityLevelType(fullReport.userBehaviorAnalysis?.characteristics?.activityLevel)">
                  {{ fullReport.userBehaviorAnalysis?.characteristics?.activityLevel }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>

            <el-divider />

            <el-descriptions title="会议室使用分析" :column="2" border>
              <el-descriptions-item label="高峰时段" :span="2">
                {{ fullReport.roomUsageAnalysis?.peakHours?.join('、') }}
              </el-descriptions-item>
              <el-descriptions-item label="高效会议室" :span="2">
                {{ fullReport.roomUsageAnalysis?.efficientRooms?.join('、') }}
              </el-descriptions-item>
              <el-descriptions-item label="低效会议室" :span="2">
                {{ fullReport.roomUsageAnalysis?.inefficientRooms?.join('、') }}
              </el-descriptions-item>
            </el-descriptions>

            <el-divider />

            <el-descriptions title="需求预测" :column="2" border>
              <el-descriptions-item label="趋势">
                {{ fullReport.demandPrediction?.nextWeekTrend }}
              </el-descriptions-item>
              <el-descriptions-item label="高峰日">
                {{ fullReport.demandPrediction?.peakDays?.join('、') }}
              </el-descriptions-item>
            </el-descriptions>
          </div>
          <div v-else class="empty-report">
            <el-empty description="点击&quot;生成完整报告&quot;按钮获取 AI 分析报告" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import api from '../utils/api'

export default {
  name: 'BigModelAnalysis',
  setup() {
    const loading = ref(false)
    const generatingReport = ref(false)
    const behaviorDays = ref(7)
    const usageDays = ref(30)

    // 图表实例
    let demandChart = null

    // 大模型状态
    const bigModelStatus = reactive({
      enabled: false,
      apiAvailable: false,
      model: ''
    })

    // 分析数据
    const userBehaviorAnalysis = ref(null)
    const roomUsageAnalysis = ref(null)
    const demandPrediction = ref(null)
    const fullReport = ref(null)

    // 获取大模型状态
    const loadBigModelStatus = async () => {
      try {
        const res = await api.get('/bigmodel/status')
        console.log('大模型状态:', res)
        if (res && res.code === 200) {
          bigModelStatus.enabled = res.data.enabled
          bigModelStatus.apiAvailable = res.data.apiAvailable
          bigModelStatus.model = res.data.model
        }
      } catch (error) {
        console.error('加载大模型状态失败:', error)
      }
    }

    // 加载用户行为分析
    const loadUserBehaviorAnalysis = async () => {
      try {
        const res = await api.post('/bigmodel/analyze/user-behavior', {
          userId: 1,
          limit: behaviorDays.value * 10
        })
        console.log('用户行为分析响应:', res)
        if (res && res.code === 200) {
          userBehaviorAnalysis.value = res.data
          console.log('用户行为分析数据:', res.data)
        } else {
          console.warn('用户行为分析返回数据为空')
        }
      } catch (error) {
        console.error('用户行为分析失败:', error)
        ElMessage.error('用户行为分析加载失败')
      }
    }

    // 加载会议室使用分析
    const loadRoomUsageAnalysis = async () => {
      try {
        const res = await api.post('/bigmodel/analyze/room-usage', {
          days: usageDays.value
        })
        console.log('会议室使用分析响应:', res)
        if (res && res.code === 200) {
          roomUsageAnalysis.value = res.data
          console.log('会议室使用分析数据:', res.data)
        } else {
          console.warn('会议室使用分析返回数据为空')
        }
      } catch (error) {
        console.error('会议室使用分析失败:', error)
        ElMessage.error('会议室使用分析加载失败')
      }
    }

    // 加载需求预测
    const loadDemandPrediction = async () => {
      try {
        const res = await api.post('/bigmodel/predict/demand', {
          days: 14
        })
        console.log('需求预测响应:', res)
        if (res && res.code === 200) {
          demandPrediction.value = res.data
          console.log('需求预测数据:', res.data)
        } else {
          console.warn('需求预测返回数据为空')
        }
      } catch (error) {
        console.error('需求预测失败:', error)
        ElMessage.error('需求预测加载失败')
      }
    }

    // 生成完整报告
    const generateFullReport = async () => {
      generatingReport.value = true
      ElMessage.info('正在生成报告，请稍候...')
      try {
        console.log('开始调用报告接口...')
        const res = await api.get('/bigmodel/report/dashboard')
        console.log('完整报告响应:', res)
        
        if (res && res.code === 200) {
          fullReport.value = res.data
          console.log('报告数据已加载:', fullReport.value)
          ElMessage.success('报告生成成功')
        } else {
          console.error('报告数据为空或状态码不正确')
          ElMessage.warning('报告数据为空')
        }
      } catch (error) {
        console.error('生成报告失败:', error)
        console.error('错误详情:', error.response?.data)
        ElMessage.error('报告生成失败：' + (error.response?.data?.message || error.message))
      } finally {
        generatingReport.value = false
      }
    }

    // 刷新所有数据
    const refreshAllData = async () => {
      loading.value = true
      try {
        await Promise.all([
          loadUserBehaviorAnalysis(),
          loadRoomUsageAnalysis(),
          loadDemandPrediction()
        ])
        ElMessage.success('数据刷新成功')
      } catch (error) {
        ElMessage.error('数据刷新失败')
      } finally {
        loading.value = false
      }
    }

    // 获取活跃度标签类型
    const getActivityLevelType = (level) => {
      if (!level) return 'info'
      if (level.includes('高')) return 'success'
      if (level.includes('中')) return 'warning'
      return 'info'
    }

    // 初始化图表
    const initCharts = () => {
      nextTick(() => {
        const demandChartEl = document.querySelector('[ref="demandChart"]')
        if (demandChartEl) {
          demandChart = echarts.init(demandChartEl)
          updateDemandChart()
        }
      })
    }

    // 更新需求预测图表
    const updateDemandChart = () => {
      if (!demandChart) return

      // 模拟7天的预测数据
      const dates = []
      const predictedData = []
      const actualData = []
      
      for (let i = 0; i < 7; i++) {
        const date = new Date()
        date.setDate(date.getDate() + i)
        dates.push(date.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' }))
        
        // 模拟预测数据
        predictedData.push(Math.floor(Math.random() * 20) + 15)
        
        // 模拟历史数据（前3天）
        if (i < 3) {
          actualData.push(Math.floor(Math.random() * 20) + 10)
        } else {
          actualData.push(null)
        }
      }

      const option = {
        title: {
          text: '7天需求预测',
          left: 'center',
          textStyle: {
            fontSize: 14,
            fontWeight: 'normal'
          }
        },
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'cross'
          }
        },
        legend: {
          data: ['实际需求', '预测需求'],
          bottom: 0
        },
        xAxis: {
          type: 'category',
          data: dates,
          axisLabel: {
            fontSize: 11
          }
        },
        yAxis: {
          type: 'value',
          name: '会议室数量',
          axisLabel: {
            fontSize: 11
          }
        },
        series: [
          {
            name: '实际需求',
            type: 'line',
            data: actualData,
            itemStyle: {
              color: '#409EFF'
            },
            lineStyle: {
              type: 'solid'
            }
          },
          {
            name: '预测需求',
            type: 'line',
            data: predictedData,
            itemStyle: {
              color: '#67C23A'
            },
            lineStyle: {
              type: 'dashed'
            }
          }
        ],
        grid: {
          left: '10%',
          right: '10%',
          bottom: '15%',
          top: '20%'
        }
      }

      demandChart.setOption(option)
    }

    onMounted(async () => {
      await loadBigModelStatus()
      await refreshAllData()
      await nextTick()
      initCharts()
    })

    return {
      loading,
      generatingReport,
      behaviorDays,
      usageDays,
      bigModelStatus,
      userBehaviorAnalysis,
      roomUsageAnalysis,
      demandPrediction,
      fullReport,
      refreshAllData,
      loadUserBehaviorAnalysis,
      loadRoomUsageAnalysis,
      generateFullReport,
      getActivityLevelType
    }
  }
}
</script>

<style scoped>
.big-model-analysis {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  color: #333;
}

.status-alert {
  margin-bottom: 20px;
}

.analysis-cards {
  margin-bottom: 20px;
}

.analysis-card {
  height: 100%;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.analysis-content {
  padding: 10px 0;
}

.analysis-item {
  margin-bottom: 15px;
}

.analysis-item .label {
  font-size: 13px;
  color: #666;
  margin-bottom: 5px;
}

.analysis-item .value {
  font-size: 16px;
  color: #333;
  font-weight: 500;
}

.analysis-item .value.highlight {
  color: #E6A23C;
}

.analysis-item .value.success {
  color: #67C23A;
}

.analysis-item .value.warning {
  color: #E6A23C;
}

.analysis-item .value.trend {
  color: #409EFF;
}

.suggestions {
  margin-top: 15px;
}

.suggestions .label {
  font-size: 14px;
  color: #333;
  font-weight: 500;
  margin-bottom: 8px;
}

.suggestions ul {
  margin: 0;
  padding-left: 20px;
}

.suggestions li {
  font-size: 13px;
  color: #666;
  line-height: 1.8;
}

.empty-data {
  text-align: center;
  padding: 40px 0;
  color: #999;
}

.prediction-chart {
  margin-bottom: 20px;
}

.chart-container-small {
  height: 200px;
  width: 100%;
}

.percentage-value {
  font-size: 12px;
  font-weight: 500;
}

.report-row {
  margin-top: 20px;
}

.report-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.report-content {
  padding: 10px 0;
}

.empty-report {
  padding: 40px 0;
}

:deep(.el-descriptions__title) {
  font-size: 16px;
  margin-bottom: 15px;
}

:deep(.el-descriptions__label) {
  width: 120px;
}
</style>
