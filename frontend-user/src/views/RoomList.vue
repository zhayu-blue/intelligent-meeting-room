<template>
  <div class="room-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>会议室列表</span>
        </div>
      </template>
      
      <el-table :data="rooms" style="width: 100%">
        <el-table-column prop="roomName" label="会议室名称" />
        <el-table-column prop="location" label="位置" />
        <el-table-column prop="capacity" label="容量" />
        <el-table-column prop="equipment" label="设备" />
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button 
              type="info" 
              size="small" 
              @click="viewRoomDetails(scope.row)"
            >
              查看详情
            </el-button>
            <el-button 
              type="primary" 
              size="small" 
              @click="goToReservation(scope.row)"
            >
              预约
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '../utils/api'
import { useUserBehaviorTracking } from '../composables/useUserBehaviorTracking'
import { ElMessage } from 'element-plus'

export default {
  name: 'RoomList',
  setup() {
    const router = useRouter()
    const rooms = ref([])
    const { trackView, trackClick } = useUserBehaviorTracking()
    
    const loadRooms = async () => {
      try {
        const response = await api.get('/room/list')
        if (response.code === 200) {
          rooms.value = response.data
          
          // 追踪所有会议室的浏览行为
          rooms.value.forEach(room => {
            trackView(room.id, room)
          })
        }
      } catch (error) {
        ElMessage.error('获取会议室列表失败')
      }
    }
    
    const viewRoomDetails = (room) => {
      // 追踪查看详情行为
      trackClick(room.id, 'view-details', room)
      
      // 跳转到详情页面或显示详情对话框
      ElMessage.info(`查看 ${room.roomName} 详情`)
      // 这里可以跳转到详情页面：router.push(`/room/${room.id}`)
    }
    
    const goToReservation = (room) => {
      // 追踪预约点击行为
      trackClick(room.id, 'book', room)
      
      // 跳转到预约页面
      router.push({
        path: '/create-reservation',
        query: { roomId: room.id }
      })
    }
    
    onMounted(() => {
      loadRooms()
    })
    
    return {
      rooms,
      viewRoomDetails,
      goToReservation
    }
  }
}
</script>

<style scoped>
.room-list {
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
</style>
