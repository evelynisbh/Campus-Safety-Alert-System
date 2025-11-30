import { createRouter, createWebHistory } from 'vue-router'
import Dashboard from '@/views/Dashboard.vue'
import Visualization from '@/views/Visualization.vue'
import Events from '@/views/Events.vue'
import Report from '@/views/Report.vue'
import Guide from '@/views/Guide.vue'
import ForumManage from '@/views/ForumManage.vue'
import ReportReview from '@/views/ReportReview.vue'
import Login from '@/views/Login.vue'
import Profile from '@/views/Profile.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: Login,
      meta: { title: '登录' }
    },
    {
      path: '/',
      name: 'dashboard',
      component: Dashboard,
      meta: { requiresAuth: true }
    },
    {
      path: '/visualization',
      name: 'visualization',
      component: Visualization,
      meta: { requiresAuth: true }
    },
    {
      path: '/events',
      name: 'events',
      component: Events,
      meta: { requiresAuth: true }
    },
    {
      path: '/statistics',
      name: 'statistics',
      component: () => import('@/views/Statistics.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/personnel',
      name: 'personnel',
      component: () => import('@/views/Personnel.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/settings',
      name: 'settings',
      component: () => import('@/views/Settings.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/report',
      name: 'report',
      component: Report,
      meta: { requiresAuth: true }
    },
    {
      path: '/guide',
      name: 'guide',
      component: Guide,
      meta: { requiresAuth: true }
    },
    {
      path: '/forum-manage',
      name: 'forum-manage',
      component: ForumManage,
      meta: { requiresAuth: true }
    },
    {
      path: '/report-review',
      name: 'report-review',
      component: ReportReview,
      meta: { requiresAuth: true }
    },
    {
      path: '/profile',
      name: 'profile',
      component: Profile,
      meta: { requiresAuth: true, title: '个人主页' }
    }
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 校园安全预警系统` : '校园安全预警系统'

  // 检查是否需要登录权限
  if (to.matched.some(record => record.meta.requiresAuth)) {
    const token = localStorage.getItem('token')
    if (!token) {
      next({
        path: '/login',
        query: { redirect: to.fullPath }
      })
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router 