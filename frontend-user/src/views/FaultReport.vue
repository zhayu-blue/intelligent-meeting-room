<template>
  <div class="fault-report">
    <el-card class="page-header">
      <template #header>
        <div class="card-header">
          <span>故障上报管理</span>
          <el-button type="primary" @click="showCreateDialog = true">
            <el-icon><Plus /></el-icon>
            新建故障上报
          </el-button>
        </div>
      </template>
    </el-card>

    <!-- 搜索筛选 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="会议室">
          <el-select v-model="searchForm.roomId" placeholder="请选择会议室" clearable>
            <el-option
              v-for="room in roomList"
              :key="room.id"
              :label="room.roomName"
              :value="room.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="故障状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option
              v-for="status in statusOptions"
              :key="status.code"
              :label="status.description"
              :value="status.code"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="故障类型">
          <el-select v-model="searchForm.faultType" placeholder="请选择类型" clearable>
            <el-option
              v-for="type in typeOptions"
              :key="type.code"
              :label="type.description"
              :value="type.code"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadFaultReports">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="resetSearch">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计信息 -->
    <el-row :gutter="20" class="statistics-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ statistics.total || 0 }}</div>
            <div class="stat-label">总故障数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card pending">
          <div class="stat-content">
            <div class="stat-number">{{ statistics.pending || 0 }}</div>
            <div class="stat-label">待处理</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card processing">
          <div class="stat-content">
            <div class="stat-number">{{ statistics.processing || 0 }}</div>
            <div class="stat-label">处理中</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card resolved">
          <div class="stat-content">
            <div class="stat-number">{{ statistics.resolved || 0 }}</div>
            <div class="stat-label">已解决</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 故障列表 -->
    <el-card class="table-card">
      <el-table :data="faultReports" stripe v-loading="loading">
        <el-table-column prop="roomName" label="会议室" width="120" />
        <el-table-column prop="deviceName" label="设备" width="120" />
        <el-table-column prop="faultType" label="故障类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getFaultTypeTagType(row.faultType)">
              {{ getFaultTypeText(row.faultType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="urgencyLevel" label="紧急程度" width="100">
          <template #default="{ row }">
            <el-tag :type="getUrgencyTagType(row.urgencyLevel)">
              {{ getUrgencyText(row.urgencyLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reporterName" label="上报人" width="100" />
        <el-table-column prop="createTime" label="上报时间" width="150">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="handlerName" label="处理人" width="100" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">查看</el-button>
            <el-button 
              v-if="row.status === 1" 
              size="small" 
              type="primary" 
              @click="handleFault(row)"
            >
              处理
            </el-button>
            <el-button 
              v-if="row.status === 2" 
              size="small" 
              type="success" 
              @click="resolveFault(row)"
            >
              解决
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadFaultReports"
          @current-change="loadFaultReports"
        />
      </div>
    </el-card>

    <!-- 创建故障上报对话框 -->
    <el-dialog v-model="showCreateDialog" title="新建故障上报" width="600px">
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="100px">
        <el-form-item label="会议室" prop="roomId">
          <el-select v-model="createForm.roomId" placeholder="请选择会议室" style="width: 100%" @change="handleRoomChange">
            <el-option
              v-for="room in roomList"
              :key="room.id"
              :label="room.roomName"
              :value="room.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="设备名称" prop="deviceId">
          <el-select v-model="createForm.deviceId" placeholder="请选择设备" style="width: 100%" @change="handleDeviceChange">
            <el-option
              v-for="device in filteredDeviceList"
              :key="device.id"
              :label="device.deviceName"
              :value="device.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="故障类型" prop="faultType">
          <el-select v-model="createForm.faultType" placeholder="请选择故障类型" style="width: 100%">
            <el-option
              v-for="type in typeOptions"
              :key="type.code"
              :label="type.description"
              :value="type.code"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="紧急程度" prop="urgencyLevel">
          <el-select v-model="createForm.urgencyLevel" placeholder="请选择紧急程度" style="width: 100%">
            <el-option
              v-for="level in urgencyOptions"
              :key="level.code"
              :label="level.description"
              :value="level.code"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="故障描述" prop="faultDescription">
          <el-input 
            v-model="createForm.faultDescription" 
            type="textarea" 
            :rows="4"
            placeholder="请详细描述故障情况"
          />
        </el-form-item>
        <el-form-item label="上报人">
          <el-input v-model="createForm.reporterName" readonly />
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="createForm.reporterContact" readonly />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="createFaultReport">提交</el-button>
      </template>
    </el-dialog>

    <!-- 故障详情对话框 -->
    <el-dialog v-model="showDetailDialog" title="故障详情" width="800px">
      <div v-if="currentFault" class="fault-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="会议室">{{ currentFault.roomName }}</el-descriptions-item>
          <el-descriptions-item label="设备">{{ currentFault.deviceName }}</el-descriptions-item>
          <el-descriptions-item label="故障类型">
            <el-tag :type="getFaultTypeTagType(currentFault.faultType)">
              {{ getFaultTypeText(currentFault.faultType) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="紧急程度">
            <el-tag :type="getUrgencyTagType(currentFault.urgencyLevel)">
              {{ getUrgencyText(currentFault.urgencyLevel) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusTagType(currentFault.status)">
              {{ getStatusText(currentFault.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="上报人">{{ currentFault.reporterName }}</el-descriptions-item>
          <el-descriptions-item label="联系方式">{{ currentFault.reporterContact }}</el-descriptions-item>
          <el-descriptions-item label="上报时间">{{ formatDateTime(currentFault.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="处理人">{{ currentFault.handlerName || '未分配' }}</el-descriptions-item>
          <el-descriptions-item label="处理时间">{{ formatDateTime(currentFault.handleTime) || '未处理' }}</el-descriptions-item>
          <el-descriptions-item label="故障描述" :span="2">
            {{ currentFault.faultDescription }}
          </el-descriptions-item>
          <el-descriptions-item label="处理说明" :span="2">
            {{ currentFault.handleDescription || '暂无处理说明' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <!-- 处理故障对话框 -->
    <el-dialog v-model="showHandleDialog" title="处理故障" width="600px">
      <el-form :model="handleForm" :rules="handleRules" ref="handleFormRef" label-width="100px">
        <el-form-item label="处理人" prop="handlerName">
          <el-input v-model="handleForm.handlerName" placeholder="请输入处理人姓名" />
        </el-form-item>
        <el-form-item label="处理说明" prop="handleDescription">
          <el-input 
            v-model="handleForm.handleDescription" 
            type="textarea" 
            :rows="4"
            placeholder="请输入处理说明"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showHandleDialog = false">取消</el-button>
        <el-button type="primary" @click="submitHandle">提交处理</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import api from '../utils/api'

export default {
  name: 'FaultReport',
  components: {
    Plus,
    Search,
    Refresh
  },
  setup() {
    const loading = ref(false)
    const faultReports = ref([])
    const roomList = ref([])
    const deviceList = ref([])
    const filteredDeviceList = ref([])
    const typeOptions = ref([])
    const statusOptions = ref([])
    const urgencyOptions = ref([])
    const statistics = ref({})
    const currentUser = ref(null)

    // 搜索表单
    const searchForm = reactive({
      roomId: null,
      status: null,
      faultType: null
    })

    // 分页
    const pagination = reactive({
      page: 1,
      size: 10,
      total: 0
    })

    // 对话框状态
    const showCreateDialog = ref(false)
    const showDetailDialog = ref(false)
    const showHandleDialog = ref(false)

    // 当前故障
    const currentFault = ref(null)

    // 创建表单
    const createForm = reactive({
      roomId: null,
      roomName: '',
      deviceId: null,
      deviceName: '',
      faultType: null,
      urgencyLevel: 1,
      faultDescription: '',
      reporterId: null,
      reporterName: '',
      reporterContact: ''
    })

    // 处理表单
    const handleForm = reactive({
      id: null,
      handlerName: '',
      handleDescription: ''
    })

    // 表单验证规则
    const createRules = {
      roomId: [{ required: true, message: '请选择会议室', trigger: 'change' }],
      deviceId: [{ required: true, message: '请选择设备', trigger: 'change' }],
      faultType: [{ required: true, message: '请选择故障类型', trigger: 'change' }],
      urgencyLevel: [{ required: true, message: '请选择紧急程度', trigger: 'change' }],
      faultDescription: [{ required: true, message: '请输入故障描述', trigger: 'blur' }]
    }

    const handleRules = {
      handlerName: [{ required: true, message: '请输入处理人姓名', trigger: 'blur' }],
      handleDescription: [{ required: true, message: '请输入处理说明', trigger: 'blur' }]
    }

    // 加载故障列表
    const loadFaultReports = async () => {
      loading.value = true
      try {
        const response = await api.get('/fault-report/list', {
          params: {
            page: pagination.page,
            size: pagination.size,
            ...searchForm
          }
        })
        if (response.code === 200) {
          faultReports.value = response.data.records
          pagination.total = response.data.total
        }
      } catch (error) {
        ElMessage.error('加载故障列表失败')
      } finally {
        loading.value = false
      }
    }

    // 加载统计数据
    const loadStatistics = async () => {
      try {
        const response = await api.get('/fault-report/statistics')
        if (response.code === 200) {
          const stats = response.data
          statistics.value = {
            total: stats.totalCount || 0,
            pending: stats.statusStatistics?.[1] || 0,
            processing: stats.statusStatistics?.[2] || 0,
            resolved: stats.statusStatistics?.[3] || 0
          }
        }
      } catch (error) {
        console.error('加载统计数据失败', error)
      }
    }

    // 加载房间列表
    const loadRoomList = async () => {
      try {
        const response = await api.get('/room/list')
        console.log('会议室API响应:', response)
        if (response.code === 200) {
          roomList.value = response.data || []
          console.log('加载的会议室列表:', roomList.value)
        } else {
          console.error('会议室API返回错误:', response.message)
          ElMessage.error('加载会议室列表失败')
        }
      } catch (error) {
        console.error('加载房间列表失败', error)
        ElMessage.error('加载会议室列表失败')
      }
    }

    // 加载设备列表
    const loadDeviceList = async () => {
      try {
        const response = await api.get('/device/list')
        console.log('设备API响应:', response)
        if (response.code === 200) {
          deviceList.value = response.data || []
          filteredDeviceList.value = response.data || [] // 初始化过滤列表
          console.log('加载的设备列表:', deviceList.value)
        } else {
          console.error('设备API返回错误:', response.message)
          ElMessage.error('加载设备列表失败')
        }
      } catch (error) {
        console.error('加载设备列表失败', error)
        ElMessage.error('加载设备列表失败')
      }
    }

    // 获取当前用户信息
    const loadCurrentUser = async () => {
      try {
        const response = await api.get('/user/info')
        if (response.code === 200) {
          const userData = response.data || response
          currentUser.value = userData
          // 自动填充上报人信息
          createForm.reporterId = userData.id
          createForm.reporterName = userData.realName || userData.username
          createForm.reporterContact = userData.phone || userData.email
        }
      } catch (error) {
        console.error('获取用户信息失败', error)
      }
    }

    // 加载枚举数据
    const loadEnums = async () => {
      try {
        const [typesRes, statusRes] = await Promise.all([
          api.get('/fault-report/fault-types'),
          api.get('/fault-report/fault-status')
        ])
        
        if (typesRes.code === 200) {
          typeOptions.value = typesRes.data
        }
        if (statusRes.code === 200) {
          statusOptions.value = statusRes.data
        }

        // 紧急程度选项
        urgencyOptions.value = [
          { code: 1, description: '低' },
          { code: 2, description: '中' },
          { code: 3, description: '高' },
          { code: 4, description: '紧急' }
        ]
      } catch (error) {
        console.error('加载枚举数据失败', error)
      }
    }

    // 创建故障上报
    const createFaultReport = async () => {
      try {
        const response = await api.post('/fault-report/create', createForm)
        if (response.code === 200) {
          ElMessage.success('故障上报成功')
          showCreateDialog.value = false
          resetCreateForm()
          loadFaultReports()
          loadStatistics()
        } else {
          ElMessage.error(response.message || '故障上报失败')
        }
      } catch (error) {
        ElMessage.error('故障上报失败')
      }
    }

    // 查看详情
    const viewDetail = async (row) => {
      try {
        const response = await api.get(`/fault-report/detail/${row.id}`)
        if (response.code === 200) {
          currentFault.value = response.data
          showDetailDialog.value = true
        }
      } catch (error) {
        ElMessage.error('获取故障详情失败')
      }
    }

    // 处理故障
    const handleFault = (row) => {
      handleForm.id = row.id
      handleForm.handlerName = ''
      handleForm.handleDescription = ''
      showHandleDialog.value = true
    }

    // 提交处理
    const submitHandle = async () => {
      try {
        const response = await api.put('/fault-report/update-status', {
          id: handleForm.id,
          status: 2, // 处理中
          handlerName: handleForm.handlerName,
          handleDescription: handleForm.handleDescription
        })
        if (response.code === 200) {
          ElMessage.success('处理成功')
          showHandleDialog.value = false
          loadFaultReports()
          loadStatistics()
        } else {
          ElMessage.error(response.message || '处理失败')
        }
      } catch (error) {
        ElMessage.error('处理失败')
      }
    }

    // 解决故障
    const resolveFault = async (row) => {
      try {
        await ElMessageBox.confirm('确定要标记此故障为已解决吗？', '确认操作', {
          type: 'warning'
        })
        
        const response = await api.put('/fault-report/update-status', {
          id: row.id,
          status: 3, // 已解决
          handleDescription: '故障已解决'
        })
        
        if (response.code === 200) {
          ElMessage.success('标记成功')
          loadFaultReports()
          loadStatistics()
        } else {
          ElMessage.error(response.message || '标记失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('标记失败')
        }
      }
    }

    // 重置搜索
    const resetSearch = () => {
      Object.assign(searchForm, {
        roomId: null,
        status: null,
        faultType: null
      })
      pagination.page = 1
      loadFaultReports()
    }

    // 重置创建表单
    const resetCreateForm = () => {
      Object.assign(createForm, {
        roomId: null,
        roomName: '',
        deviceId: null,
        deviceName: '',
        faultType: null,
        urgencyLevel: 1,
        faultDescription: '',
        reporterId: currentUser.value?.id || null,
        reporterName: currentUser.value?.realName || currentUser.value?.username || '',
        reporterContact: currentUser.value?.phone || currentUser.value?.email || ''
      })
    }

    // 格式化日期时间
    const formatDateTime = (dateTime) => {
      if (!dateTime) return ''
      return new Date(dateTime).toLocaleString()
    }

    // 会议室选择变化处理
    const handleRoomChange = (roomId) => {
      const selectedRoom = roomList.value.find(room => room.id === roomId)
      if (selectedRoom) {
        createForm.roomName = selectedRoom.roomName
        console.log('选择的会议室:', selectedRoom.roomName)
        
        // 根据选择的会议室筛选设备
        if (roomId) {
          filteredDeviceList.value = deviceList.value.filter(device => device.roomId === roomId || !device.roomId)
        } else {
          filteredDeviceList.value = deviceList.value
        }
        
        // 清空设备选择
        createForm.deviceId = null
        createForm.deviceName = ''
      } else {
        createForm.roomName = ''
        filteredDeviceList.value = deviceList.value
      }
    }

    // 设备选择变化处理
    const handleDeviceChange = (deviceId) => {
      const selectedDevice = deviceList.value.find(device => device.id === deviceId)
      if (selectedDevice) {
        createForm.deviceName = selectedDevice.deviceName
        console.log('选择的设备:', selectedDevice.deviceName)
      } else {
        createForm.deviceName = ''
      }
    }

    // 获取故障类型文本
    const getFaultTypeText = (type) => {
      const typeMap = {
        1: '设备故障',
        2: '网络问题',
        3: '电源问题',
        4: '其他'
      }
      return typeMap[type] || '未知'
    }

    // 获取故障类型标签类型
    const getFaultTypeTagType = (type) => {
      const typeMap = {
        1: 'danger',
        2: 'warning',
        3: 'info',
        4: ''
      }
      return typeMap[type] || ''
    }

    // 获取状态文本
    const getStatusText = (status) => {
      const statusMap = {
        1: '待处理',
        2: '处理中',
        3: '已解决',
        4: '已关闭'
      }
      return statusMap[status] || '未知'
    }

    // 获取状态标签类型
    const getStatusTagType = (status) => {
      const statusMap = {
        1: 'warning',
        2: 'primary',
        3: 'success',
        4: 'info'
      }
      return statusMap[status] || ''
    }

    // 获取紧急程度文本
    const getUrgencyText = (level) => {
      const urgencyMap = {
        1: '低',
        2: '中',
        3: '高',
        4: '紧急'
      }
      return urgencyMap[level] || '未知'
    }

    // 获取紧急程度标签类型
    const getUrgencyTagType = (level) => {
      const urgencyMap = {
        1: 'info',
        2: '',
        3: 'warning',
        4: 'danger'
      }
      return urgencyMap[level] || ''
    }

    onMounted(() => {
      loadFaultReports()
      loadStatistics()
      loadRoomList()
      loadDeviceList()
      loadEnums()
      loadCurrentUser()
    })

    return {
      loading,
      faultReports,
      roomList,
      deviceList,
      filteredDeviceList,
      typeOptions,
      statusOptions,
      urgencyOptions,
      statistics,
      currentUser,
      searchForm,
      pagination,
      showCreateDialog,
      showDetailDialog,
      showHandleDialog,
      currentFault,
      createForm,
      handleForm,
      createRules,
      handleRules,
      loadFaultReports,
      createFaultReport,
      viewDetail,
      handleFault,
      submitHandle,
      resolveFault,
      resetSearch,
      resetCreateForm,
      handleRoomChange,
      handleDeviceChange,
      formatDateTime,
      getFaultTypeText,
      getFaultTypeTagType,
      getStatusText,
      getStatusTagType,
      getUrgencyText,
      getUrgencyTagType
    }
  }
}
</script>

<style scoped>
.fault-report {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-card {
  margin-bottom: 20px;
}

.statistics-row {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
}

.stat-card.pending {
  border-left: 4px solid #E6A23C;
}

.stat-card.processing {
  border-left: 4px solid #409EFF;
}

.stat-card.resolved {
  border-left: 4px solid #67C23A;
}

.stat-content {
  padding: 20px;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 8px;
}

.stat-label {
  color: #666;
  font-size: 14px;
}

.table-card {
  margin-bottom: 20px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.fault-detail {
  padding: 20px;
}
</style>
