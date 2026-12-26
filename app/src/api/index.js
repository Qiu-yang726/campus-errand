import { get, post, put } from '@/utils/request'

export const login = data => post('/auth/login', data)
export const register = data => post('/auth/register', data)
export const getCaptcha = () => get('/auth/captcha')
export const getMe = () => get('/auth/me')

export const pageTask = params => get('/task/page', params)
export const publishTask = data => post('/task', data)
export const acceptTask = id => put('/task/accept/' + id)
export const taskDetail = id => get('/task/' + id)

export const pageOrder = params => get('/order/page', params)
export const changeOrderStatus = (id, data) => put('/order/' + id + '/status', data)

export const categoryList = () => get('/category/list')
export const walletSummary = () => get('/wallet/summary')
export const aiChat = data => post('/ai/chat', data)
