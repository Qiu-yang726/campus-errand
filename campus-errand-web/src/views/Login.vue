<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="brand">
        <div class="brand-mark">
          <svg viewBox="0 0 32 32" fill="none" xmlns="http://www.w3.org/2000/svg">
            <rect width="32" height="32" rx="8" fill="#2563eb" />
            <path d="M18 5 9 18h6l-1.5 9L23 14h-6.5L18 5Z" fill="#fff" />
          </svg>
        </div>
        <div>
          <div class="brand-title">帮帮跑</div>
          <div class="brand-sub">校园跑腿服务系统</div>
        </div>
      </div>

      <div class="tabs">
        <button class="tab" :class="{ active: mode === 'login' }" @click="switchMode('login')">登录</button>
        <button class="tab" :class="{ active: mode === 'register' }" @click="switchMode('register')">注册</button>
      </div>

      <form v-if="mode === 'login'" class="auth-form" @submit.prevent="onLogin">
        <el-input v-model="form.account" size="large" placeholder="学号 / 工号 / 账号" :prefix-icon="User" clearable />
        <el-input v-model="form.password" size="large" type="password" show-password
                  placeholder="密码" :prefix-icon="Lock" />
        <div class="captcha-row">
          <el-input v-model="form.captchaCode" size="large" placeholder="验证码"
                    :prefix-icon="Key" @keyup.enter="onLogin" />
          <img :src="captchaImg" class="captcha-img" alt="验证码" title="点击刷新" @click="loadCaptcha" />
        </div>
        <div class="role-group">
          <button v-for="r in loginRoles" :key="r.value" type="button"
                  class="role-btn" :class="{ active: form.role === r.value }"
                  @click="form.role = r.value">{{ r.label }}</button>
        </div>
        <el-button type="primary" size="large" class="submit-btn" native-type="submit" :loading="loading">
          登录
        </el-button>
      </form>

      <form v-else class="auth-form" @submit.prevent="onRegister">
        <el-input v-model="regForm.account" size="large" placeholder="账号（4-32 位字母、数字或下划线）"
                  :prefix-icon="User" clearable maxlength="32" />
        <el-input v-model="regForm.realName" size="large" placeholder="真实姓名" maxlength="32" />
        <el-input v-model="regForm.phone" size="large" placeholder="手机号（选填）" maxlength="11" />
        <div class="role-group two">
          <button v-for="r in registerRoles" :key="r.value" type="button"
                  class="role-btn" :class="{ active: regForm.role === r.value }"
                  @click="regForm.role = r.value">{{ r.label }}</button>
        </div>
        <el-input v-model="regForm.password" size="large" type="password" show-password
                  placeholder="设置密码（6-20 位）" :prefix-icon="Lock" maxlength="20" />
        <el-input v-model="regForm.confirmPassword" size="large" type="password" show-password
                  placeholder="确认密码" :prefix-icon="Lock" maxlength="20" />
        <div class="captcha-row">
          <el-input v-model="regForm.captchaCode" size="large" placeholder="验证码"
                    :prefix-icon="Key" @keyup.enter="onRegister" />
          <img :src="captchaImg" class="captcha-img" alt="验证码" title="点击刷新" @click="loadCaptcha" />
        </div>
        <el-button type="primary" size="large" class="submit-btn" native-type="submit" :loading="loading">
          注册并登录
        </el-button>
      </form>

      <div class="footnote" v-if="mode === 'login'">
        <span>演示账号：</span>
        <button v-for="d in demos" :key="d.account" type="button" @click="fillDemo(d)">{{ d.account }}</button>
        <span class="pwd">密码 123456</span>
      </div>
      <div class="footnote" v-else>注册身份仅支持学生与跑腿员，管理员账号由系统分配。</div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Key } from '@element-plus/icons-vue'
import { getCaptcha, login, register } from '@/api'
import { setLogin } from '@/store/user'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const captchaImg = ref('')
const mode = ref(route.path === '/register' ? 'register' : 'login')

const loginRoles = [
  { label: '学生', value: 'student' },
  { label: '跑腿员', value: 'runner' },
  { label: '管理员', value: 'admin' }
]
const registerRoles = [
  { label: '学生', value: 'student' },
  { label: '跑腿员', value: 'runner' }
]
const demos = [
  { label: '学生', account: '2024001', role: 'student' },
  { label: '跑腿员', account: 'runner01', role: 'runner' },
  { label: '管理员', account: 'admin', role: 'admin' }
]

const form = reactive({ account: '', password: '', captchaKey: '', captchaCode: '', role: 'student' })
const regForm = reactive({
  account: '', realName: '', phone: '', role: 'student',
  password: '', confirmPassword: '', captchaKey: '', captchaCode: ''
})

const loadCaptcha = async () => {
  try {
    const data = await getCaptcha()
    form.captchaKey = data.key
    regForm.captchaKey = data.key
    captchaImg.value = data.image
  } catch (e) { /* 错误提示已在 request.js 中统一处理 */ }
}

const switchMode = next => {
  mode.value = next
  router.replace(next === 'login' ? '/login' : '/register')
  form.captchaCode = ''
  regForm.captchaCode = ''
  loadCaptcha()
}

const fillDemo = d => {
  form.account = d.account
  form.password = '123456'
  form.role = d.role
}

const finishAuth = vo => {
  setLogin(vo)
  ElMessage.success((mode.value === 'login' ? '欢迎回来，' : '注册成功，') + vo.realName)
  router.push(vo.role === 'admin' ? '/screen' : '/task')
}

const onLogin = async () => {
  if (!form.account || !form.password || !form.captchaCode) {
    ElMessage.warning('请填写账号、密码和验证码')
    return
  }
  loading.value = true
  try {
    finishAuth(await login(form))
  } catch (e) {
    loadCaptcha()
    form.captchaCode = ''
  } finally {
    loading.value = false
  }
}

const onRegister = async () => {
  if (!regForm.account || !regForm.realName || !regForm.password || !regForm.confirmPassword || !regForm.captchaCode) {
    ElMessage.warning('请完整填写注册信息')
    return
  }
  if (!/^[A-Za-z0-9_]{4,32}$/.test(regForm.account)) {
    ElMessage.warning('账号需为 4-32 位字母、数字或下划线')
    return
  }
  if (regForm.password.length < 6 || regForm.password.length > 20) {
    ElMessage.warning('密码长度需为 6-20 位')
    return
  }
  if (regForm.password !== regForm.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  loading.value = true
  try {
    finishAuth(await register(regForm))
  } catch (e) {
    loadCaptcha()
    regForm.captchaCode = ''
  } finally {
    loading.value = false
  }
}

onMounted(loadCaptcha)
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32px 16px;
}
.auth-card {
  width: 100%;
  max-width: 400px;
  background: #fff;
  border: 1px solid var(--app-border);
  border-radius: 12px;
  padding: 32px;
  box-shadow: 0 4px 20px rgba(16, 24, 40, 0.04);
}
.brand { display: flex; align-items: center; gap: 12px; margin-bottom: 28px; }
.brand-mark { width: 34px; height: 34px; }
.brand-mark svg { width: 100%; height: 100%; display: block; }
.brand-title { font-size: 19px; font-weight: 600; color: var(--app-text); }
.brand-sub { font-size: 12px; color: var(--app-muted); margin-top: 2px; }

.tabs {
  display: flex;
  gap: 24px;
  border-bottom: 1px solid var(--app-border);
  margin-bottom: 22px;
}
.tab {
  border: 0;
  background: none;
  padding: 0 0 10px;
  font-size: 15px;
  font-weight: 500;
  color: var(--app-muted);
  cursor: pointer;
  position: relative;
}
.tab.active { color: var(--app-primary); font-weight: 600; }
.tab.active::after {
  content: "";
  position: absolute;
  left: 0; right: 0; bottom: -1px;
  height: 2px;
  background: var(--app-primary);
  border-radius: 2px;
}

.auth-form { display: flex; flex-direction: column; gap: 12px; }
.captcha-row { display: flex; gap: 10px; }
.captcha-row .el-input { flex: 1; }
.captcha-img {
  width: 116px; height: 40px;
  border-radius: 8px;
  border: 1px solid var(--app-border);
  cursor: pointer;
  object-fit: cover;
}
.role-group { display: grid; grid-template-columns: repeat(3, 1fr); gap: 8px; }
.role-group.two { grid-template-columns: 1fr 1fr; }
.role-btn {
  border: 1px solid var(--app-border);
  background: #fff;
  color: var(--app-text-regular);
  padding: 8px 0;
  border-radius: 8px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.15s;
}
.role-btn:hover { border-color: #bfdbfe; }
.role-btn.active {
  border-color: var(--app-primary);
  background: #eff6ff;
  color: var(--app-primary);
  font-weight: 500;
}
.submit-btn { width: 100%; margin-top: 4px; font-weight: 500; }

.footnote {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid var(--app-border);
  font-size: 12px;
  color: var(--app-muted);
  line-height: 1.8;
}
.footnote button {
  border: 0;
  background: none;
  color: var(--app-primary);
  cursor: pointer;
  font-size: 12px;
  padding: 0 4px;
}
.footnote button:hover { text-decoration: underline; }
.footnote .pwd { margin-left: 4px; }
</style>
