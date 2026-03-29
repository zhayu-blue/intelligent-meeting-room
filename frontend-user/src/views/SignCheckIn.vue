<template>
  <div class="sign-checkin">
    <el-card>
      <template #header>
        <span>扫码签到</span>
      </template>
      
      <div class="scan-guide">
        <el-icon size="60" color="#409EFF"><FullScreen /></el-icon>
        <h3>请使用会议室预约人展示的二维码进行签到</h3>
        <p>扫描二维码或手动输入 Token 完成签到</p>
      </div>

      <el-form :model="form" label-width="100px">
        <el-form-item label="二维码 Token">
          <el-input
            v-model="form.token"
            placeholder="请输入二维码下方的 token 或扫描二维码"
            clearable
            size="large"
          >
            <template #append>
              <el-button @click="handleSign" :loading="loading" type="primary">
                签到
              </el-button>
            </template>
          </el-input>
        </el-form-item>
        
        <el-form-item label="姓名">
          <el-input
            v-model="form.name"
            placeholder="请输入您的姓名"
            clearable
            size="large"
          />
        </el-form-item>
        
        <el-form-item label="手机号">
          <el-input
            v-model="form.phone"
            placeholder="请输入您的手机号"
            clearable
            size="large"
          />
        </el-form-item>
      </el-form>

      <div v-if="signResult" :class="['result-box', signResult.success ? 'success' : 'error']">
        <el-result
          :icon="signResult.success ? 'success' : 'error'"
          :title="signResult.success ? '签到成功' : '签到失败'"
          :sub-title="signResult.message"
        />
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import api from '../utils/api'
import { ElMessage } from 'element-plus'
import { FullScreen } from '@element-plus/icons-vue'

export default {
  name: 'SignCheckIn',
  components: {
    FullScreen
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const form = ref({
      token: '',
      name: '',
      phone: ''
    })
    const loading = ref(false)
    const signResult = ref(null)

    onMounted(() => {
      if (route.query.token) {
        form.value.token = route.query.token
        ElMessage.success('已自动填充二维码信息，请填写姓名和手机号完成签到')
      }
    })

    const handleSign = async () => {
      if (!form.value.token) {
        ElMessage.warning('请输入二维码 Token')
        return
      }
      
      if (!form.value.name) {
        ElMessage.warning('请输入姓名')
        return
      }
      
      if (!form.value.phone) {
        ElMessage.warning('请输入手机号')
        return
      }

      loading.value = true
      signResult.value = null

      try {
        const response = await api.post('/qr/sign-attendee', {
          token: form.value.token,
          name: form.value.name,
          phone: form.value.phone
        })

        if (response.code === 200) {
          signResult.value = {
            success: response.data.success,
            message: response.data.message
          }

          if (response.data.success) {
            ElMessage.success('签到成功！')
            form.value.token = ''
            form.value.name = ''
            form.value.phone = ''
          } else {
            ElMessage.error(response.data.message)
          }
        } else {
          ElMessage.error(response.message || '签到失败')
        }
      } catch (error) {
        ElMessage.error('签到失败，请重试')
      } finally {
        loading.value = false
      }
    }

    return {
      form,
      loading,
      signResult,
      handleSign
    }
  }
}
</script>

<style scoped>
.sign-checkin {
  padding: 20px;
}

:deep(.el-card__header) {
  background: #f5f7fa;
  border-bottom: 1px solid #e4e7ed;
}

.scan-guide {
  text-align: center;
  padding: 30px 20px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 30px;
}

.scan-guide h3 {
  margin: 15px 0 10px;
  color: #333;
  font-size: 18px;
}

.scan-guide p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.result-box {
  margin-top: 20px;
  padding: 20px;
  border-radius: 8px;
}

.result-box.success {
  background-color: #f0f9ff;
  border: 1px solid #d6e4ff;
}

.result-box.error {
  background-color: #fef0f0;
  border: 1px solid #fde2e2;
}
</style>
