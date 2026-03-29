<template>
  <div class="register-container">
    <div class="register-wrapper">
      <div class="register-left">
        <div class="brand-section">
          <el-icon size="80" color="#fff"><VideoCamera /></el-icon>
          <h1 class="brand-title">用户注册</h1>
          <p class="brand-desc">加入我们，开启高效会议管理</p>
          <div class="benefits">
            <div class="benefit-item">
              <el-icon size="20" color="#fff"><CircleCheck /></el-icon>
              <span>免费使用所有功能</span>
            </div>
            <div class="benefit-item">
              <el-icon size="20" color="#fff"><CircleCheck /></el-icon>
              <span>随时随地预约会议室</span>
            </div>
            <div class="benefit-item">
              <el-icon size="20" color="#fff"><CircleCheck /></el-icon>
              <span>实时查看预约状态</span>
            </div>
          </div>
        </div>
      </div>
      <div class="register-right">
        <div class="register-box">
          <div class="register-header">
            <h2 class="register-title">创建账号</h2>
            <p class="register-subtitle">请填写以下信息完成注册</p>
          </div>
          <el-form :model="registerForm" :rules="rules" ref="registerFormRef" class="register-form">
            <el-form-item prop="username">
              <el-input
                v-model="registerForm.username"
                placeholder="请输入用户名"
                size="large"
              >
                <template #prefix>
                  <el-icon><User /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="registerForm.password"
                type="password"
                placeholder="请输入密码"
                size="large"
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input
                v-model="registerForm.confirmPassword"
                type="password"
                placeholder="请确认密码"
                size="large"
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item prop="realName">
              <el-input
                v-model="registerForm.realName"
                placeholder="请输入真实姓名"
                size="large"
              >
                <template #prefix>
                  <el-icon><UserFilled /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item prop="email">
              <el-input
                v-model="registerForm.email"
                placeholder="请输入邮箱"
                size="large"
              >
                <template #prefix>
                  <el-icon><Message /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item prop="phone">
              <el-input
                v-model="registerForm.phone"
                placeholder="请输入手机号"
                size="large"
              >
                <template #prefix>
                  <el-icon><Phone /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                size="large"
                class="register-button"
                :loading="loading"
                @click="handleRegister"
              >
                <span v-if="!loading">立即注册</span>
                <span v-else>注册中...</span>
              </el-button>
            </el-form-item>
            <el-form-item>
              <div class="register-footer">
                <span>已有账号？</span>
                <el-link type="primary" class="login-link" @click="$router.push('/login')">立即登录</el-link>
              </div>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import api from '../utils/api'
import { ElMessage } from 'element-plus'
import { User, Lock, UserFilled, Message, Phone, VideoCamera, CircleCheck } from '@element-plus/icons-vue'

export default {
  name: 'Register',
  components: {
    User,
    Lock,
    UserFilled,
    Message,
    Phone,
    VideoCamera,
    CircleCheck
  },
  setup() {
    const router = useRouter()
    const registerFormRef = ref()
    const loading = ref(false)
    
    const registerForm = reactive({
      username: '',
      password: '',
      confirmPassword: '',
      realName: '',
      email: '',
      phone: ''
    })
    
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== registerForm.password) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }
    
    const rules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
      ],
      confirmPassword: [
        { required: true, message: '请确认密码', trigger: 'blur' },
        { validator: validateConfirmPassword, trigger: 'blur' }
      ],
      realName: [
        { required: true, message: '请输入真实姓名', trigger: 'blur' }
      ],
      email: [
        { required: true, message: '请输入邮箱', trigger: 'blur' },
        { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
      ],
      phone: [
        { required: true, message: '请输入手机号', trigger: 'blur' },
        { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
      ]
    }
    
    const handleRegister = async () => {
      if (!registerFormRef.value) return
      
      await registerFormRef.value.validate(async (valid) => {
        if (valid) {
          loading.value = true
          try {
            const { confirmPassword, ...formData } = registerForm
            const response = await api.post('/user/register', formData)
            if (response.code === 200) {
              ElMessage.success('注册成功，请登录')
              router.push('/login')
            } else {
              ElMessage.error(response.message)
            }
          } catch (error) {
            ElMessage.error('注册失败')
          } finally {
            loading.value = false
          }
        }
      })
    }
    
    return {
      registerFormRef,
      loading,
      registerForm,
      rules,
      handleRegister
    }
  }
}
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.register-wrapper {
  display: flex;
  width: 1000px;
  max-width: 100%;
  background: #fff;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.register-left {
  flex: 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 60px 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  position: relative;
  overflow: hidden;
}

.register-left::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 70%);
  animation: pulse 15s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(-20px, -20px) scale(1.1); }
}

.brand-section {
  text-align: center;
  position: relative;
  z-index: 1;
}

.brand-section .el-icon {
  margin-bottom: 25px;
  filter: drop-shadow(0 4px 12px rgba(0, 0, 0, 0.2));
}

.brand-title {
  color: #fff;
  margin: 0 0 15px 0;
  font-size: 32px;
  font-weight: 700;
  letter-spacing: 2px;
}

.brand-desc {
  color: rgba(255, 255, 255, 0.9);
  font-size: 16px;
  margin: 0 0 40px 0;
}

.benefits {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.benefit-item {
  display: flex;
  align-items: center;
  gap: 12px;
  background: rgba(255, 255, 255, 0.15);
  padding: 12px 20px;
  border-radius: 12px;
  backdrop-filter: blur(10px);
  transition: all 0.3s;
}

.benefit-item:hover {
  background: rgba(255, 255, 255, 0.25);
  transform: translateX(5px);
}

.benefit-item span {
  color: #fff;
  font-size: 14px;
}

.register-right {
  flex: 1;
  background: #fff;
  padding: 60px 50px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.register-box {
  width: 100%;
  max-width: 420px;
  margin: 0 auto;
}

.register-header {
  text-align: center;
  margin-bottom: 35px;
}

.register-title {
  color: #333;
  margin: 0 0 10px 0;
  font-size: 28px;
  font-weight: 700;
}

.register-subtitle {
  color: #666;
  font-size: 14px;
  margin: 0;
}

.register-form {
  width: 100%;
}

:deep(.el-form-item) {
  margin-bottom: 20px;
}

:deep(.el-form-item:last-child) {
  margin-bottom: 10px;
}

:deep(.el-input__wrapper) {
  border-radius: 10px;
  padding: 12px 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
}

:deep(.el-input__wrapper:hover) {
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.15);
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.25);
}

.register-button {
  width: 100%;
  height: 50px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  transition: all 0.3s;
  margin-top: 10px;
}

.register-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

.register-button:active {
  transform: translateY(0);
}

.register-footer {
  text-align: center;
  margin-top: 20px;
}

.register-footer span {
  color: #666;
  font-size: 14px;
}

.login-link {
  font-weight: 600;
  margin-left: 5px;
}

@media (max-width: 768px) {
  .register-wrapper {
    flex-direction: column;
  }
  
  .register-left {
    padding: 40px 20px;
  }
  
  .brand-title {
    font-size: 24px;
  }
  
  .benefits {
    flex-direction: row;
    flex-wrap: wrap;
    justify-content: center;
  }
  
  .register-right {
    padding: 40px 30px;
  }
}
</style>
