<template>
  <div class="device-control">
    <div class="header">
      <h2>智能设备控制</h2>
      <div class="header-actions">
        <el-button type="primary" @click="showAddRoomDialog" v-if="isAdmin">
          <el-icon><Plus /></el-icon>
          添加会议室
        </el-button>
        <div class="filter-bar">
          <el-select v-model="selectedRoom" placeholder="选择会议室" @change="filterDevices" style="width: 200px; margin-right: 10px;">
            <el-option label="全部会议室" value=""></el-option>
            <el-option v-for="room in rooms" :key="room.id" :label="room.roomName" :value="room.id.toString()"></el-option>
          </el-select>
          <el-select v-model="selectedType" placeholder="设备类型" @change="filterDevices" style="width: 150px;">
            <el-option label="全部类型" value=""></el-option>
            <el-option label="灯光" value="light"></el-option>
            <el-option label="投影仪" value="projector"></el-option>
            <el-option label="白板" value="whiteboard"></el-option>
            <el-option label="空调" value="ac"></el-option>
            <el-option label="窗帘" value="curtain"></el-option>
          </el-select>
        </div>
      </div>
    </div>

    <div class="device-grid" v-loading="loading">
      <div v-for="device in filteredDevices" :key="device.id" class="device-card">
        <div class="device-header">
          <div class="device-info">
            <h3>{{ device.deviceName }}</h3>
            <span class="device-type">{{ device.deviceTypeName }}</span>
          </div>
          <div class="device-actions">
            <el-dropdown @command="handleDeviceAction" v-if="isAdmin">
              <el-button type="text" size="small">
                <el-icon><MoreFilled /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item :command="{action: 'edit', device}">编辑设备</el-dropdown-item>
                  <el-dropdown-item :command="{action: 'delete', device}" divided>删除设备</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-tag :type="device.online === 1 ? 'success' : 'danger'" size="small">
              {{ device.onlineName }}
            </el-tag>
          </div>
        </div>

        <div class="device-controls">
          <!-- 电源控制 -->
          <div class="control-item">
            <span class="control-label">电源：</span>
            <el-switch 
              v-model="device.status" 
              :active-value="1" 
              :inactive-value="0"
              @change="toggleDevice(device)"
              :disabled="device.online === 0"
            />
          </div>

          <!-- 设备值控制（亮度、音量、温度等） -->
          <div class="control-item" v-if="device.deviceType === 'light' || device.deviceType === 'ac'">
            <span class="control-label">
              {{ device.deviceType === 'light' ? '亮度：' : '温度：' }}
            </span>
            <el-slider 
              v-model="device.value" 
              :min="device.deviceType === 'light' ? 0 : 16"
              :max="device.deviceType === 'light' ? 100 : 30"
              @change="updateDeviceValue(device)"
              :disabled="device.online === 0 || device.status === 0"
              style="width: 120px;"
            />
            <span class="value-display">{{ device.value }}{{ device.deviceType === 'light' ? '%' : '°C' }}</span>
          </div>

          <!-- 模式控制 -->
          <div class="control-item" v-if="device.deviceType === 'ac'">
            <span class="control-label">模式：</span>
            <el-select 
              v-model="device.mode" 
              @change="updateDeviceMode(device)"
              :disabled="device.online === 0 || device.status === 0"
              size="small"
              style="width: 80px;"
            >
              <el-option label="手动" value="manual"></el-option>
              <el-option label="自动" value="auto"></el-option>
            </el-select>
          </div>
        </div>

        <div class="device-footer">
          <span class="room-name">{{ device.roomName }}</span>
          <span class="update-time">{{ formatTime(device.updateTime) }}</span>
        </div>
      </div>

      <!-- 添加设备按钮 -->
      <div class="add-device-card" v-if="selectedRoom && !loading">
        <el-button type="primary" @click="showAddDeviceDialog" class="add-device-btn">
          <el-icon><Plus /></el-icon>
          <div>添加设备</div>
        </el-button>
      </div>
    </div>

    <!-- 快捷控制面板 -->
    <div class="quick-control">
      <el-card header="快捷控制">
        <div class="quick-buttons">
          <el-button type="primary" @click="quickControl('light', 1)" :loading="quickLoading">
            <el-icon><Light /></el-icon>
            全开灯光
          </el-button>
          <el-button type="info" @click="quickControl('light', 0)" :loading="quickLoading">
            <el-icon><Light /></el-icon>
            全关灯光
          </el-button>
          <el-button type="primary" @click="quickControl('projector', 1)" :loading="quickLoading">
            <el-icon><MonitorIcon /></el-icon>
            开启投影仪
          </el-button>
          <el-button type="info" @click="quickControl('projector', 0)" :loading="quickLoading">
            <el-icon><MonitorIcon /></el-icon>
            全关投影仪
          </el-button>
        </div>
      </el-card>
    </div>

    <!-- 添加会议室对话框 -->
    <el-dialog v-model="addRoomDialogVisible" title="添加会议室" width="600px">
      <el-form :model="newRoom" :rules="roomRules" ref="roomFormRef" label-width="100px">
        <el-form-item label="会议室名称" prop="roomName">
          <el-input v-model="newRoom.roomName" placeholder="请输入会议室名称"></el-input>
        </el-form-item>
        <el-form-item label="会议室位置" prop="location">
          <el-input v-model="newRoom.location" placeholder="请输入会议室位置"></el-input>
        </el-form-item>
        <el-form-item label="容量" prop="capacity">
          <el-input-number v-model="newRoom.capacity" :min="1" :max="200"></el-input-number>
        </el-form-item>
        <el-form-item label="设备配置">
          <el-select 
            v-model="selectedDevices" 
            multiple 
            placeholder="请选择设备类型"
            style="width: 100%"
          >
            <el-option 
              v-for="device in deviceOptions" 
              :key="device.value" 
              :label="device.label" 
              :value="device.value"
              :disabled="device.disabled"
            >
              <div style="display: flex; align-items: center; justify-content: space-between;">
                <div>
                  <span style="font-weight: 500;">{{ device.label }}</span>
                  <div style="color: #909399; font-size: 12px; margin-top: 2px;">{{ device.description }}</div>
                </div>
                <div style="color: #409eff; font-size: 12px;">
                  {{ device.value }}
                </div>
              </div>
            </el-option>
          </el-select>
          <div style="margin-top: 8px; color: #909399; font-size: 12px;">
            已选择 {{ selectedDevices.length }} 种设备类型
          </div>
        </el-form-item>
        <el-form-item label="自动创建设备">
          <el-switch v-model="newRoom.autoCreateDevices"></el-switch>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addRoomDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="createRoom" :loading="createRoomLoading">创建</el-button>
      </template>
    </el-dialog>

    <!-- 会议室管理对话框 -->
    <el-dialog v-model="roomManageDialogVisible" title="会议室管理" width="800px">
      <el-table :data="rooms" style="width: 100%">
        <el-table-column prop="roomName" label="会议室名称" width="150"></el-table-column>
        <el-table-column prop="location" label="位置" width="150"></el-table-column>
        <el-table-column prop="capacity" label="容量" width="80"></el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="设备数量" width="100">
          <template #default="scope">
            {{ getRoomDeviceCount(scope.row.id) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="editRoom(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="deleteRoomConfirm(scope.row)">删除</el-button>
            <el-button type="info" size="small" @click="viewRoomDevices(scope.row)">查看设备</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 添加设备对话框 -->
    <el-dialog v-model="addDeviceDialogVisible" title="添加设备" width="500px">
      <el-form :model="newDevice" :rules="deviceRules" ref="deviceFormRef" label-width="100px">
        <el-form-item label="设备类型" prop="deviceType">
          <el-select v-model="newDevice.deviceType" placeholder="请选择设备类型" style="width: 100%">
            <el-option 
              v-for="deviceType in availableDeviceTypes" 
              :key="deviceType.value" 
              :label="deviceType.label" 
              :value="deviceType.value"
            >
              <div style="display: flex; align-items: center;">
                <span>{{ deviceType.label }}</span>
                <span style="color: #909399; font-size: 12px; margin-left: 10px;">{{ deviceType.description }}</span>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="设备名称" prop="deviceName">
          <el-input v-model="newDevice.deviceName" placeholder="请输入设备名称"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDeviceDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="createDevice" :loading="createDeviceLoading">添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Sunny as Light, 
  Monitor as MonitorIcon, 
  Setting as Wind, 
  Grid, 
  MoreFilled, 
  Plus 
} from '@element-plus/icons-vue'
import { deviceApi } from '../utils/device'
import { roomManagementApi } from '../utils/roomManagement'
import { deviceTypeApi } from '../utils/deviceType'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const devices = ref([])
const rooms = ref([])
const loading = ref(false)
const quickLoading = ref(false)
const selectedRoom = ref('')
const selectedType = ref('')

// 会议室管理相关
const addRoomDialogVisible = ref(false)
const roomManageDialogVisible = ref(false)
const createRoomLoading = ref(false)
const roomFormRef = ref(null)
const selectedDevices = ref(['light', 'projector', 'whiteboard']) // 默认选择基础设备

// 设备管理相关
const addDeviceDialogVisible = ref(false)
const createDeviceLoading = ref(false)
const deviceFormRef = ref(null)
const newDevice = ref({
  deviceType: '',
  deviceName: '',
  roomId: null
})

const deviceRules = {
  deviceType: [
    { required: true, message: '请选择设备类型', trigger: 'change' }
  ],
  deviceName: [
    { required: true, message: '请输入设备名称', trigger: 'blur' }
  ]
}

// 设备选项配置 - 从数据库加载，但设置默认值
const deviceOptions = ref([
  {
    value: 'light',
    label: '灯光',
    description: '智能照明系统，支持亮度调节',
    disabled: false,
    icon: 'light',
    defaultValue: 80,
    minValue: 0,
    maxValue: 100,
    supportModes: 'manual,auto'
  },
  {
    value: 'projector',
    label: '投影仪',
    description: '高清投影设备，支持开关控制',
    disabled: false,
    icon: 'monitor',
    defaultValue: 0,
    minValue: 0,
    maxValue: 1,
    supportModes: 'manual'
  },
  {
    value: 'whiteboard',
    label: '白板',
    description: '智能白板，支持书写和显示',
    disabled: false,
    icon: 'edit',
    defaultValue: 50,
    minValue: 0,
    maxValue: 100,
    supportModes: 'manual'
  },
  {
    value: 'ac',
    label: '空调',
    description: '智能空调，支持温度和模式调节',
    disabled: false,
    icon: 'wind',
    defaultValue: 25,
    minValue: 16,
    maxValue: 30,
    supportModes: 'manual,auto,sleep'
  },
  {
    value: 'curtain',
    label: '窗帘',
    description: '电动窗帘，支持开关控制',
    disabled: false,
    icon: 'grid',
    defaultValue: 0,
    minValue: 0,
    maxValue: 1,
    supportModes: 'manual'
  }
])

// 加载设备类型
const loadDeviceTypes = async () => {
  try {
    const response = await deviceTypeApi.getAllEnabledDeviceTypes()
    if (response.code === 200 && response.data && response.data.length > 0) {
      deviceOptions.value = response.data.map(deviceType => ({
        value: deviceType.typeCode,
        label: deviceType.typeName,
        description: deviceType.description,
        disabled: false,
        icon: deviceType.icon,
        defaultValue: deviceType.defaultValue,
        minValue: deviceType.minValue,
        maxValue: deviceType.maxValue,
        supportModes: deviceType.supportModes
      }))
      console.log('设备类型加载成功:', deviceOptions.value)
    } else {
      console.warn('API返回空数据，使用默认设备类型')
      setDefaultDeviceTypes()
    }
  } catch (error) {
    console.error('获取设备类型失败，使用默认设备类型:', error)
    setDefaultDeviceTypes()
  }
}

// 设置默认设备类型
const setDefaultDeviceTypes = () => {
  deviceOptions.value = [
    {
      value: 'light',
      label: '灯光',
      description: '智能照明系统，支持亮度调节',
      disabled: false,
      icon: 'light',
      defaultValue: 80,
      minValue: 0,
      maxValue: 100,
      supportModes: 'manual,auto'
    },
    {
      value: 'projector',
      label: '投影仪',
      description: '高清投影设备，支持开关控制',
      disabled: false,
      icon: 'monitor',
      defaultValue: 0,
      minValue: 0,
      maxValue: 1,
      supportModes: 'manual'
    },
    {
      value: 'whiteboard',
      label: '白板',
      description: '智能白板，支持书写和显示',
      disabled: false,
      icon: 'edit',
      defaultValue: 50,
      minValue: 0,
      maxValue: 100,
      supportModes: 'manual'
    },
    {
      value: 'ac',
      label: '空调',
      description: '智能空调，支持温度和模式调节',
      disabled: false,
      icon: 'wind',
      defaultValue: 25,
      minValue: 16,
      maxValue: 30,
      supportModes: 'manual,auto,sleep'
    },
    {
      value: 'curtain',
      label: '窗帘',
      description: '电动窗帘，支持开关控制',
      disabled: false,
      icon: 'grid',
      defaultValue: 0,
      minValue: 0,
      maxValue: 1,
      supportModes: 'manual'
    }
  ]
}

const newRoom = ref({
  roomName: '',
  location: '',
  capacity: 10,
  equipment: '',
  autoCreateDevices: true,
  deviceConfig: {
    hasLight: true,
    hasProjector: true,
    hasWhiteboard: true,
    hasAc: false,
    hasCurtain: false
  }
})

const roomRules = {
  roomName: [
    { required: true, message: '请输入会议室名称', trigger: 'blur' }
  ],
  location: [
    { required: true, message: '请输入会议室位置', trigger: 'blur' }
  ],
  capacity: [
    { required: true, message: '请输入容量', trigger: 'blur' },
    { type: 'number', min: 1, max: 200, message: '容量必须在1-200人之间', trigger: 'blur' }
  ]
}

// 检查是否为管理员
const isAdmin = computed(() => {
  return userStore.user?.role === 'ADMIN'
})

// 获取当前会议室可用的设备类型（排除已存在的）
const availableDeviceTypes = computed(() => {
  if (!selectedRoom.value) return []
  
  const currentRoomDevices = devices.value.filter(device => 
    device.roomId == selectedRoom.value
  )
  const existingDeviceTypes = currentRoomDevices.map(device => device.deviceType)
  
  return deviceOptions.value.filter(option => 
    !existingDeviceTypes.includes(option.value)
  )
})

const filteredDevices = computed(() => {
  let result = devices.value
  
  if (selectedRoom.value) {
    result = result.filter(device => device.roomId == selectedRoom.value)
  }
  
  if (selectedType.value) {
    result = result.filter(device => device.deviceType === selectedType.value)
  }
  
  return result
})

// 加载设备列表
const loadDevices = async () => {
  loading.value = true
  try {
    const response = await deviceApi.getAllDevices()
    if (response.code === 200) {
      // 为设备添加显示名称
      devices.value = response.data.map(device => ({
        ...device,
        deviceTypeName: getDeviceTypeName(device.deviceType),
        roomName: getRoomName(device.roomId),
        onlineName: device.online === 1 ? '在线' : '离线'
      }))
    } else {
      ElMessage.error(response.message || '获取设备列表失败')
    }
  } catch (error) {
    console.error('获取设备列表失败:', error)
    ElMessage.error('获取设备列表失败')
  } finally {
    loading.value = false
  }
}

// 获取设备类型名称
const getDeviceTypeName = (deviceType) => {
  const typeMap = {
    'light': '灯光',
    'projector': '投影仪',
    'whiteboard': '白板',
    'ac': '空调',
    'curtain': '窗帘'
  }
  return typeMap[deviceType] || deviceType
}

// 获取会议室名称
const getRoomName = (roomId) => {
  if (!roomId) return '未分配'
  const room = rooms.value.find(r => r.id === roomId)
  return room ? room.roomName : `会议室 ${roomId}`
}

// 加载会议室列表
const loadRooms = async () => {
  try {
    const response = await roomManagementApi.getAllRooms()
    if (response.code === 200) {
      rooms.value = response.data
    }
  } catch (error) {
    console.error('获取会议室列表失败:', error)
  }
}

// 设备控制相关函数
const toggleDevice = async (device) => {
  try {
    const response = await deviceApi.controlDevice({
      deviceId: device.id,
      status: device.status
    })
    
    if (response.code === 200) {
      ElMessage.success(response.message)
      await loadDevices()
    } else {
      ElMessage.error(response.message || '设备控制失败')
      device.status = device.status === 1 ? 0 : 1
    }
  } catch (error) {
    console.error('设备控制失败:', error)
    ElMessage.error('设备控制失败')
    device.status = device.status === 1 ? 0 : 1
  }
}

const updateDeviceValue = async (device) => {
  try {
    const response = await deviceApi.setDeviceValue(device.id, device.value)
    if (response.code === 200) {
      ElMessage.success(response.message)
    } else {
      ElMessage.error(response.message || '设备值设置失败')
    }
  } catch (error) {
    console.error('设备值设置失败:', error)
    ElMessage.error('设备值设置失败')
  }
}

const updateDeviceMode = async (device) => {
  try {
    const response = await deviceApi.setDeviceMode(device.id, device.mode)
    if (response.code === 200) {
      ElMessage.success(response.message)
    } else {
      ElMessage.error(response.message || '设备模式设置失败')
    }
  } catch (error) {
    console.error('设备模式设置失败:', error)
    ElMessage.error('设备模式设置失败')
  }
}

const quickControl = async (deviceType, status) => {
  quickLoading.value = true
  try {
    const response = await deviceApi.broadcastControl(deviceType, status)
    if (response.code === 200) {
      ElMessage.success(response.message)
      await loadDevices()
    } else {
      ElMessage.error(response.message || '快捷控制失败')
    }
  } catch (error) {
    console.error('快捷控制失败:', error)
    ElMessage.error('快捷控制失败')
  } finally {
    quickLoading.value = false
  }
}

// 会议室管理相关函数
const showAddRoomDialog = () => {
  addRoomDialogVisible.value = true
  // 重置表单
  newRoom.value = {
    roomName: '',
    location: '',
    capacity: 10,
    equipment: '',
    autoCreateDevices: true,
    deviceConfig: {
      hasLight: true,
      hasProjector: true,
      hasWhiteboard: true,
      hasAc: false,
      hasCurtain: false
    }
  }
  selectedDevices.value = ['light', 'projector', 'whiteboard']
}

const createRoom = async () => {
  if (!roomFormRef.value) return
  
  try {
    await roomFormRef.value.validate()
    
    // 设置选择的设备类型
    newRoom.value.selectedDeviceTypes = selectedDevices.value
    
    createRoomLoading.value = true
    const response = await roomManagementApi.createRoomWithDevices(newRoom.value)
    
    if (response.code === 200) {
      ElMessage.success(response.message)
      addRoomDialogVisible.value = false
      await loadRooms()
      await loadDevices() // 刷新设备列表
    } else {
      ElMessage.error(response.message || '创建会议室失败')
    }
  } catch (error) {
    console.error('创建会议室失败:', error)
    ElMessage.error('创建会议室失败')
  } finally {
    createRoomLoading.value = false
  }
}

const deleteRoomConfirm = async (room) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除会议室"${room.roomName}"吗？删除后相关设备也将被清理。`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const response = await roomManagementApi.deleteRoom(room.id)
    if (response.code === 200) {
      ElMessage.success(response.message)
      await loadRooms()
      await loadDevices() // 刷新设备列表
    } else {
      ElMessage.error(response.message || '删除会议室失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除会议室失败:', error)
      ElMessage.error('删除会议室失败')
    }
  }
}

const editRoom = (room) => {
  // 这里可以实现编辑会议室功能
  ElMessage.info('编辑会议室功能待实现')
}

const viewRoomDevices = async (room) => {
  try {
    const response = await roomManagementApi.getRoomDevices(room.id)
    if (response.code === 200) {
      ElMessage.success(`${room.roomName}共有${response.data.length}个设备`)
      // 可以在这里显示设备详情对话框
    }
  } catch (error) {
    console.error('获取会议室设备失败:', error)
    ElMessage.error('获取会议室设备失败')
  }
}

const getRoomDeviceCount = (roomId) => {
  return devices.value.filter(device => device.roomId === roomId).length
}

const handleDeviceAction = (command) => {
  const { action, device } = command
  if (action === 'edit') {
    ElMessage.info('编辑设备功能待实现')
  } else if (action === 'delete') {
    deleteDeviceConfirm(device)
  }
}

// 显示添加设备对话框
const showAddDeviceDialog = () => {
  if (!selectedRoom.value) {
    ElMessage.warning('请先选择会议室')
    return
  }
  
  const room = rooms.value.find(r => r.id == selectedRoom.value)
  newDevice.value = {
    deviceType: '',
    deviceName: '',
    roomId: selectedRoom.value
  }
  addDeviceDialogVisible.value = true
}

// 创建设备
const createDevice = async () => {
  if (!deviceFormRef.value) return
  
  try {
    await deviceFormRef.value.validate()
    
    createDeviceLoading.value = true
    const response = await deviceApi.createDevice(newDevice.value)
    
    if (response.code === 200) {
      ElMessage.success(response.message)
      addDeviceDialogVisible.value = false
      await loadDevices() // 刷新设备列表
    } else {
      ElMessage.error(response.message || '创建设备失败')
    }
  } catch (error) {
    console.error('创建设备失败:', error)
    ElMessage.error('创建设备失败')
  } finally {
    createDeviceLoading.value = false
  }
}

// 删除设备确认
const deleteDeviceConfirm = async (device) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除设备"${device.deviceName}"吗？`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const response = await deviceApi.deleteDevice(device.id)
    if (response.code === 200) {
      ElMessage.success(response.message)
      await loadDevices() // 刷新设备列表
    } else {
      ElMessage.error(response.message || '删除设备失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除设备失败:', error)
      ElMessage.error('删除设备失败')
    }
  }
}

const filterDevices = () => {
  // 过滤逻辑在 computed 中处理
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

onMounted(async () => {
  await loadDeviceTypes() // 先加载设备类型
  await loadRooms() // 再加载会议室数据
  await loadDevices() // 最后加载设备数据
})
</script>

<style scoped>
.device-control {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 15px;
}

.header h2 {
  margin: 0;
  color: #303133;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 15px;
  flex-wrap: wrap;
}

.filter-bar {
  display: flex;
  gap: 10px;
}

.device-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.device-card {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 20px;
  background: white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  transition: box-shadow 0.3s;
}

.device-card:hover {
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.device-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
}

.device-info h3 {
  margin: 0 0 5px 0;
  font-size: 16px;
  color: #303133;
}

.device-type {
  font-size: 12px;
  color: #909399;
  background: #f4f4f5;
  padding: 2px 6px;
  border-radius: 3px;
}

.device-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.device-controls {
  margin-bottom: 15px;
}

.control-item {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  flex-wrap: wrap;
  gap: 10px;
}

.control-label {
  min-width: 60px;
  font-size: 14px;
  color: #606266;
}

.value-display {
  font-size: 12px;
  color: #909399;
  min-width: 40px;
}

.device-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #909399;
  border-top: 1px solid #f0f0f0;
  padding-top: 10px;
}

.quick-control {
  margin-top: 30px;
}

.quick-buttons {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.quick-buttons .el-button {
  display: flex;
  align-items: center;
  gap: 5px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .device-control {
    padding: 10px;
  }
  
  .header {
    flex-direction: column;
    align-items: stretch;
  }
  
  .header-actions {
    flex-direction: column;
    align-items: stretch;
  }
  
  .filter-bar {
    flex-direction: column;
  }
  
  .device-grid {
    grid-template-columns: 1fr;
  }
  
  .quick-buttons {
    flex-direction: column;
  }
}

/* 对话框样式 */
.el-dialog {
  border-radius: 8px;
}

.el-form-item {
  margin-bottom: 18px;
}

.el-checkbox-group {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.el-table {
  border-radius: 8px;
  overflow: hidden;
}

/* 设备配置样式 */
.device-config-container {
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  padding: 15px;
  background: #fafafa;
}

.device-item {
  margin-bottom: 12px;
  padding: 10px;
  background: white;
  border-radius: 4px;
  border: 1px solid #ebeef5;
  transition: all 0.3s;
}

.device-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 4px rgba(64, 158, 255, 0.1);
}

.device-item:last-child {
  margin-bottom: 0;
}

.device-info {
  margin-left: 20px;
}

.device-name {
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.device-desc {
  font-size: 12px;
  color: #909399;
  line-height: 1.4;
}

/* 复选框样式优化 */
.el-checkbox {
  width: 100%;
}

.el-checkbox__label {
  width: calc(100% - 20px);
  padding-left: 10px;
}

/* 添加设备按钮样式 */
.add-device-card {
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  min-height: 200px;
  background: #fafafa;
  transition: all 0.3s;
}

.add-device-card:hover {
  border-color: #409eff;
  background: #f0f8ff;
}

.add-device-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  width: 100%;
  padding: 20px;
  border: none;
  background: transparent;
  color: #909399;
  font-size: 14px;
}

.add-device-btn:hover {
  color: #409eff;
  background: transparent;
}

.add-device-btn .el-icon {
  font-size: 32px;
  margin-bottom: 8px;
}
</style>
