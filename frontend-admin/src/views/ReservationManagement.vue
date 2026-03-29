<template>
  <div class="reservation-management">
    <h2>预约管理</h2>

    <el-table :data="reservations" style="width: 100%">
      <el-table-column prop="title" label="会议主题" />
      <el-table-column prop="roomName" label="会议室" />
      <el-table-column prop="userName" label="预约人" />
      <el-table-column prop="startTime" label="开始时间">
        <template #default="scope">
          {{ formatDateTime(scope.row.startTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="endTime" label="结束时间">
        <template #default="scope">
          {{ formatDateTime(scope.row.endTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="attendeeCount" label="参会人数" />
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="签到情况">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 1" type="info">
            <span v-if="checkInStats[scope.row.id]">
              {{ checkInStats[scope.row.id].checkedIn }}/{{ checkInStats[scope.row.id].total }}
            </span>
            <span v-else>-/-</span>
          </el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作">
        <template #default="scope">
          <el-button
              v-if="scope.row.status === 0"
              type="success"
              size="small"
              @click="auditReservation(scope.row, 1)"
          >
            通过
          </el-button>
          <el-button
              v-if="scope.row.status === 0"
              type="danger"
              size="small"
              @click="auditReservation(scope.row, 2)"
          >
            拒绝
          </el-button>
          <el-button
              v-if="scope.row.status === 1"
              type="primary"
              size="small"
              @click="viewCheckInStats(scope.row)"
          >
            签到统计
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 签到统计对话框 -->
    <el-dialog v-model="statsDialogVisible" title="签到统计" width="800px">
      <div v-loading="statsLoading" class="stats-content">
        <el-descriptions :column="2" border style="margin-bottom: 20px">
          <el-descriptions-item label="会议主题">
            {{ currentReservation?.title }}
          </el-descriptions-item>
          <el-descriptions-item label="会议室">
            {{ currentReservation?.roomName }}
          </el-descriptions-item>
          <el-descriptions-item label="总人数">
            {{ statsData.total }}
          </el-descriptions-item>
          <el-descriptions-item label="已签到">
            <el-tag type="success">{{ statsData.checkedIn }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="未签到">
            <el-tag type="warning">{{ statsData.notCheckedIn }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="签到率">
            {{ statsData.total > 0 ? ((statsData.checkedIn / statsData.total) * 100).toFixed(1) + '%' : '0%' }}
          </el-descriptions-item>
        </el-descriptions>
        
        <el-divider>签到明细</el-divider>
        
        <el-table :data="attendeeList" style="width: 100%" border>
          <el-table-column prop="name" label="姓名" width="100" />
          <el-table-column prop="phone" label="手机号" width="120" />
          <el-table-column prop="email" label="邮箱" />
          <el-table-column label="签到状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.status === 1 ? 'success' : 'warning'">
                {{ scope.row.status === 1 ? '已签到' : '未签到' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="签到时间" width="180">
            <template #default="scope">
              {{ scope.row.signTime ? formatDateTime(scope.row.signTime) : '-' }}
            </template>
          </el-table-column>
        </el-table>
      </div>
      <template #footer>
        <el-button @click="statsDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import api from '../utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'ReservationManagement',
  setup() {
    const reservations = ref([])
    const checkInStats = ref({})
    const statsDialogVisible = ref(false)
    const statsLoading = ref(false)
    const currentReservation = ref(null)
    const statsData = ref({
      total: 0,
      checkedIn: 0,
      notCheckedIn: 0
    })
    const attendeeList = ref([])

    const getStatusType = (status) => {
      const typeMap = {
        0: 'warning',
        1: 'success',
        2: 'danger',
        3: 'info'
      }
      return typeMap[status] || 'info'
    }

    const getStatusText = (status) => {
      const textMap = {
        0: '待审核',
        1: '已通过',
        2: '已拒绝',
        3: '已取消'
      }
      return textMap[status] || '未知'
    }

    const formatDateTime = (dateTime) => {
      return new Date(dateTime).toLocaleString('zh-CN')
    }

    const loadReservations = async () => {
      try {
        const response = await api.get('/reservation/all')

        if (response.code === 200) {
          reservations.value = response.data

          // 加载所有已通过预约的签到统计
          for (const reservation of response.data) {
            if (reservation.status === 1) {
              try {
                const statsResponse = await api.get(`/qr/statistics/${reservation.id}`)
                if (statsResponse.code === 200) {
                  checkInStats.value[reservation.id] = statsResponse.data
                }
              } catch (error) {
                console.error(`加载预约${reservation.id}签到统计失败:`, error)
              }
            }
          }
        } else {
          ElMessage.error(response.message || '加载预约列表失败')
        }
      } catch (error) {
        console.error('加载预约列表错误:', error)
        ElMessage.error(error.message || '加载预约列表失败')
      }
    }

    const auditReservation = (reservation, status) => {
      const action = status === 1 ? '通过' : '拒绝'
      ElMessageBox.confirm(
        `确定要${action}这个预约吗？`,
        '审核确认',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: status === 1 ? 'success' : 'warning'
        }
      ).then(async () => {
        try {
          const response = await api.post('/reservation/audit', {
            id: reservation.id,
            status: status,
            remark: status === 1 ? '审核通过' : '审核拒绝'
          })

          if (response.code === 200) {
            ElMessage.success(`预约已${action}`)
            loadReservations()
          } else {
            ElMessage.error(response.message || '审核失败')
          }
        } catch (error) {
          console.error('审核错误:', error)
          ElMessage.error('审核失败')
        }
      }).catch(() => {
        // 用户取消
      })
    }

    const viewCheckInStats = async (reservation) => {
      currentReservation.value = reservation
      statsDialogVisible.value = true
      statsLoading.value = true

      try {
        // 获取签到统计
        const statsResponse = await api.get(`/qr/attendee-stats/${reservation.id}`)
        
        if (statsResponse.code === 200) {
          const stats = statsResponse.data
          statsData.value = {
            total: stats.total,
            checkedIn: stats.checkedIn,
            notCheckedIn: stats.notCheckedIn
          }
          attendeeList.value = stats.attendees || []
        } else {
          ElMessage.error('加载签到统计失败')
        }
      } catch (error) {
        console.error('加载签到统计错误:', error)
        ElMessage.error('加载签到统计失败')
      } finally {
        statsLoading.value = false
      }
    }

    onMounted(() => {
      loadReservations()
    })

    return {
      reservations,
      checkInStats,
      statsDialogVisible,
      statsLoading,
      currentReservation,
      statsData,
      attendeeList,
      getStatusType,
      getStatusText,
      formatDateTime,
      auditReservation,
      viewCheckInStats
    }
  }
}
</script>

<style scoped>
.reservation-management h2 {
  margin-bottom: 20px;
  color: #333;
}

.stats-content {
  min-height: 200px;
}
</style>
