<template>
  <div class="personal-center">
    <el-row :gutter="20">
      <!-- 左侧用户信息卡片 -->
      <el-col :span="8">
        <el-card class="user-card">
          <template #header>
            <div class="card-header">
              <span>个人信息</span>
            </div>
          </template>
          
          <div class="user-info">
            <div class="avatar-section">
              <el-avatar :size="100" :src="userInfo?.avatar || defaultAvatar">
                <el-icon :size="50"><User /></el-icon>
              </el-avatar>
            </div>
            
            <div class="info-item">
              <el-icon><User /></el-icon>
              <span class="label">用户名：</span>
              <span class="value">{{ userInfo?.username || '未知用户' }}</span>
            </div>
            
            <div class="info-item">
              <el-icon><Message /></el-icon>
              <span class="label">邮箱：</span>
              <span class="value">{{ userInfo?.email || '未设置' }}</span>
            </div>
            
            <div class="info-item">
              <el-icon><Phone /></el-icon>
              <span class="label">手机号：</span>
              <span class="value">{{ userInfo?.phone || '未设置' }}</span>
            </div>
            
            <div class="info-item">
              <el-icon><OfficeBuilding /></el-icon>
              <span class="label">用户类型：</span>
              <el-tag :type="userInfo?.userType === 1 ? 'danger' : 'primary'">
                {{ userInfo?.userType === 1 ? '管理员' : '普通用户' }}
              </el-tag>
            </div>
            
            <div class="info-item">
              <el-icon><CircleCheck /></el-icon>
              <span class="label">状态：</span>
              <el-tag :type="userInfo?.status === 1 ? 'success' : 'danger'">
                {{ userInfo?.status === 1 ? '正常' : '禁用' }}
              </el-tag>
            </div>
            
            <div class="action-buttons">
              <el-button type="primary" @click="showEditDialog = true">
                <el-icon><Edit /></el-icon>
                编辑资料
              </el-button>
              <el-button type="warning" @click="showPasswordDialog = true">
                <el-icon><Lock /></el-icon>
                修改密码
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <!-- 右侧通知和预约信息 -->
      <el-col :span="16">
        <!-- 通知中心 -->
        <el-card class="notification-card">
          <template #header>
            <div class="card-header">
              <span>
                <el-icon><Bell /></el-icon>
                通知中心
              </span>
              <div>
                <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="item">
                  <el-button size="small" @click="loadNotifications">刷新</el-button>
                </el-badge>
                <el-button size="small" type="primary" @click="markAllAsRead" :disabled="unreadCount === 0">
                  全部已读
                </el-button>
              </div>
            </div>
          </template>
          
          <el-empty v-if="notifications.length === 0" description="暂无通知" />
          
          <el-table v-else :data="notifications" style="width: 100%">
            <el-table-column prop="title" label="标题" />
            <el-table-column prop="content" label="内容" show-overflow-tooltip />
            <el-table-column prop="type" label="类型" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.type === 'reservation' ? 'success' : 'info'">
                  {{ scope.row.type === 'reservation' ? '预约提醒' : '系统通知' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="isRead" label="状态" width="80">
              <template #default="scope">
                <el-tag :type="scope.row.isRead === 1 ? 'success' : 'warning'" size="small">
                  {{ scope.row.isRead === 1 ? '已读' : '未读' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="时间" width="180">
              <template #default="scope">
                {{ formatDateTime(scope.row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="scope">
                <el-button
                  v-if="scope.row.isRead === 0"
                  type="primary"
                  size="small"
                  @click="markAsRead(scope.row.id)"
                >
                  已读
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
        
        <!-- 最近预约 -->
        <el-card class="reservations-card" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span>最近预约</span>
              <el-button type="primary" size="small" @click="$router.push('/my-reservations')">
                查看全部
              </el-button>
            </div>
          </template>
          
          <el-empty v-if="recentReservations.length === 0" description="暂无预约" />
          
          <el-table v-else :data="recentReservations" style="width: 100%">
            <el-table-column prop="title" label="会议主题" />
            <el-table-column prop="roomName" label="会议室" />
            <el-table-column prop="startTime" label="开始时间" width="180">
              <template #default="scope">
                {{ formatDateTime(scope.row.startTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)" size="small">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 编辑资料对话框 -->
    <el-dialog v-model="showEditDialog" title="编辑个人资料" width="500px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="真实姓名">
          <el-input v-model="editForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="updateUserInfo">保存</el-button>
      </template>
    </el-dialog>
    
    <!-- 修改密码对话框 -->
    <el-dialog v-model="showPasswordDialog" title="修改密码" width="400px">
      <el-form :model="passwordForm" label-width="80px">
        <el-form-item label="原密码">
          <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请确认新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPasswordDialog = false">取消</el-button>
        <el-button type="primary" @click="changePassword">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '../stores/user'
import api from '../utils/api'
import { ElMessage } from 'element-plus'
import { 
  User, Message, Phone, OfficeBuilding, CircleCheck, Edit, Lock, Bell 
} from '@element-plus/icons-vue'

export default {
  name: 'PersonalCenter',
  components: {
    User,
    Message,
    Phone,
    OfficeBuilding,
    CircleCheck,
    Edit,
    Lock,
    Bell
  },
  setup() {
    const userStore = useUserStore()
    const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
    
    const userInfo = ref({
      id: 0,
      username: '',
      email: '',
      phone: '',
      userType: 0,
      status: 1,
      realName: '',
      createTime: null,
      avatar: ''
    })
    
    const notifications = ref([])
    const unreadCount = ref(0)
    const recentReservations = ref([])
    const showEditDialog = ref(false)
    const showPasswordDialog = ref(false)
    
    const editForm = reactive({
      realName: '',
      email: '',
      phone: ''
    })
    
    const passwordForm = reactive({
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })
    
    const formatDateTime = (dateTime) => {
      return new Date(dateTime).toLocaleString('zh-CN')
    }
    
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
    
    const loadUserInfo = async () => {
      try {
        const response = await api.get('/user/info')
        console.log('用户信息API响应:', response)
        
        if (response.code === 200) {
          const userData = response.data || response
          console.log('用户数据:', userData)
          
          // 更新userInfo对象的所有字段
          userInfo.value = {
            id: userData.id || 0,
            username: userData.username || '',
            email: userData.email || '',
            phone: userData.phone || '',
            userType: userData.userType || 0,
            status: userData.status || 1,
            realName: userData.realName || '',
            createTime: userData.createTime || null,
            avatar: userData.avatar || ''
          }
          
          // 更新编辑表单
          editForm.realName = userData.realName || ''
          editForm.email = userData.email || ''
          editForm.phone = userData.phone || ''
          
          console.log('更新后的userInfo:', userInfo.value)
        } else {
          console.error('用户信息API返回错误:', response.message)
        }
      } catch (error) {
        console.error('加载用户信息失败:', error)
        ElMessage.error('加载用户信息失败: ' + (error.response?.data?.message || error.message))
      }
    }
    
    const loadUnreadCount = async () => {
      try {
        const response = await api.get('/notification/unread-count', {
          params: { userId: userStore.user.id }
        })
        if (response.code === 200) {
          unreadCount.value = (response.data?.count || response?.count) || 0
        }
      } catch (error) {
        console.error('加载未读通知数失败', error)
        unreadCount.value = 0
      }
    }
    
    const loadNotifications = async () => {
      try {
        const response = await api.get('/notification/list', {
          params: { userId: userStore.user.id, limit: 20 }
        })
        if (response.code === 200) {
          const notificationList = response.data || response
          notifications.value = Array.isArray(notificationList) ? notificationList : []
        }
      } catch (error) {
        ElMessage.error('加载通知列表失败')
        notifications.value = []
      }
    }
    
    const loadRecentReservations = async () => {
      try {
        const response = await api.get('/reservation/my', {
          params: { userId: userStore.user.id }
        })
        if (response.code === 200) {
          const reservations = response.data || response
          recentReservations.value = Array.isArray(reservations) ? reservations.slice(0, 5) : []
        }
      } catch (error) {
        console.error('加载最近预约失败', error)
        recentReservations.value = []
      }
    }
    
    const markAsRead = async (notificationId) => {
      try {
        const response = await api.post('/notification/mark-as-read', {
          notificationId
        })
        if (response.code === 200) {
          const notification = notifications.value.find(n => n.id === notificationId)
          if (notification) {
            notification.isRead = 1
          }
          loadUnreadCount()
          ElMessage.success('标记成功')
        }
      } catch (error) {
        ElMessage.error('标记失败')
      }
    }
    
    const markAllAsRead = async () => {
      try {
        const response = await api.post('/notification/mark-all-as-read', {
          userId: userStore.user.id
        })
        if (response.code === 200) {
          notifications.value.forEach(n => n.isRead = 1)
          unreadCount.value = 0
          ElMessage.success('全部标记为已读')
        }
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }
    
    const updateUserInfo = async () => {
      try {
        const response = await api.put('/user/update-info', {
          userId: userStore.user.id.toString(),
          realName: editForm.realName,
          email: editForm.email,
          phone: editForm.phone
        })
        if (response.code === 200) {
          ElMessage.success('更新成功')
          showEditDialog.value = false
          loadUserInfo()
        }
      } catch (error) {
        ElMessage.error('更新失败')
      }
    }
    
    const changePassword = async () => {
      if (passwordForm.newPassword !== passwordForm.confirmPassword) {
        ElMessage.error('两次输入的新密码不一致')
        return
      }
      
      try {
        const response = await api.post('/user/change-password', {
          userId: userStore.user.id.toString(),
          oldPassword: passwordForm.oldPassword,
          newPassword: passwordForm.newPassword
        })
        if (response.code === 200) {
          ElMessage.success('密码修改成功')
          showPasswordDialog.value = false
          passwordForm.oldPassword = ''
          passwordForm.newPassword = ''
          passwordForm.confirmPassword = ''
        }
      } catch (error) {
        ElMessage.error(error.message || '密码修改失败')
      }
    }
    
    onMounted(() => {
      loadUserInfo()
      loadUnreadCount()
      loadNotifications()
      loadRecentReservations()
    })
    
    return {
      userInfo,
      notifications,
      unreadCount,
      recentReservations,
      showEditDialog,
      showPasswordDialog,
      editForm,
      passwordForm,
      defaultAvatar,
      formatDateTime,
      getStatusType,
      getStatusText,
      markAsRead,
      markAllAsRead,
      updateUserInfo,
      changePassword
    }
  }
}
</script>

<style scoped>
.personal-center {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.user-card {
  margin-bottom: 20px;
}

.user-info {
  padding: 20px 0;
}

.avatar-section {
  text-align: center;
  margin-bottom: 30px;
}

.info-item {
  display: flex;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.info-item:last-child {
  border-bottom: none;
}

.info-item .el-icon {
  margin-right: 10px;
  color: #409EFF;
  font-size: 18px;
}

.info-item .label {
  color: #606266;
  font-weight: 500;
}

.info-item .value {
  color: #303133;
  margin-left: 5px;
}

.action-buttons {
  margin-top: 30px;
  text-align: center;
}

.action-buttons .el-button {
  margin: 0 10px;
}

.notification-card,
.reservations-card {
  margin-bottom: 20px;
}

:deep(.el-card__header) {
  background: #f5f7fa;
  border-bottom: 1px solid #e4e7ed;
}
</style>
