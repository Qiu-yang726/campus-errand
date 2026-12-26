import request from '@/utils/request'

/* 认证 */
export const getCaptcha = () => request.get('/auth/captcha')
export const login = data => request.post('/auth/login', data)
export const register = data => request.post('/auth/register', data)
export const logout = () => request.post('/auth/logout')
export const getMe = () => request.get('/auth/me')
export const changePassword = data => request.put('/auth/password', data)

/* 任务 */
export const publishTask = data => request.post('/task', data)
export const pageTask = params => request.get('/task/page', { params })
export const taskDetail = id => request.get('/task/' + id)
export const nearbyTask = params => request.get('/task/nearby', { params })
export const cancelTask = (id, data) => request.put('/task/cancel/' + id, data)
export const acceptTask = id => request.put('/task/accept/' + id)

/* 订单 */
export const pageOrder = params => request.get('/order/page', { params })
export const changeOrderStatus = (id, data) => request.put('/order/' + id + '/status', data)
export const orderTrack = id => request.get('/order/' + id + '/track')

/* 跑腿员认证 */
export const submitCert = data => request.post('/runner/cert', data)
export const myCert = () => request.get('/runner/cert/mine')
export const pageCert = params => request.get('/runner/page', { params })
export const auditCert = data => request.put('/runner/audit', data)

/* 钱包 */
export const walletSummary = () => request.get('/wallet/summary')
export const walletRecords = params => request.get('/wallet/records', { params })
export const recharge = data => request.post('/wallet/recharge', data)
export const withdraw = data => request.post('/wallet/withdraw', data)

/* 评价 */
export const addReview = data => request.post('/review', data)
export const pageReview = params => request.get('/review/page', { params })
export const replyReview = (id, data) => request.put('/review/reply/' + id, data)

/* AI 与统计 */
// AI 大模型回答耗时较长，单独放宽超时时间
export const aiChat = data => request.post('/ai/chat', data, { timeout: 45000 })
export const aiHistory = params => request.get('/ai/history', { params })
export const statOverview = params => request.get('/stat/overview', { params })
export const categoryList = () => request.get('/category/list')
