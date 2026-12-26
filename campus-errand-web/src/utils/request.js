import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

// 统一请求封装：自动带令牌、统一错误提示、401 回登录页
const request = axios.create({
  baseURL: '/api',
  timeout: 20000
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = 'Bearer ' + token
  }
  return config
})

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      if (res.code === 401) {
        localStorage.clear()
        router.push('/login')
      }
      return Promise.reject(new Error(res.message))
    }
    return res.data
  },
  error => {
    const isTimeout = error.code === 'ECONNABORTED' || /timeout/i.test(error.message || '')
    ElMessage.error(isTimeout ? '请求超时，请稍后重试' : (error.message || '网络异常'))
    return Promise.reject(error)
  }
)

export default request
