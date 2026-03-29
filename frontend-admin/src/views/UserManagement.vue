<template>
  <div class="user-management">
    <div class="page-header">
      <h2>用户管理</h2>
      <div class="header-actions">
        <el-button type="primary" @click="showAddUserDialog">
          <el-icon><Plus /></el-icon>
          添加用户
        </el-button>
        <el-button @click="refreshUsers">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>
    
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-input
            v-model="searchQuery"
            placeholder="搜索用户名、姓名、邮箱"
            clearable
            @input="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-col>
        <el-col :span="4">
          <el-select v-model="roleFilter" placeholder="筛选角色" clearable @change="handleSearch">
            <el-option label="全部角色" value="" />
            <el-option label="普通用户" :value="0" />
            <el-option label="管理员" :value="1" />
            <el-option label="超级管理员" :value="2" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-select v-model="statusFilter" placeholder="筛选状态" clearable @change="handleSearch">
            <el-option label="全部状态" value="" />
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-col>
      </el-row>
    </div>
    
    <!-- 用户表格 -->
    <el-table 
      :data="filteredUsers" 
      style="width: 100%" 
      v-loading="loading"
      stripe
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" />
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" min-width="120" />
      <el-table-column prop="realName" label="真实姓名" min-width="120" />
      <el-table-column prop="email" label="邮箱" min-width="180" />
      <el-table-column prop="phone" label="手机号" min-width="120" />
      <el-table-column prop="userType" label="用户类型" width="100">
        <template #default="scope">
          <el-tag :type="getRoleTagType(scope.row.userType)">
            {{ getRoleText(scope.row.userType) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="80">
        <template #default="scope">
          <el-switch
            v-model="scope.row.status"
            :active-value="1"
            :inactive-value="0"
            @change="toggleUserStatus(scope.row)"
            :disabled="scope.row.userType === 2"
          />
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="注册时间" width="180">
        <template #default="scope">
          {{ formatDateTime(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button
            type="primary"
            size="small"
            @click="editUser(scope.row)"
            :disabled="scope.row.userType === 2 && currentUser?.userType !== 2"
          >
            编辑
          </el-button>
          <el-dropdown @command="(command) => handleUserAction(command, scope.row)">
            <el-button type="primary" size="small">
              更多<el-icon><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="change-role" :disabled="scope.row.userType === 2">
                  修改角色
                </el-dropdown-item>
                <el-dropdown-item command="reset-password">
                  重置密码
                </el-dropdown-item>
                <el-dropdown-item command="delete" divided :disabled="scope.row.userType === 2">
                  删除用户
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 批量操作 -->
    <div class="batch-actions" v-if="selectedUsers.length > 0">
      <span>已选择 {{ selectedUsers.length }} 个用户</span>
      <el-button @click="batchToggleStatus(0)" size="small">批量禁用</el-button>
      <el-button @click="batchToggleStatus(1)" size="small">批量启用</el-button>
      <el-button @click="batchDelete" type="danger" size="small">批量删除</el-button>
    </div>
    
    <!-- 添加/编辑用户对话框 -->
    <el-dialog 
      v-model="userDialogVisible" 
      :title="isEdit ? '编辑用户' : '添加用户'"
      width="600px"
      @close="resetUserForm"
    >
      <el-form :model="userForm" :rules="userFormRules" ref="userFormRef" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="userForm.realName" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="userForm.phone" />
        </el-form-item>
        <el-form-item label="用户类型" prop="userType">
          <el-select v-model="userForm.userType" :disabled="!canEditRole">
            <el-option label="普通用户" :value="0" />
            <el-option label="管理员" :value="1" />
            <el-option label="超级管理员" :value="2" v-if="currentUser?.userType === 2" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="userForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!isEdit">
          <el-input v-model="userForm.password" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="userDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveUser" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
    
    <!-- 修改角色对话框 -->
    <el-dialog v-model="roleDialogVisible" title="修改用户角色" width="400px">
      <el-form :model="roleForm" label-width="100px">
        <el-form-item label="当前角色">
          <el-tag :type="getRoleTagType(roleForm.currentUserType)">
            {{ getRoleText(roleForm.currentUserType) }}
          </el-tag>
        </el-form-item>
        <el-form-item label="新角色">
          <el-select v-model="roleForm.newUserType">
            <el-option label="普通用户" :value="0" />
            <el-option label="管理员" :value="1" />
            <el-option label="超级管理员" :value="2" v-if="currentUser?.userType === 2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="updateUserRole" :loading="updating">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import api from '../utils/api'
import { useUserStore } from '../stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'UserManagement',
  setup() {
    const userStore = useUserStore()
    const users = ref([])
    const loading = ref(false)
    const saving = ref(false)
    const updating = ref(false)
    const selectedUsers = ref([])
    
    // 搜索和筛选
    const searchQuery = ref('')
    const roleFilter = ref('')
    const statusFilter = ref('')
    
    // 对话框状态
    const userDialogVisible = ref(false)
    const roleDialogVisible = ref(false)
    const isEdit = ref(false)
    
    // 表单数据
    const userForm = ref({
      id: null,
      username: '',
      realName: '',
      email: '',
      phone: '',
      userType: 0,
      status: 1,
      password: ''
    })
    
    const roleForm = ref({
      userId: null,
      currentUserType: 0,
      newUserType: 0
    })
    
    // 表单验证规则
    const userFormRules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
      ],
      realName: [
        { required: true, message: '请输入真实姓名', trigger: 'blur' }
      ],
      email: [
        { required: true, message: '请输入邮箱', trigger: 'blur' },
        { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
      ]
    }
    
    const userFormRef = ref(null)
    
    // 计算属性
    const currentUser = computed(() => userStore.user)
    const canEditRole = computed(() => {
      return currentUser.value?.userType === 2 || (isEdit.value && currentUser.value?.userType === 1)
    })
    
    const filteredUsers = computed(() => {
      let filtered = users.value
      
      // 搜索过滤
      if (searchQuery.value) {
        const query = searchQuery.value.toLowerCase()
        filtered = filtered.filter(user => 
          user.username?.toLowerCase().includes(query) ||
          user.realName?.toLowerCase().includes(query) ||
          user.email?.toLowerCase().includes(query)
        )
      }
      
      // 角色过滤
      if (roleFilter.value !== '') {
        filtered = filtered.filter(user => user.userType === roleFilter.value)
      }
      
      // 状态过滤
      if (statusFilter.value !== '') {
        filtered = filtered.filter(user => user.status === statusFilter.value)
      }
      
      return filtered
    })
    
    // 工具方法
    const formatDateTime = (dateTime) => {
      if (!dateTime) return '-'
      return new Date(dateTime).toLocaleString('zh-CN')
    }
    
    const getRoleText = (userType) => {
      const roleMap = {
        0: '普通用户',
        1: '管理员',
        2: '超级管理员'
      }
      return roleMap[userType] || '未知'
    }
    
    const getRoleTagType = (userType) => {
      const typeMap = {
        0: 'primary',
        1: 'warning',
        2: 'danger'
      }
      return typeMap[userType] || 'info'
    }
    
    // 数据加载
    const loadUsers = async () => {
      loading.value = true
      try {
        console.log('正在加载用户列表...')
        const response = await api.get('/user/list')
        console.log('用户列表响应:', response)
        
        if (response.code === 200) {
          users.value = response.data || []
          ElMessage.success(`加载了 ${users.value.length} 个用户`)
        } else {
          ElMessage.error(response.message || '加载用户列表失败')
        }
      } catch (error) {
        console.error('加载用户列表错误:', error)
        ElMessage.error(error.message || '加载用户列表失败')
        
        // 如果API调用失败，使用模拟数据作为备选
        const mockUsers = [
          {
            id: 1,
            username: 'admin',
            realName: '系统管理员',
            email: 'admin@example.com',
            phone: '13800138000',
            userType: 2,
            status: 1,
            createTime: new Date().toISOString()
          }
        ]
        users.value = mockUsers
        ElMessage.warning('使用模拟数据')
      } finally {
        loading.value = false
      }
    }
    
    const refreshUsers = () => {
      loadUsers()
    }
    
    // 搜索处理
    const handleSearch = () => {
      // 搜索逻辑在计算属性中处理
    }
    
    // 选择处理
    const handleSelectionChange = (selection) => {
      selectedUsers.value = selection
    }
    
    // 用户状态切换
    const toggleUserStatus = async (user) => {
      try {
        const action = user.status === 1 ? '启用' : '禁用'
        await ElMessageBox.confirm(`确定要${action}用户 ${user.realName} 吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        console.log('更新用户状态:', user)
        
        const response = await api.put('/user/update-status', {
          id: user.id,
          status: user.status
        })
        
        if (response.code === 200) {
          ElMessage.success(`${action}成功`)
        } else {
          // 恢复原状态
          user.status = user.status === 1 ? 0 : 1
          ElMessage.error(response.message || `${action}失败`)
        }
      } catch (error) {
        if (error !== 'cancel') {
          // 恢复原状态
          user.status = user.status === 1 ? 0 : 1
          console.error('更新用户状态错误:', error)
          ElMessage.error(error.message || '操作失败')
        }
      }
    }
    
    // 批量操作
    const batchToggleStatus = async (status) => {
      if (selectedUsers.value.length === 0) return
      
      try {
        const action = status === 1 ? '启用' : '禁用'
        await ElMessageBox.confirm(`确定要${action}选中的 ${selectedUsers.value.length} 个用户吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const promises = selectedUsers.value.map(user => 
          api.put('/user/update-status', { id: user.id, status })
        )
        
        await Promise.all(promises)
        
        // 更新本地数据
        selectedUsers.value.forEach(user => {
          user.status = status
        })
        
        ElMessage.success(`批量${action}成功`)
        selectedUsers.value = []
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error.message || '批量操作失败')
        }
      }
    }
    
    const batchDelete = async () => {
      if (selectedUsers.value.length === 0) return
      
      try {
        await ElMessageBox.confirm(`确定要删除选中的 ${selectedUsers.value.length} 个用户吗？此操作不可恢复！`, '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        // 这里需要实现批量删除的API
        ElMessage.info('批量删除功能待实现')
      } catch (error) {
        // 用户取消
      }
    }
    
    // 用户表单操作
    const showAddUserDialog = () => {
      isEdit.value = false
      resetUserForm()
      userDialogVisible.value = true
    }
    
    const editUser = (user) => {
      isEdit.value = true
      userForm.value = { ...user }
      userDialogVisible.value = true
    }
    
    const resetUserForm = () => {
      userForm.value = {
        id: null,
        username: '',
        realName: '',
        email: '',
        phone: '',
        userType: 0,
        status: 1,
        password: ''
      }
      if (userFormRef.value) {
        userFormRef.value.resetFields()
      }
    }
    
    const saveUser = async () => {
      if (!userFormRef.value) return
      
      try {
        await userFormRef.value.validate()
        
        saving.value = true
        
        let response
        if (isEdit.value) {
          // 编辑用户
          response = await api.put('/user/update-info', {
            userId: userForm.value.id,
            realName: userForm.value.realName,
            email: userForm.value.email,
            phone: userForm.value.phone
          })
        } else {
          // 添加用户
          response = await api.post('/user/register', userForm.value)
        }
        
        if (response.code === 200) {
          ElMessage.success(isEdit.value ? '编辑成功' : '添加成功')
          userDialogVisible.value = false
          loadUsers()
        } else {
          ElMessage.error(response.message || '操作失败')
        }
      } catch (error) {
        console.error('保存用户错误:', error)
        ElMessage.error(error.message || '操作失败')
      } finally {
        saving.value = false
      }
    }
    
    // 用户操作处理
    const handleUserAction = async (command, user) => {
      switch (command) {
        case 'change-role':
          showRoleDialog(user)
          break
        case 'reset-password':
          resetUserPassword(user)
          break
        case 'delete':
          deleteUser(user)
          break
      }
    }
    
    // 角色管理
    const showRoleDialog = (user) => {
      roleForm.value = {
        userId: user.id,
        currentUserType: user.userType,
        newUserType: user.userType
      }
      roleDialogVisible.value = true
    }
    
    const updateUserRole = async () => {
      try {
        if (roleForm.value.newUserType === roleForm.value.currentUserType) {
          ElMessage.warning('角色没有变化')
          return
        }
        
        updating.value = true
        
        const response = await api.put('/user/update-role', {
          id: roleForm.value.userId,
          userType: roleForm.value.newUserType
        })
        
        if (response.code === 200) {
          ElMessage.success('角色修改成功')
          roleDialogVisible.value = false
          loadUsers()
        } else {
          ElMessage.error(response.message || '角色修改失败')
        }
      } catch (error) {
        console.error('修改角色错误:', error)
        ElMessage.error(error.message || '角色修改失败')
      } finally {
        updating.value = false
      }
    }
    
    // 重置密码
    const resetUserPassword = async (user) => {
      try {
        await ElMessageBox.confirm(`确定要重置用户 ${user.realName} 的密码为 123456 吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        // 这里需要实现重置密码的API
        ElMessage.info('重置密码功能待实现')
      } catch (error) {
        // 用户取消
      }
    }
    
    // 删除用户
    const deleteUser = async (user) => {
      try {
        await ElMessageBox.confirm(`确定要删除用户 ${user.realName} 吗？此操作不可恢复！`, '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        // 这里需要实现删除用户的API
        ElMessage.info('删除用户功能待实现')
      } catch (error) {
        // 用户取消
      }
    }
    
    onMounted(() => {
      loadUsers()
    })
    
    return {
      // 数据
      users,
      loading,
      saving,
      updating,
      selectedUsers,
      searchQuery,
      roleFilter,
      statusFilter,
      userDialogVisible,
      roleDialogVisible,
      isEdit,
      userForm,
      roleForm,
      userFormRules,
      userFormRef,
      currentUser,
      canEditRole,
      filteredUsers,
      
      // 方法
      formatDateTime,
      getRoleText,
      getRoleTagType,
      loadUsers,
      refreshUsers,
      handleSearch,
      handleSelectionChange,
      toggleUserStatus,
      batchToggleStatus,
      batchDelete,
      showAddUserDialog,
      editUser,
      resetUserForm,
      saveUser,
      handleUserAction,
      showRoleDialog,
      updateUserRole,
      resetUserPassword,
      deleteUser
    }
  }
}
</script>

<style scoped>
.user-management {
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
  color: #333;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.search-bar {
  margin-bottom: 20px;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.el-table {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.batch-actions {
  margin-top: 20px;
  padding: 15px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  gap: 15px;
}

.batch-actions span {
  color: #666;
  font-weight: 500;
}

.el-dialog .el-form {
  padding: 0 20px;
}

.el-tag {
  font-weight: 500;
}

.el-switch {
  --el-switch-on-color: #67c23a;
  --el-switch-off-color: #f56c6c;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
  
  .header-actions {
    width: 100%;
    justify-content: flex-end;
  }
  
  .search-bar .el-row {
    --el-row-gutter: 10px;
  }
  
  .search-bar .el-col {
    margin-bottom: 10px;
  }
}

/* 表格样式优化 */
.el-table .el-table__header-wrapper th {
  background-color: #f5f7fa;
  color: #606266;
  font-weight: 600;
}

.el-table .el-table__row:hover {
  background-color: #f5f7fa;
}

/* 对话框样式 */
.el-dialog__header {
  padding: 20px 20px 10px;
  border-bottom: 1px solid #e4e7ed;
}

.el-dialog__body {
  padding: 20px;
}

.el-dialog__footer {
  padding: 10px 20px 20px;
  border-top: 1px solid #e4e7ed;
}

/* 按钮样式 */
.el-button + .el-button {
  margin-left: 10px;
}

/* 下拉菜单样式 */
.el-dropdown-menu__item {
  padding: 8px 16px;
}

.el-dropdown-menu__item.is-disabled {
  color: #c0c4cc;
}

/* 表单项间距 */
.el-form-item {
  margin-bottom: 20px;
}

.el-form-item:last-child {
  margin-bottom: 0;
}

/* 加载状态 */
.el-loading-mask {
  background-color: rgba(255, 255, 255, 0.8);
}

/* 选择框样式 */
.el-table .el-checkbox {
  --el-checkbox-font-size: 14px;
}

/* 状态开关样式 */
.el-switch.is-disabled .el-switch__core {
  cursor: not-allowed;
  opacity: 0.6;
}

/* 角色标签颜色 */
.el-tag--primary {
  --el-tag-bg-color: #e1f3ff;
  --el-tag-border-color: #b3d8ff;
  --el-tag-text-color: #409eff;
}

.el-tag--warning {
  --el-tag-bg-color: #fdf6ec;
  --el-tag-border-color: #f5dab1;
  --el-tag-text-color: #e6a23c;
}

.el-tag--danger {
  --el-tag-bg-color: #fef0f0;
  --el-tag-border-color: #fbc4c4;
  --el-tag-text-color: #f56c6c;
}
</style>
