<template>
  <div class="login-page">
    <div class="login-box">
      <h2>帮帮跑 · 校园跑腿服务系统</h2>
      <el-form :model="form" label-width="0">
        <el-form-item>
          <el-input v-model="form.account" placeholder="学号 / 工号" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="登录密码" size="large" show-password />
        </el-form-item>
        <el-form-item>
          <div style="display:flex;gap:8px;width:100%">
            <el-input v-model="form.captchaCode" placeholder="验证码" size="large" />
            <img :src="captchaImg" class="captcha" @click="loadCaptcha" title="点击刷新" />
          </div>
        </el-form-item>
        <el-form-item>
          <el-radio-group v-model="form.role">
            <el-radio-button label="student">学生</el-radio-button>
            <el-radio-button label="runner">跑腿员</el-radio-button>
            <el-radio-button label="admin">管理员</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="onLogin">
          登 录
        </el-button>
        <p class="tips">测试账号：2024001 / 123456（学生）、runner01 / 123456（跑腿员）、admin / 123456（管理员）</p>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCaptcha, login } from '@/api'
import { setLogin } from '@/store/user'

const router = useRouter()
const loading = ref(false)
const captchaImg = ref('')
const form = reactive({ account: '', password: '', captchaKey: '', captchaCode: '', role: 'student' })

const loadCaptcha = async () => {
  const data = await getCaptcha()
  form.captchaKey = data.key
  captchaImg.value = data.image
}

const onLogin = async () => {
  if (!form.account || !form.password || !form.captchaCode) {
    ElMessage.warning('请填写账号、密码和验证码')
    return
  }
  loading.value = true
  try {
    const vo = await login(form)
    setLogin(vo)
    ElMessage.success('欢迎回来，' + vo.realName)
    router.push('/task')
  } catch (e) {
    loadCaptcha()
    form.captchaCode = ''
  } finally {
    loading.value = false
  }
}

onMounted(loadCaptcha)
</script>

<style scoped>
.login-page { height:100vh; display:flex; align-items:center; justify-content:center;
  background:linear-gradient(135deg,#1f2d3d,#3a7bd5); }
.login-box { width:400px; background:#fff; padding:32px; border-radius:10px; }
h2 { text-align:center; margin:0 0 24px; font-size:19px; }
.captcha { width:110px; height:40px; cursor:pointer; border-radius:4px; }
.tips { color:#909399; font-size:12px; line-height:1.6; margin-top:12px; }
</style>
