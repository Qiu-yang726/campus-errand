<template>
  <el-container style="min-height: 100vh">
    <el-aside width="210px" style="background:#1f2d3d">
      <div class="logo">帮帮跑 · 校园跑腿</div>
      <el-menu :default-active="$route.path" router background-color="#1f2d3d"
               text-color="#bfcbd9" active-text-color="#409eff">
        <el-menu-item v-for="m in menus" :key="m.path" :index="m.path">
          <el-icon><component :is="m.icon" /></el-icon>
          <span>{{ m.name }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span>{{ $route.name }}</span>
        <div class="right">
          <el-tag size="small" type="success">{{ roleName }}</el-tag>
          <span style="margin:0 12px">{{ user.realName }}</span>
          <el-button link type="primary" @click="onLogout">退出</el-button>
        </div>
      </el-header>
      <el-main style="padding:0">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import user, { clearLogin } from '@/store/user'
import { logout } from '@/api'

const router = useRouter()

const ALL = {
  hall: { path: '/task', name: '接单大厅', icon: 'List' },
  publish: { path: '/publish', name: '发布任务', icon: 'EditPen' },
  orders: { path: '/order', name: '我的订单', icon: 'Tickets' },
  order: { path: '/order', name: '订单管理', icon: 'Tickets' },
  wallet: { path: '/wallet', name: '我的钱包', icon: 'Wallet' },
  review: { path: '/review', name: '评价管理', icon: 'Star' },
  ai: { path: '/ai', name: '智能客服', icon: 'ChatDotRound' },
  cert: { path: '/runner', name: '我的认证', icon: 'Postcard' },
  runner: { path: '/runner', name: '认证审核', icon: 'Postcard' },
  task: { path: '/task', name: '任务管理', icon: 'List' },
  screen: { path: '/screen', name: '数据大屏', icon: 'DataLine' },
  user: { path: '/runner', name: '用户与认证', icon: 'User' },
  log: { path: '/order', name: '操作日志', icon: 'Document' }
}

const menus = computed(() => (user.menus.length ? user.menus : ['hall'])
  .map(k => ALL[k]).filter(Boolean))
const roleName = computed(() => ({ student: '学生', runner: '跑腿员', admin: '管理员' }[user.role] || ''))

const onLogout = async () => {
  try { await logout() } catch (e) { /* 令牌失效也照常退出 */ }
  clearLogin()
  router.push('/login')
}
</script>

<style scoped>
.logo { color:#fff; font-size:15px; font-weight:600; padding:18px 16px; letter-spacing:1px; }
.header { background:#fff; display:flex; align-items:center; justify-content:space-between;
  border-bottom:1px solid #e4e7ed; font-weight:600; }
.right { display:flex; align-items:center; font-weight:400; font-size:14px; }
</style>
