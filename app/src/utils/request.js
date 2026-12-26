// 移动端请求封装，与网页端共用同一套后端接口
const BASE_URL = 'http://10.196.36.131:8080/api'

let redirectingToLogin = false

export function request(options) {
  return new Promise((resolve, reject) => {
    uni.request({
      url: BASE_URL + options.url,
      method: options.method || 'GET',
      data: options.data || {},
      timeout: options.timeout || 45000,
      header: {
        'Content-Type': 'application/json',
        Authorization: uni.getStorageSync('token') ? 'Bearer ' + uni.getStorageSync('token') : ''
      },
      success: res => {
        const body = res.data
        if (body.code === 200) {
          resolve(body.data)
        } else if (body.code === 401) {
          if (!redirectingToLogin) {
            redirectingToLogin = true
            uni.showToast({ title: '请先登录', icon: 'none' })
            uni.reLaunch({
              url: '/pages/mine/index',
              complete: () => { redirectingToLogin = false }
            })
          }
          // 不 reject，避免页面未捕获的 Promise 拒绝刷屏
          resolve(null)
        } else {
          uni.showToast({ title: body.message || '请求失败', icon: 'none' })
          reject(body)
        }
      },
      fail: err => {
        const msg = /timeout|超时/i.test(err && err.errMsg || '') ? '请求超时，请稍后重试' : '网络异常'
        uni.showToast({ title: msg, icon: 'none' })
        reject(err)
      }
    })
  })
}

export const get = (url, data) => request({ url, data, method: 'GET' })
export const post = (url, data) => request({ url, data, method: 'POST' })
export const put = (url, data) => request({ url, data, method: 'PUT' })
