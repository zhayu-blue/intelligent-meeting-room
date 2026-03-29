import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('../views/Home.vue')
      },
      {
        path: 'rooms',
        name: 'RoomList',
        component: () => import('../views/RoomList.vue')
      },
      {
        path: 'room-recommendation',
        name: 'RoomRecommendation',
        component: () => import('../views/RoomRecommendation.vue')
      },
      {
        path: 'big-model-analysis',
        name: 'BigModelAnalysis',
        component: () => import('../views/BigModelAnalysis.vue'),
        meta: { title: '大模型分析', requiresAuth: true }
      },
      {
        path: 'data-analysis',
        name: 'DataAnalysis',
        component: () => import('../views/DataAnalysis.vue'),
        meta: { title: '数据统计分析', requiresAuth: true }
      },
      {
        path: 'create-reservation',
        name: 'CreateReservation',
        component: () => import('../views/CreateReservation.vue')
      },
      {
        path: 'my-reservations',
        name: 'MyReservations',
        component: () => import('../views/MyReservations.vue')
      },
      {
        path: '/personal-center',
        name: 'PersonalCenter',
        component: () => import('../views/PersonalCenter.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: '/fault-report',
        name: 'FaultReport',
        component: () => import('../views/FaultReport.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: 'sign-checkin',
        name: 'SignCheckIn',
        component: () => import('../views/SignCheckIn.vue')
      },
      {
        path: 'device-control',
        name: 'DeviceControl',
        component: () => import('../views/DeviceControl.vue')
      },
      {
        path: 'device-monitor',
        name: 'DeviceMonitor',
        component: () => import('../views/DeviceMonitor.vue')
      },
      ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    redirect: '/home'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
