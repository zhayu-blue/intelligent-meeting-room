<template>
  <div class="my-reservations">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的预约</span>
          <el-tag type="info">共 {{ reservations.length }} 条</el-tag>
        </div>
      </template>
      
      <el-table :data="reservations" style="width: 100%">
        <el-table-column prop="title" label="会议主题" />
        <el-table-column prop="roomName" label="会议室" />
        <el-table-column prop="startTime" label="开始时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="attendeeCount" label="参会人数" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button
              v-if="scope.row.status === 1"
              type="primary"
              size="small"
              @click="showQrCode(scope.row)"
            >
              签到码
            </el-button>
            <el-button
              v-if="scope.row.status === 3"
              type="success"
              size="small"
              @click="rebook(scope.row)"
            >
              重新预约
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 二维码对话框 -->
    <el-dialog v-model="qrDialogVisible" title="签到二维码" width="400px">
      <div v-loading="qrLoading" class="qr-content">
        <div v-if="qrInfo && !qrInfo.isExpired && !qrInfo.isCheckedIn">
          <el-alert 
            title="请向会议主持人出示此二维码进行签到" 
            type="success" 
            :closable="false"
          />
          <div class="qr-code-display">
            <qrcode-vue :value="qrCodeUrl" :size="200" level="H" />
            <p class="qr-token">{{ currentReservation?.qrToken }}</p>
          </div>
        </div>
        <div v-else-if="qrInfo?.isExpired">
          <el-result icon="error" title="二维码已过期" sub-title="请联系管理员重新生成">
            <template #extra>
              <el-button type="primary" @click="regenerateQr">重新生成</el-button>
            </template>
          </el-result>
        </div>
        <div v-else-if="qrInfo?.isCheckedIn">
          <el-result icon="success" title="已完成签到" sub-title="该预约已成功签到" />
        </div>
      </div>
      <template #footer>
        <el-button @click="qrDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import api from '../utils/api'
import { ElMessage } from 'element-plus'
import QrcodeVue from 'qrcode.vue'

export default {
  name: 'MyReservations',
  components: {
    QrcodeVue
  },
  setup() {
    const router = useRouter()
    const userStore = useUserStore()
    const reservations = ref([])
    const qrDialogVisible = ref(false)
    const qrLoading = ref(false)
    const currentReservation = ref(null)
    const qrInfo = ref(null)

    const qrCodeUrl = computed(() => {
      if (!currentReservation.value?.qrToken) return ''
      const baseUrl = window.location.origin
      return `${baseUrl}/sign-checkin?token=${currentReservation.value.qrToken}`
    })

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
        const response = await api.get('/reservation/my', {
          params: { userId: userStore.user.id }
        })
        if (response.code === 200) {
          reservations.value = response.data
        }
      } catch (error) {
        ElMessage.error('加载预约列表失败')
      }
    }

    const showQrCode = async (reservation) => {
      currentReservation.value = reservation
      qrDialogVisible.value = true
      qrLoading.value = true

      try {
        const response = await api.get(`/qr/token/${reservation.id}`)
        if (response.code === 200) {
          qrInfo.value = response.data
          currentReservation.value.qrToken = response.data.token
        } else {
          ElMessage.error(response.message || '获取二维码失败')
        }
      } catch (error) {
        ElMessage.error('获取二维码失败')
      } finally {
        qrLoading.value = false
      }
    }

    const regenerateQr = async () => {
      if (!currentReservation.value) return
      try {
        const response = await api.post(`/qr/regenerate/${currentReservation.value.id}`)
        if (response.code === 200) {
          qrInfo.value = response.data
          currentReservation.value.qrToken = response.data.token
          ElMessage.success('二维码已重新生成')
        } else {
          ElMessage.error(response.message || '重新生成失败')
        }
      } catch (error) {
        ElMessage.error('重新生成失败')
      }
    }

    const rebook = (reservation) => {
      router.push({
        path: '/create-reservation',
        query: {
          roomId: reservation.roomId,
          title: reservation.title,
          description: reservation.description
        }
      })
    }

    onMounted(() => {
      loadReservations()
    })

    return {
      reservations,
      qrDialogVisible,
      qrLoading,
      currentReservation,
      qrInfo,
      qrCodeUrl,
      getStatusType,
      getStatusText,
      formatDateTime,
      showQrCode,
      regenerateQr,
      rebook
    }
  }
}
</script>

<style scoped>
.my-reservations {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

:deep(.el-card__header) {
  background: #f5f7fa;
  border-bottom: 1px solid #e4e7ed;
}

.qr-content {
  text-align: center;
  padding: 20px;
}

.qr-code-display {
  margin: 20px 0;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.qr-token {
  font-size: 12px;
  color: #909399;
  word-break: break-all;
  margin-top: 10px;
}
</style>
