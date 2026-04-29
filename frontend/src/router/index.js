import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'House' }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/users/index.vue'),
        meta: { title: '用户管理', icon: 'User', roles: ['ADMIN'] }
      },
      {
        path: 'seasons',
        name: 'Seasons',
        component: () => import('@/views/seasons/index.vue'),
        meta: { title: '赛季管理', icon: 'Calendar', roles: ['ADMIN', 'COACH'] }
      },
      {
        path: 'competitions',
        name: 'Competitions',
        component: () => import('@/views/competitions/index.vue'),
        meta: { title: '赛事管理', icon: 'Trophy', roles: ['ADMIN', 'COACH'] }
      },
      {
        path: 'teams',
        name: 'Teams',
        component: () => import('@/views/teams/index.vue'),
        meta: { title: '球队管理', icon: 'Team', roles: ['ADMIN', 'COACH'] }
      },
      {
        path: 'schedules',
        name: 'Schedules',
        component: () => import('@/views/schedules/index.vue'),
        meta: { title: '赛程管理', icon: 'Clock', roles: ['ADMIN', 'COACH'] }
      },
      {
        path: 'scores',
        name: 'Scores',
        component: () => import('@/views/scores/index.vue'),
        meta: { title: '比分录入', icon: 'Score', roles: ['ADMIN', 'REFEREE'] }
      },
      {
        path: 'notices',
        name: 'Notices',
        component: () => import('@/views/notices/index.vue'),
        meta: { title: '赛事通知', icon: 'Bell' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心', icon: 'UserFilled' }
      },
      {
        path: 'stats',
        name: 'Stats',
        component: () => import('@/views/stats/index.vue'),
        meta: { title: '数据分析', icon: 'DataAnalysis' }
      },
      {
        path: 'injuries',
        name: 'Injuries',
        component: () => import('@/views/injuries/index.vue'),
        meta: { title: '伤病管理', icon: 'MedicineBox', roles: ['ADMIN', 'COACH'] }
      },
      {
        path: 'videos',
        name: 'Videos',
        component: () => import('@/views/videos/index.vue'),
        meta: { title: '视频回放', icon: 'VideoCamera' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 棒球赛事管理平台` : '棒球赛事管理平台'
  
  const userStore = useUserStore()
  const token = userStore.token
  
  if (to.meta.requiresAuth !== false && !token) {
    next('/login')
    return
  }
  
  if (to.meta.roles && to.meta.roles.length > 0) {
    const userRole = userStore.userInfo?.roleCode
    if (!to.meta.roles.includes(userRole)) {
      next('/dashboard')
      return
    }
  }
  
  next()
})

export default router
