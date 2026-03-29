<template>
  <div class="device-management">
    <div class="header">
      <h2>设备管理</h2>
      <el-button type="primary" @click="showCreateDialog">添加设备</el-button>
    </div>
    
    <el-table :data="devices" style="width: 100%">
      <el-table-column prop="deviceName" label="设备名称" />
      <el-table-column prop="deviceType" label="设备类型">
        <template #default="scope">
          <el-tag>{{ getDeviceTypeName(scope.row.deviceType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="roomName" label="所属会议室" />
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
            {{ scope.row.status === 1 ? '开启' : '关闭' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="online" label="在线状态">
        <template #default="scope">
          <el-tag :type="scope.row.online === 1 ? 'success' : 'info'">
            {{ scope.row.online === 1 ? '在线' : '离线' }}
          </el-tag>
          <el-button 
            v-if="scope.row.online === 0"
            type="success" 
            size="small" 
            @click="setDeviceOnline(scope.row)"
            style="margin-left: 8px;"
          >
            设为在线
          </el-button>
          <el-button 
            v-if="scope.row.online === 1"
            type="warning" 
            size="small" 
            @click="setDeviceOffline(scope.row)"
            style="margin-left: 8px;"
          >
            设为离线
          </el-button>
        </template>
      </el-table-column>
      <el-table-column label="设备图片">
        <template #default="scope">
          <img v-if="scope.row.imageUrl" :src="scope.row.imageUrl" style="width: 50px; height: 50px; object-fit: cover;" />
          <span v-else style="color: #909399;">无图片</span>
        </template>
      </el-table-column>
      <el-table-column label="操作">
        <template #default="scope">
          <el-button type="primary" size="small" @click="editDevice(scope.row)">
            编辑
          </el-button>
          <el-button type="danger" size="small" @click="deleteDevice(scope.row)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 添加/编辑对话框 -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="600px"
    >
      <el-form :model="deviceForm" :rules="rules" ref="deviceFormRef" label-width="100px">
        <el-form-item label="设备名称" prop="deviceName">
          <el-input v-model="deviceForm.deviceName" />
        </el-form-item>
        <el-form-item label="设备类型" prop="deviceType">
          <el-select v-model="deviceForm.deviceType" placeholder="请选择设备类型" style="width: 100%">
            <el-option 
              v-for="type in deviceTypes" 
              :key="type.value" 
              :label="type.label" 
              :value="type.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="所属会议室" prop="roomId">
          <el-select v-model="deviceForm.roomId" placeholder="请选择会议室" style="width: 100%">
            <el-option 
              v-for="room in rooms" 
              :key="room.id" 
              :label="room.roomName" 
              :value="room.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="设备图片">
          <el-upload
            class="avatar-uploader"
            action="/api/upload/image"
            :show-file-list="false"
            :on-success="handleImageSuccess"
            :before-upload="beforeImageUpload"
          >
            <img v-if="deviceForm.imageUrl" :src="deviceForm.imageUrl" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div style="margin-top: 8px; color: #909399; font-size: 12px;">
            支持jpg、png格式，文件大小不超过2MB
          </div>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="deviceForm.status">
            <el-radio :label="1">开启</el-radio>
            <el-radio :label="0">关闭</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import api from '../utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'DeviceManagement',
  setup() {
    const devices = ref([])
    const rooms = ref([])
    const dialogVisible = ref(false)
    const loading = ref(false)
    const isEdit = ref(false)
    const deviceFormRef = ref()
    
    const deviceForm = reactive({
      id: null,
      deviceName: '',
      deviceType: '',
      roomId: null,
      imageUrl: '', // 设备图片
      status: 1
    })
    
    // 设备类型选项
    const deviceTypes = ref([
      { value: 'light', label: '灯光' },
      { value: 'projector', label: '投影仪' },
      { value: 'whiteboard', label: '白板' },
      { value: 'ac', label: '空调' },
      { value: 'curtain', label: '窗帘' }
    ])
    
    const rules = {
      deviceName: [
        { required: true, message: '请输入设备名称', trigger: 'blur' }
      ],
      deviceType: [
        { required: true, message: '请选择设备类型', trigger: 'change' }
      ],
      roomId: [
        { required: true, message: '请选择会议室', trigger: 'change' }
      ]
    }
    
    const dialogTitle = ref('添加设备')
    
    // 图片上传相关函数
    const handleImageSuccess = (response) => {
      if (response.code === 200) {
        deviceForm.imageUrl = response.data.url
        ElMessage.success('图片上传成功')
      } else {
        ElMessage.error('图片上传失败')
      }
    }
    
    const beforeImageUpload = (file) => {
      const isJPG = file.type === 'image/jpeg'
      const isPNG = file.type === 'image/png'
      const isLt2M = file.size / 1024 / 1024 < 2
      
      if (!isJPG && !isPNG) {
        ElMessage.error('上传图片只能是 JPG 或 PNG 格式!')
        return false
      }
      if (!isLt2M) {
        ElMessage.error('上传图片大小不能超过 2MB!')
        return false
      }
      return true
    }
    
    // 获取设备类型名称
    const getDeviceTypeName = (type) => {
      const typeMap = {
        'light': '灯光',
        'projector': '投影仪',
        'whiteboard': '白板',
        'ac': '空调',
        'curtain': '窗帘'
      }
      return typeMap[type] || type
    }
    
    // 加载设备列表
    const loadDevices = async () => {
      try {
        const response = await api.get('/device/list')
        if (response.code === 200) {
          devices.value = response.data
        }
      } catch (error) {
        ElMessage.error('加载设备列表失败')
      }
    }
    
    // 加载会议室列表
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
    
    // 显示创建对话框
    const showCreateDialog = () => {
      isEdit.value = false
      dialogTitle.value = '添加设备'
      resetForm()
      dialogVisible.value = true
    }
    
    // 编辑设备
    const editDevice = (device) => {
      isEdit.value = true
      dialogTitle.value = '编辑设备'
      // 只复制需要的字段，避免复制deviceTypeName等显示字段
      Object.assign(deviceForm, {
        id: device.id,
        deviceName: device.deviceName,
        deviceType: device.deviceType,
        roomId: device.roomId,
        imageUrl: device.imageUrl || '',
        status: device.status
      })
      dialogVisible.value = true
    }
    
    // 删除设备
    const deleteDevice = (device) => {
      ElMessageBox.confirm(
        `确定要删除设备 "${device.deviceName}" 吗？`,
        '确认删除',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
        }
      ).then(async () => {
        try {
          const response = await api.delete(`/device/${device.id}`)
          if (response.code === 200) {
            ElMessage.success('删除成功')
            loadDevices()
          } else {
            ElMessage.error(response.message)
          }
        } catch (error) {
          ElMessage.error('删除失败')
        }
      })
    }
    
    // 设置设备在线
    const setDeviceOnline = async (device) => {
      try {
        const response = await api.put(`/device/${device.id}/online`)
        if (response.code === 200) {
          ElMessage.success('设备已设置为在线')
          loadDevices() // 重新加载设备列表
        } else {
          ElMessage.error(response.message || '设置失败')
        }
      } catch (error) {
        ElMessage.error('设置设备在线失败')
      }
    }
    
    // 设置设备离线
    const setDeviceOffline = async (device) => {
      try {
        const response = await api.put(`/device/${device.id}/offline`)
        if (response.code === 200) {
          ElMessage.success('设备已设置为离线')
          loadDevices() // 重新加载设备列表
        } else {
          ElMessage.error(response.message || '设置失败')
        }
      } catch (error) {
        ElMessage.error('设置设备离线失败')
      }
    }
    
    // 提交表单
    const handleSubmit = () => {
      deviceFormRef.value.validate(async (valid) => {
        if (valid) {
          try {
            loading.value = true
            
            const url = isEdit.value ? `/device/${deviceForm.id}` : '/device'
            const method = isEdit.value ? 'put' : 'post'
            
            const response = await api[method](url, deviceForm)
            
            if (response.code === 200) {
              ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
              dialogVisible.value = false
              loadDevices()
            } else {
              ElMessage.error(response.message)
            }
          } catch (error) {
            ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
          } finally {
            loading.value = false
          }
        }
      })
    }
    
    const resetForm = () => {
      Object.assign(deviceForm, {
        id: null,
        deviceName: '',
        deviceType: '',
        roomId: null,
        imageUrl: '', // 设备图片
        status: 1
      })
    }
    
    onMounted(() => {
      loadDevices()
      loadRooms()
    })
    
    return {
      devices,
      rooms,
      dialogVisible,
      loading,
      isEdit,
      deviceFormRef,
      deviceForm,
      rules,
      dialogTitle,
      deviceTypes,
      handleImageSuccess,
      beforeImageUpload,
      getDeviceTypeName,
      showCreateDialog,
      editDevice,
      deleteDevice,
      setDeviceOnline,
      setDeviceOffline,
      handleSubmit
    }
  }
}
</script>

<style scoped>
.device-management h2 {
  margin-bottom: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.avatar-uploader .avatar {
  width: 178px;
  height: 178px;
  display: block;
}

.avatar-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
  line-height: 178px;
}
</style>
