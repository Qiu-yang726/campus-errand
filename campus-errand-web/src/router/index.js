import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', component: () => import('@/views/Login.vue'), meta: { public: true } },
  { path: '/register', component: () => import('@/views/Login.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('@/layout/Layout.vue'),
    redirect: '/task',
    children: [
      { path: 'task', name: '接单大厅', component: () => import('@/views/TaskHall.vue') },
      { path: 'publish', name: '发布任务', component: () => import('@/views/Publish.vue') },
      { path: 'order', name: '我的订单', component: () => import('@/views/Order.vue') },
      { path: 'runner', name: '认证审核', component: () => import('@/views/Runner.vue') },
      { path: 'wallet', name: '我的钱包', component: () => import('@/views/Wallet.vue') },
      { path: 'review', name: '评价管理', component: () => import('@/views/Review.vue') },
      { path: 'ai', name: '智能客服', component: () => import('@/views/Ai.vue') },
      { path: 'screen', name: '数据大屏', component: () => import('@/views/Screen.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 未登录统一跳转登录页，已登录访问登录/注册页自动进入首页
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.public) {
    if (token) return next('/task')
    return next()
  }
  if (!token) return next('/login')
  next()
})

export default router
