<template>
  <div class="create-reservation">
    <el-card>
      <template #header>
        <span>预约会议室</span>
      </template>
      
      <el-form :model="reservationForm" :rules="rules" ref="reservationFormRef" label-width="100px">
        <el-form-item label="会议室" prop="roomId">
          <el-select v-model="reservationForm.roomId" placeholder="请选择会议室" style="width: 100%">
            <el-option
              v-for="room in rooms"
              :key="room.id"
              :label="room.roomName"
              :value="room.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="会议主题" prop="title">
          <el-input v-model="reservationForm.title" placeholder="请输入会议主题" />
        </el-form-item>
        
        <el-form-item label="会议描述" prop="description">
          <el-input
            v-model="reservationForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入会议描述"
          />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker
                v-model="reservationForm.startTime"
                type="datetime"
                placeholder="选择开始时间"
                style="width: 100%"
                value-format="YYYY-MM-DD HH:mm:ss"
                :disabled-date="disabledDate"
                :disabled-hours="disabledHours"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker
                v-model="reservationForm.endTime"
                type="datetime"
                placeholder="选择结束时间"
                style="width: 100%"
                value-format="YYYY-MM-DD HH:mm:ss"
                :disabled-date="disabledDate"
                :disabled-hours="disabledHours"
              />
            </el-form-item>
          </el-col>
        </el-row>
        

        
        <el-form-item label="参会人数" prop="attendeeCount">
          <el-input-number
            v-model="reservationForm.attendeeCount"
            :min="1"
            :max="100"
            style="width: 200px"
          />
        </el-form-item>
        
        <el-form-item label="参会人员" prop="attendees">
          <el-table :data="attendeesList" style="width: 100%" border>
            <el-table-column prop="name" label="姓名" width="150">
              <template #default="scope">
                <el-input v-model="scope.row.name" placeholder="姓名" />
              </template>
            </el-table-column>
            <el-table-column prop="phone" label="手机号" width="150">
              <template #default="scope">
                <el-input v-model="scope.row.phone" placeholder="手机号" />
              </template>
            </el-table-column>
            <el-table-column prop="email" label="邮箱">
              <template #default="scope">
                <el-input v-model="scope.row.email" placeholder="邮箱（可选）" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="scope">
                <el-button
                  type="danger"
                  size="small"
                  @click="removeAttendee(scope.$index)"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-button
            type="primary"
            size="small"
            @click="addAttendee"
            style="margin-top: 10px"
          >
            + 添加参会人员
          </el-button>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">
            提交预约
          </el-button>
          <el-button @click="goBack">返回</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import api from '../utils/api'
import { ElMessage } from 'element-plus'

export default {
  name: 'CreateReservation',
  setup() {
    const router = useRouter()
    const route = useRoute()
    const userStore = useUserStore()
    const reservationFormRef = ref()
    const loading = ref(false)
    const rooms = ref([])
    const attendeesList = ref([
      { name: '', phone: '', email: '' }
    ])
    
    const reservationForm = reactive({
      roomId: null,
      title: '',
      description: '',
      startTime: '',
      endTime: '',
      attendeeCount: 1
    })
    
    const rules = {
      roomId: [
        { required: true, message: '请选择会议室', trigger: 'change' }
      ],
      title: [
        { required: true, message: '请输入会议主题', trigger: 'blur' }
      ],
      startTime: [
        { required: true, message: '请选择开始时间', trigger: 'change' }
      ],
      endTime: [
        { required: true, message: '请选择结束时间', trigger: 'change' }
      ],
      attendeeCount: [
        { required: true, message: '请输入参会人数', trigger: 'blur' }
      ]
    }
    
     // 禁用过去的日期
    const disabledDate = (time) => {
      const today = new Date()
      today.setHours(0, 0, 0, 0)
      return time.getTime() < today.getTime()
    }
    
    // 禁用过去的时间（如果选择的是今天）
    const disabledHours = () => {
      const now = new Date()
      const today = new Date()
      today.setHours(0, 0, 0, 0)
      
      // 如果当前选中的日期是今天，则禁用当前小时之前的时间
      if (reservationForm.startTime) {
        const selectedDate = new Date(reservationForm.startTime)
        if (selectedDate.getTime() >= today.getTime() && selectedDate.getDate() === now.getDate()) {
          const disabledHours = []
          for (let i = 0; i < now.getHours(); i++) {
            disabledHours.push(i)
          }
          return disabledHours
        }
      }
      return []
    }
    const loadRooms = async () => {
      try {
        const response = await api.get('/room/list')
        if (response.code === 200) {
          rooms.value = response.data
        }
      } catch (error) {
        ElMessage.error('加载会议室列表失败')
      }
    }
    
    const addAttendee = () => {
      attendeesList.value.push({ name: '', phone: '', email: '' })
      reservationForm.attendeeCount = attendeesList.value.length
    }
    
    const removeAttendee = (index) => {
      if (attendeesList.value.length === 1) {
        ElMessage.warning('至少保留一个参会人员')
        return
      }
      attendeesList.value.splice(index, 1)
      reservationForm.attendeeCount = attendeesList.value.length
    }
    
    const handleSubmit = async () => {
      if (!reservationFormRef.value) return
      
      console.log('用户状态检查:', userStore.user)
      console.log('登录状态:', userStore.isLoggedIn)
      
      if (!userStore.isLoggedIn || !userStore.user || !userStore.user.id) {
        ElMessage.error('请先登录')
        router.push('/login')
        return
      }
      
      for (let i = 0; i < attendeesList.value.length; i++) {
        const attendee = attendeesList.value[i]
        if (!attendee.name || !attendee.phone) {
          ElMessage.error(`请填写第${i + 1}个参会人员的姓名和手机号`)
          return
        }
      }
      
      await reservationFormRef.value.validate(async (valid) => {
        if (valid) {
          loading.value = true
          try {
            const formData = {
              ...reservationForm,
              userId: userStore.user.id,
              attendees: attendeesList.value
            }
            
            const response = await api.post('/reservation/create', formData)
            
            if (response.code === 200) {
              ElMessage.success('预约提交成功，等待审核')
              router.push('/my-reservations')
            } else {
              ElMessage.error(response.message || '预约提交失败')
            }
          } catch (error) {
            ElMessage.error(error.message || '预约提交失败')
          } finally {
            loading.value = false
          }
        }
      })
    }
    
    const goBack = () => {
      router.back()
    }
    
    onMounted(() => {
      loadRooms()
      
      console.log('路由参数:', route.query)
      console.log('当前用户状态:', userStore.user)
      console.log('是否登录:', userStore.isLoggedIn)
      
      if (route.query.roomId) {
        reservationForm.roomId = parseInt(route.query.roomId)
        console.log('设置会议室ID:', reservationForm.roomId)
        ElMessage.success(`已选择会议室: ${route.query.roomName || '未知'}`)
      }
    })
    
    return {
      reservationFormRef,
      loading,
      rooms,
      reservationForm,
      rules,
      attendeesList,
      disabledDate,
      disabledHours,
      addAttendee,
      removeAttendee,
      handleSubmit,
      goBack
    }
  }
}
</script>

<style scoped>
.create-reservation {
  padding: 20px;
}

:deep(.el-card__header) {
  background: #f5f7fa;
  border-bottom: 1px solid #e4e7ed;
}
</style>
