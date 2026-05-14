import { createRouter, createWebHistory } from 'vue-router'
import MainLayout from '../layout/MainLayout.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/LoginView.vue'),
      meta: { title: '登录' }
    },
    {
      path: '/',
      component: MainLayout,
      children: [
        {
          path: '',
          name: 'home',
          component: () => import('../views/HomeView.vue'),
          meta: { title: '首页概览' }
        },
        {
          path: 'materials',
          name: 'materials',
          component: () => import('../views/MaterialView.vue'),
          meta: { title: '课程资料库' }
        },
        {
          path: 'resources',
          name: 'resources',
          component: () => import('../views/ResourceView.vue'),
          meta: { title: '学术资源导航' }
        },
        {
          path: 'works',
          name: 'works',
          component: () => import('../views/WorkView.vue'),
          meta: { title: '优秀作品展区' }
        },
        {
          path: 'projects',
          name: 'projects',
          component: () => import('../views/ProjectListView.vue'),
          meta: { title: '项目协作空间' }
        },
        {
          path: 'projects/:id',
          name: 'project-detail',
          component: () => import('../views/ProjectDetailView.vue'),
          meta: { title: '项目详情' }
        },
        {
          path: 'opportunities',
          name: 'opportunities',
          component: () => import('../views/OpportunityView.vue'),
          meta: { title: '竞赛与实习' }
        },
        {
          path: 'audit',
          name: 'audit',
          component: () => import('../views/AuditView.vue'),
          meta: { title: '审核中心' }
        },
        {
          path: 'profile',
          name: 'profile',
          component: () => import('../views/UserProfileView.vue'),
          meta: { title: '个人中心' }
        },
        {
          path: 'notifications',
          name: 'notifications',
          component: () => import('../views/NotificationView.vue'),
          meta: { title: '消息中心' }
        },
        {
          path: 'courses',
          name: 'courses',
          component: () => import('../views/CourseListView.vue'),
          meta: { title: '课程管理' }
        },
        {
          path: 'assignments',
          name: 'assignments',
          component: () => import('../views/AssignmentListView.vue'),
          meta: { title: '作业管理' }
        },
        {
          path: 'assignments/:id',
          name: 'assignment-detail',
          component: () => import('../views/AssignmentDetailView.vue'),
          meta: { title: '作业详情' }
        }
      ]
    }
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userInfoStr = localStorage.getItem('userInfo')
  let userRole = ''
  
  if (userInfoStr) {
    try {
      const parsed = JSON.parse(userInfoStr)
      // Handle both { userInfo: {...} } and direct object structures
      const user = parsed.userInfo || parsed
      userRole = user.role
    } catch (e) {
      console.error('Error parsing user info', e)
    }
  }

  if (to.path !== '/login' && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/')
  } else if (to.path === '/audit' && userRole === 'STUDENT') {
    // Prevent students from accessing audit page
    next('/')
  } else {
    next()
  }
})

export default router
