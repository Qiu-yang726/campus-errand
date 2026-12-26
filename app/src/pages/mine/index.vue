<template>
  <view>
    <!-- 未登录：登录表单 -->
    <view v-if="!token" class="card">
      <view class="card-title">登录帮帮跑</view>
      <input v-model="form.account" class="input" placeholder="学号 / 工号" />
      <input v-model="form.password" class="input" password placeholder="密码" />
      <input v-model="form.captchaCode" class="input" placeholder="验证码" />
      <image :src="captchaImg" class="captcha" mode="aspectFit" @click="loadCaptcha" />
      <picker :range="roles" range-key="label" @change="onRole">
        <view class="input">{{ roleLabel }}</view>
      </picker>
      <button class="btn-primary" @click="doLogin">登录</button>
    </view>

    <!-- 已登录 -->
    <view v-else>
      <view class="profile">
        <view class="avatar">{{ userName.slice(0, 1) }}</view>
        <view>
          <view class="name">{{ userName }}</view>
          <view class="muted" style="color:#e6f1ff">信用分 {{ me.creditScore }} · {{ roleLabel }}</view>
        </view>
      </view>
      <view class="card">
        <view class="row"><text>可用余额</text><text class="price">{{ me.balance }}</text></view>
        <view class="row" style="margin-top:20rpx"><text>钱包流水</text><text class="muted">在网页端查看明细</text></view>
      </view>
      <view class="card">
        <view class="card-title">智能客服</view>
        <view v-for="(m, i) in chat" :key="i" class="msg" :class="{ me: m.role === 'user' }">
          {{ m.content }}
        </view>
        <view class="row" style="margin-top:16rpx">
          <input v-model="question" class="input" style="flex:1" placeholder="咨询平台规则" />
          <button size="mini" class="btn-primary" @click="ask">发送</button>
        </view>
      </view>
      <view style="padding: 0 20rpx">
        <button @click="logout">退出登录</button>
      </view>
    </view>
  </view>
</template>

<script>
import { login, getCaptcha, getMe, aiChat } from '@/api'

export default {
  data() {
    return {
      token: '',
      userName: '',
      me: {},
      captchaImg: '',
      roles: [{ label: '学生', value: 'student' }, { label: '跑腿员', value: 'runner' },
        { label: '管理员', value: 'admin' }],
      roleIndex: 0,
      form: { account: '', password: '', captchaCode: '', captchaKey: '', role: 'student' },
      chat: [],
      question: ''
    }
  },
  computed: {
    roleLabel() {
      return this.roles[this.roleIndex].label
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
        this.captchaImg = data.image
      } catch (e) {
        // 错误提示已在 request.js 中统一处理
      }
    },
    onRole(e) {
      this.roleIndex = Number(e.detail.value)
      this.form.role = this.roles[this.roleIndex].value
    },
    async doLogin() {
      try {
        const vo = await login(this.form)
        if (!vo) return
        uni.setStorageSync('token', vo.token)
        uni.setStorageSync('realName', vo.realName)
        uni.setStorageSync('role', vo.role)
        this.token = vo.token
        this.userName = vo.realName
        uni.showToast({ title: '登录成功' })
        this.loadMe()
      } catch (e) {
        // 错误提示已在 request.js 中统一处理
      }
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
      this.loadCaptcha()
    }
  }
}
</script>

<style scoped>
.card-title { font-size: 30rpx; font-weight: 600; margin-bottom: 20rpx; }
.input { border: 1rpx solid #dcdfe6; border-radius: 10rpx; padding: 18rpx; margin-bottom: 18rpx; font-size: 28rpx; }
.captcha { width: 240rpx; height: 90rpx; margin-bottom: 18rpx; }
.profile { display: flex; align-items: center; gap: 24rpx; padding: 40rpx 30rpx;
  background: linear-gradient(135deg, #409eff, #66b1ff); color: #fff; }
.avatar { width: 100rpx; height: 100rpx; border-radius: 50%; background: #fff; color: #409eff;
  display: flex; align-items: center; justify-content: center; font-size: 40rpx; font-weight: 600; }
.name { font-size: 34rpx; font-weight: 600; }
.msg { background: #f2f3f5; padding: 16rpx; border-radius: 10rpx; margin-bottom: 12rpx; font-size: 26rpx; }
.msg.me { background: #ecf5ff; }
</style>
