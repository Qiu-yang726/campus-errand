<template>
  <view>
    <!-- 未登录：登录 / 注册 -->
    <view v-if="!token">
      <view class="auth-banner">
        <view class="banner-title">帮帮跑 <text>BANG BANG PAO</text></view>
        <view class="banner-sub">CAMPUS SMART ERRAND PLATFORM</view>
      </view>

      <view class="card auth-card">
        <view class="tabs">
          <view class="tab" :class="{ active: mode === 'login' }" @click="switchMode('login')">账号登录</view>
          <view class="tab" :class="{ active: mode === 'register' }" @click="switchMode('register')">注册账号</view>
        </view>

        <!-- 登录 -->
        <view v-if="mode === 'login'" class="form">
          <input v-model="form.account" class="input" placeholder="学号 / 工号 / 注册账号" />
          <input v-model="form.password" class="input" password placeholder="登录密码" />
          <view class="captcha-row">
            <input v-model="form.captchaCode" class="input captcha-input" placeholder="图形验证码" />
            <image :src="captchaImg" class="captcha" mode="aspectFit" @click="loadCaptcha" />
          </view>
          <picker :range="loginRoles" range-key="label" @change="onRole">
            <view class="input picker-sim">{{ roleLabel }} <text class="arrow">▾</text></view>
          </picker>
          <button class="btn-primary" :disabled="loading" @click="doLogin">
            {{ loading ? '验证中...' : '安全登录' }}
          </button>
          <view class="demo-tip">演示账号 2024001 / runner01 / admin，密码 123456</view>
        </view>

        <!-- 注册 -->
        <view v-else class="form">
          <input v-model="regForm.account" class="input" maxlength="32" placeholder="账号（4-32 位字母、数字或下划线）" />
          <input v-model="regForm.realName" class="input" maxlength="32" placeholder="真实姓名" />
          <input v-model="regForm.phone" class="input" maxlength="11" placeholder="手机号（选填）" />
          <picker :range="registerRoles" range-key="label" @change="onRegRole">
            <view class="input picker-sim">{{ regRoleLabel }} <text class="arrow">▾</text></view>
          </picker>
          <input v-model="regForm.password" class="input" password maxlength="20" placeholder="设置密码（6-20 位）" />
          <input v-model="regForm.confirmPassword" class="input" password maxlength="20" placeholder="确认密码" />
          <view class="captcha-row">
            <input v-model="regForm.captchaCode" class="input captcha-input" placeholder="图形验证码" />
            <image :src="captchaImg" class="captcha" mode="aspectFit" @click="loadCaptcha" />
          </view>
          <button class="btn-primary" :disabled="loading" @click="doRegister">
            {{ loading ? '创建中...' : '注册并进入' }}
          </button>
          <view class="demo-tip">仅支持学生 / 跑腿员自助注册，注册后自动登录</view>
        </view>
      </view>
    </view>

    <!-- 已登录 -->
    <view v-else>
      <view class="profile">
        <view class="avatar">{{ userName.slice(0, 1) }}</view>
        <view>
          <view class="name">{{ userName }}</view>
          <view class="muted">信用分 {{ me.creditScore }} · {{ roleLabel }}</view>
        </view>
      </view>
      <view class="card">
        <view class="row"><text>可用余额</text><text class="price">￥{{ me.balance }}</text></view>
        <view class="row" style="margin-top:20rpx"><text>钱包流水</text><text class="muted">在网页端查看明细</text></view>
      </view>
      <view class="card">
        <view class="card-title">智能客服</view>
        <view v-for="(m, i) in chat" :key="i" class="msg" :class="{ me: m.role === 'user' }">
          {{ m.content }}
        </view>
        <view class="row" style="margin-top:16rpx">
          <input v-model="question" class="input" style="flex:1;margin-bottom:0" placeholder="咨询平台规则" />
          <button size="mini" class="btn-primary" @click="ask">发送</button>
        </view>
      </view>
      <view style="padding: 0 20rpx">
        <button class="logout-btn" @click="logout">退出登录</button>
      </view>
    </view>
  </view>
</template>

<script>
import { login, register, getCaptcha, getMe, aiChat } from '@/api'

export default {
  data() {
    return {
      token: '',
      userName: '',
      me: {},
      captchaImg: '',
      loading: false,
      mode: 'login',
      loginRoles: [{ label: '学生', value: 'student' }, { label: '跑腿员', value: 'runner' },
        { label: '管理员', value: 'admin' }],
      registerRoles: [{ label: '学生', value: 'student' }, { label: '跑腿员', value: 'runner' }],
      roleIndex: 0,
      regRoleIndex: 0,
      form: { account: '', password: '', captchaCode: '', captchaKey: '', role: 'student' },
      regForm: {
        account: '', realName: '', phone: '', role: 'student',
        password: '', confirmPassword: '', captchaCode: '', captchaKey: ''
      },
      chat: [],
      question: ''
    }
  },
  computed: {
    roleLabel() {
      return this.loginRoles[this.roleIndex].label
    },
    regRoleLabel() {
      return this.registerRoles[this.regRoleIndex].label
    }
  },
  onShow() {
    this.token = uni.getStorageSync('token')
    this.userName = uni.getStorageSync('realName') || ''
    if (this.token) {
      this.loadMe()
    } else {
      this.loadCaptcha()
    }
  },
  methods: {
    async loadCaptcha() {
      try {
        const data = await getCaptcha()
        if (!data) return
        this.form.captchaKey = data.key
        this.regForm.captchaKey = data.key
        this.captchaImg = data.image
      } catch (e) {
        // 错误提示已在 request.js 中统一处理
      }
    },
    switchMode(mode) {
      this.mode = mode
      this.form.captchaCode = ''
      this.regForm.captchaCode = ''
      this.loadCaptcha()
    },
    onRole(e) {
      this.roleIndex = Number(e.detail.value)
      this.form.role = this.loginRoles[this.roleIndex].value
    },
    onRegRole(e) {
      this.regRoleIndex = Number(e.detail.value)
      this.regForm.role = this.registerRoles[this.regRoleIndex].value
    },
    async doLogin() {
      if (this.loading) return
      this.loading = true
      try {
        const vo = await login(this.form)
        if (!vo) return
        this.applyLogin(vo)
      } catch (e) {
        this.loadCaptcha()
        this.form.captchaCode = ''
      } finally {
        this.loading = false
      }
    },
    async doRegister() {
      if (this.loading) return
      const r = this.regForm
      if (!/^[A-Za-z0-9_]{4,32}$/.test(r.account)) {
        uni.showToast({ title: '账号需为4-32位字母数字下划线', icon: 'none' })
        return
      }
      if (r.password.length < 6 || r.password !== r.confirmPassword) {
        uni.showToast({ title: '密码至少6位且两次一致', icon: 'none' })
        return
      }
      this.loading = true
      try {
        const vo = await register(r)
        if (!vo) return
        this.applyLogin(vo)
        uni.showToast({ title: '注册成功' })
      } catch (e) {
        this.loadCaptcha()
        r.captchaCode = ''
      } finally {
        this.loading = false
      }
    },
    applyLogin(vo) {
      uni.setStorageSync('token', vo.token)
      uni.setStorageSync('realName', vo.realName)
      uni.setStorageSync('role', vo.role)
      this.token = vo.token
      this.userName = vo.realName
      this.roleIndex = this.loginRoles.findIndex(x => x.value === vo.role)
      if (this.roleIndex < 0) this.roleIndex = 0
      uni.showToast({ title: '登录成功' })
      this.loadMe()
    },
    async loadMe() {
      try {
        this.me = (await getMe()) || {}
      } catch (e) {
        // 错误提示已在 request.js 中统一处理
      }
    },
    async ask() {
      if (!this.question) return
      const q = this.question
      this.question = ''
      this.chat.push({ role: 'user', content: q })
      try {
        const data = await aiChat({ content: q })
        if (data) this.chat.push({ role: 'assistant', content: data.reply })
      } catch (e) {
        // 错误提示已在 request.js 中统一处理
      }
    },
    logout() {
      uni.clearStorageSync()
      this.token = ''
      this.chat = []
      this.mode = 'login'
      this.loadCaptcha()
    }
  }
}
</script>

<style scoped>
.auth-banner { padding: 40rpx 30rpx 32rpx; background: #fff; border-bottom: 1rpx solid #e8eaef; }
.banner-title { font-size: 38rpx; font-weight: 600; }
.banner-title text { font-size: 20rpx; color: #2563eb; margin-left: 10rpx; }
.banner-sub { font-size: 20rpx; color: #8b93a1; margin-top: 8rpx; }
.auth-card { margin-top: 20rpx; }
.tabs { display: flex; border-bottom: 1rpx solid #e8eaef; margin-bottom: 24rpx; }
.tab { flex: 1; text-align: center; padding: 16rpx 0; font-size: 28rpx; color: #8b93a1; }
.tab.active { color: #2563eb; font-weight: 600; border-bottom: 4rpx solid #2563eb; }
.captcha-row { display: flex; align-items: center; gap: 16rpx; }
.captcha-input { flex: 1; }
.captcha { width: 220rpx; height: 76rpx; border-radius: 8rpx; border: 1rpx solid #e5e7eb; background: #fff; }
.picker-sim { color: #1f2329; }
.arrow { float: right; color: #2563eb; }
.demo-tip { font-size: 22rpx; color: #8b93a1; text-align: center; margin-top: 20rpx; }
.profile {
  display: flex; align-items: center; gap: 24rpx; padding: 44rpx 30rpx;
  background: #fff; border-bottom: 1rpx solid #e8eaef;
}
.avatar {
  width: 96rpx; height: 96rpx; border-radius: 16rpx;
  background: #eff6ff; color: #2563eb;
  display: flex; align-items: center; justify-content: center; font-size: 40rpx; font-weight: 600;
}
.name { font-size: 34rpx; font-weight: 600; }
.msg { background: #fafbfc; border: 1rpx solid #e8eaef;
  padding: 16rpx; border-radius: 8rpx; margin-bottom: 12rpx; font-size: 26rpx; line-height: 1.6; }
.msg.me { background: #eff6ff; border-color: #dbeafe; }
.logout-btn { background: #fff; color: #dc2626; border: 1rpx solid #e5e7eb; border-radius: 10rpx; }
</style>
