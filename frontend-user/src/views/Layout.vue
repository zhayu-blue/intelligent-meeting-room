<template>
  <el-container class="modern-layout">
    <!-- 现代化侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '240px'" class="modern-sidebar">
      <div class="logo-container">
        <div class="logo">
          <el-icon size="32" color="#6366F1"><VideoCamera /></el-icon>
          <transition name="fade">
            <h3 v-show="!isCollapse">智能会议系统</h3>
          </transition>
        </div>
        <el-button 
          v-if="!isCollapse"
          @click="toggleCollapse" 
          class="collapse-btn"
          text
          size="small"
        >
          <el-icon><Fold /></el-icon>
        </el-button>
      </div>
      
      <el-menu
        :default-active="$route.path"
        class="modern-menu"
        router
        :collapse="isCollapse"
        background-color="transparent"
        text-color="#94a3b8"
        active-text-color="#6366F1"
      >
        <el-menu-item index="/home" class="menu-item">
          <el-icon><House /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item index="/device-monitor" class="menu-item">
          <el-icon><Monitor /></el-icon>
          <span>实时看板</span>
        </el-menu-item>
        <el-menu-item index="/rooms">
          <el-icon><OfficeBuilding /></el-icon>
          <span>会议室列表</span>
        </el-menu-item>
        <el-menu-item index="/room-recommendation">
          <el-icon><MagicStick /></el-icon>
          <span>智能推荐</span>
        </el-menu-item>
        <el-menu-item index="/data-analysis">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据统计</span>
        </el-menu-item>
        <el-menu-item index="/big-model-analysis">
          <el-icon><TrendCharts /></el-icon>
          <span>AI 分析</span>
        </el-menu-item>
        <el-menu-item index="/create-reservation">
          <el-icon><Calendar /></el-icon>
          <span>预约会议室</span>
        </el-menu-item>
        <el-menu-item index="/my-reservations" class="menu-item">
          <el-icon><List /></el-icon>
          <span>我的预约</span>
        </el-menu-item>
        <el-menu-item index="/fault-report" class="menu-item">
          <el-icon><Setting /></el-icon>
          <span>故障上报</span>
        </el-menu-item>
        <el-menu-item index="/sign-checkin" class="menu-item">
          <el-icon><FullScreen /></el-icon>
          <span>扫码签到</span>
        </el-menu-item>
        <el-menu-item index="/device-control" class="menu-item">
          <el-icon><Setting /></el-icon>
          <span>智能控制</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <!-- 主内容区 -->
    <el-container class="main-container">
      <!-- 现代化头部 -->
      <el-header class="modern-header">
        <div class="header-left">
          <el-button 
            v-if="isCollapse"
            @click="toggleCollapse" 
            class="collapse-btn"
            text
            size="small"
          >
            <el-icon><Expand /></el-icon>
          </el-button>
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ getCurrentPageTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleUserAction">
            <div class="user-profile">
              <el-avatar size="small" class="user-avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span class="username">{{ userStore.user?.realName || userStore.user?.username }}</span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人资料</el-dropdown-item>
                <el-dropdown-item command="settings">设置</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 内容区 -->
      <el-main class="modern-main">
        <div class="content-wrapper">
          <router-view />
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  VideoCamera, House, OfficeBuilding, Calendar, List, FullScreen, 
  Setting, Monitor, Fold, Expand, User, ArrowDown, MagicStick,
  DataAnalysis, TrendCharts
} from '@element-plus/icons-vue'

export default {
  name: 'Layout',
  components: {
    VideoCamera,
    House,
    OfficeBuilding,
    Calendar,
    List,
    FullScreen,
    Setting,
    Monitor,
    Fold,
    Expand,
    User,
    ArrowDown,
    MagicStick,
    DataAnalysis,
    TrendCharts
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const userStore = useUserStore()
    const isCollapse = ref(false)
    
    const toggleCollapse = () => {
      isCollapse.value = !isCollapse.value
    }
    
    const getCurrentPageTitle = computed(() => {
      const titleMap = {
        '/home': '首页',
        '/device-monitor': '实时看板',
        '/rooms': '会议室列表',
        '/room-recommendation': '智能推荐',
        '/create-reservation': '预约会议室',
        '/my-reservations': '我的预约',
        '/personal-center': '个人中心',
        '/fault-report': '故障上报',
        '/sign-checkin': '扫码签到',
        '/device-control': '智能控制'
      }
      return titleMap[route.path] || '未知页面'
    })
    
    const handleUserAction = async (command) => {
      switch (command) {
        case 'profile':
          router.push('/personal-center')
          break
        case 'settings':
          ElMessage.info('设置功能开发中')
          break
        case 'logout':
          await handleLogout()
          break
      }
    }
    
    const handleLogout = async () => {
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        userStore.logout()
        ElMessage.success('已退出登录')
        router.push('/login')
      } catch {
        // 用户取消
      }
    }
    
    return {
      isCollapse,
      userStore,
      toggleCollapse,
      getCurrentPageTitle,
      handleUserAction
    }
  }
}
</script>

<style scoped>
/* 现代化布局 */
.modern-layout {
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

/* 现代化侧边栏 */
.modern-sidebar {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-right: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow: 4px 0 20px rgba(0, 0, 0, 0.1);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
}

.logo-container {
  padding: 20px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.1);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo h3 {
  color: #1e293b;
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.collapse-btn {
  color: #64748b;
  padding: 4px;
  border-radius: 6px;
  transition: all 0.2s;
}

.collapse-btn:hover {
  background-color: #f1f5f9;
  color: #6366F1;
}

/* 现代化菜单 */
.modern-menu {
  border: none;
  padding: 12px 8px;
}

.menu-item {
  margin: 4px 0;
  border-radius: 12px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  height: 48px;
  line-height: 48px;
}

.menu-item:hover {
  background-color: #f8fafc !important;
  transform: translateX(4px);
}

.menu-item.is-active {
  background: linear-gradient(135deg, #6366F1 0%, #8b5cf6 100%) !important;
  color: white !important;
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.3);
}

.menu-item.is-active .el-icon {
  color: white !important;
}

/* 主容器 */
.main-container {
  background: #f8fafc;
}

/* 现代化头部 */
.modern-header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(148, 163, 184, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.breadcrumb {
  font-size: 14px;
}

.breadcrumb :deep(.el-breadcrumb__item) {
  color: #64748b;
}

.breadcrumb :deep(.el-breadcrumb__item.is-link) {
  color: #6366F1;
}

.breadcrumb :deep(.el-breadcrumb__item:last-child) {
  color: #1e293b;
  font-weight: 500;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 16px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  background: #f8fafc;
}

.user-profile:hover {
  background: #f1f5f9;
}

.user-avatar {
  background: linear-gradient(135deg, #6366F1 0%, #8b5cf6 100%);
  color: white;
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
}

.dropdown-icon {
  font-size: 12px;
  color: #64748b;
  transition: transform 0.2s;
}

/* 现代化主内容区 */
.modern-main {
  padding: 0;
  background: #f8fafc;
}

.content-wrapper {
  padding: 24px;
  min-height: calc(100vh - 60px);
}

/* 动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .modern-sidebar {
    position: fixed;
    z-index: 1000;
    height: 100vh;
  }
  
  .main-container {
    margin-left: 0;
  }
  
  .content-wrapper {
    padding: 16px;
  }
  
  .modern-header {
    padding: 0 16px;
  }
  
  .username {
    display: none;
  }
}

/* Element Plus 覆盖样式 */
:deep(.el-menu--collapse) {
  width: 64px;
}

:deep(.el-menu-item) {
  font-size: 14px;
  font-weight: 500;
}

:deep(.el-menu-item .el-icon) {
  font-size: 18px;
}

:deep(.el-dropdown-menu__item) {
  font-size: 14px;
  padding: 8px 16px;
}

:deep(.el-breadcrumb__separator) {
  color: #cbd5e1;
}
</style>
