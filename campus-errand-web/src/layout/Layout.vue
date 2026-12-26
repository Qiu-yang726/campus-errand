<template>
  <el-container class="app-layout">
    <el-aside width="210px" class="app-aside">
      <div class="aside-brand">
        <div class="aside-logo">
          <svg viewBox="0 0 32 32" fill="none" xmlns="http://www.w3.org/2000/svg">
            <rect width="32" height="32" rx="8" fill="#2563eb" />
            <path d="M18 5 9 18h6l-1.5 9L23 14h-6.5L18 5Z" fill="#fff" />
          </svg>
        </div>
        <span>帮帮跑</span>
      </div>
      <el-menu :default-active="$route.path" router class="app-menu"
               background-color="transparent" text-color="#4b5563" active-text-color="#2563eb">
        <el-menu-item v-for="m in menus" :key="m.path" :index="m.path">
          <el-icon><component :is="m.icon" /></el-icon>
          <span>{{ m.name }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="app-header">
        <span class="page-title">{{ $route.name }}</span>
        <div class="header-right">
          <el-tag size="small" type="info" effect="plain">{{ roleName }}</el-tag>
          <span class="user-name">{{ user.realName }}</span>
          <el-button link type="primary" @click="pwdVisible = true">修改密码</el-button>
          <el-button link @click="onLogout">退出</el-button>
        </div>
      </el-header>
      <el-main class="app-main">
        <router-view />
      </el-main>
    </el-container>

    <el-dialog v-model="pwdVisible" title="修改登录密码" width="400px" :close-on-click-modal="false">
      <el-form :model="pwdForm" label-width="90px">
        <el-form-item label="原密码">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="至少 6 位" />
        </el-form-item>
        <el-form-item label="确认新密码">
          <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" :loading="pwdLoading" @click="onChangePwd">确认修改</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import user, { clearLogin } from '@/store/user'
import { logout, changePassword } from '@/api'

const router = useRouter()
const pwdVisible = ref(false)
const pwdLoading = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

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

const onChangePwd = async () => {
  if (!pwdForm.oldPassword || !pwdForm.newPassword) {
    ElMessage.warning('请填写原密码和新密码')
    return
  }
  if (pwdForm.newPassword.length < 6) {
    ElMessage.warning('新密码至少 6 位')
    return
  }
  if (pwdForm.newPassword !== pwdForm.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  pwdLoading.value = true
  try {
    await changePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
    ElMessage.success('密码修改成功，请重新登录')
    pwdVisible.value = false
    Object.assign(pwdForm, { oldPassword: '', newPassword: '', confirmPassword: '' })
    try { await logout() } catch (e) { /* ignore */ }
    clearLogin()
    router.push('/login')
  } finally {
    pwdLoading.value = false
  }
}
</script>

<style scoped>
.app-layout { min-height: 100vh; }
.app-aside {
  background: #fff;
  border-right: 1px solid var(--app-border);
  display: flex;
  flex-direction: column;
}
.aside-brand {
  display: flex; align-items: center; gap: 10px;
  height: 60px;
  padding: 0 20px;
  border-bottom: 1px solid var(--app-border);
  font-size: 17px;
  font-weight: 600;
  color: var(--app-text);
}
.aside-logo { width: 28px; height: 28px; }
.aside-logo svg { width: 100%; height: 100%; display: block; }
.app-menu { border-right: none; flex: 1; padding: 10px 8px; }
.app-menu :deep(.el-menu-item) { height: 44px; line-height: 44px; margin: 2px 0; border-radius: 8px; }
.app-menu :deep(.el-menu-item.is-active) { background: #eff6ff; font-weight: 500; }

.app-header {
  height: 60px;
  display: flex; align-items: center; justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid var(--app-border);
  padding: 0 24px;
}
.page-title { font-size: 16px; font-weight: 600; color: var(--app-text); }
.header-right { display: flex; align-items: center; gap: 14px; font-size: 14px; }
.user-name { color: var(--app-text-regular); }
.app-main { padding: 0; overflow-x: hidden; }
</style>
