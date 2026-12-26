import { reactive } from 'vue'

// 轻量全局用户状态，登录信息持久化在 localStorage
const state = reactive({
  token: localStorage.getItem('token') || '',
  userId: localStorage.getItem('userId') || '',
  realName: localStorage.getItem('realName') || '',
  role: localStorage.getItem('role') || '',
  menus: JSON.parse(localStorage.getItem('menus') || '[]')
})

export function setLogin(vo) {
  state.token = vo.token
  state.userId = vo.userId
  state.realName = vo.realName
  state.role = vo.role
  state.menus = vo.menus || []
  localStorage.setItem('token', vo.token)
  localStorage.setItem('userId', vo.userId)
  localStorage.setItem('realName', vo.realName)
  localStorage.setItem('role', vo.role)
  localStorage.setItem('menus', JSON.stringify(state.menus))
}

export function clearLogin() {
  Object.assign(state, { token: '', userId: '', realName: '', role: '', menus: [] })
  localStorage.clear()
}

export default state
