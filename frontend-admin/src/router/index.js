import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Layout from '../views/Layout.vue'
import Dashboard from '../views/Dashboard.vue'
import RoomManagement from '../views/RoomManagement.vue'
import DeviceManagement from '../views/DeviceManagement.vue'
import ReservationManagement from '../views/ReservationManagement.vue'
import UserManagement from '../views/UserManagement.vue'
import BigModelAnalysis from '../views/BigModelAnalysis.vue'
import { useUserStore } from '../stores/user'

const routes = [
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/',
    component: Layout,
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: Dashboard
      },
      {
        path: 'analysis',
        name: 'BigModelAnalysis',
        component: BigModelAnalysis
      },
      {
        path: 'rooms',
        name: 'RoomManagement',
        component: RoomManagement
      },
      {
        path: 'devices',
        name: 'DeviceManagement',
        component: DeviceManagement
      },
      {
        path: 'reservations',
        name: 'ReservationManagement',
        component: ReservationManagement
      },
      {
        path: 'users',
        name: 'UserManagement',
        component: UserManagement
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next('/login')
  } else {
    next()
  }
})

export default router
