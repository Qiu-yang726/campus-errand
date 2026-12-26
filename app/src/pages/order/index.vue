<template>
  <view>
    <view class="tabs">
      <view class="tab" :class="{ active: scope === 'mine' }" @click="switchScope('mine')">我发布的</view>
      <view class="tab" :class="{ active: scope === 'taken' }" @click="switchScope('taken')">我接的单</view>
    </view>

    <view v-for="o in list" :key="o.id" class="card">
      <view class="row">
        <text class="title">{{ o.title }}</text>
        <text class="status">{{ statusText(o.status) }}</text>
      </view>
      <view class="muted" style="margin-top:10rpx">{{ o.pickupAddr }} → {{ o.receiveAddr }}</view>
      <view class="row" style="margin-top:14rpx">
        <text class="price">￥{{ o.reward }}</text>
        <view>
          <button v-if="o.status === 'accepted'" size="mini" class="btn-primary"
                  @click="start(o)">开始配送</button>
          <button v-if="o.status === 'delivering'" size="mini" class="btn-primary"
                  @click="finish(o)">确认送达</button>
          <text v-if="o.status === 'finished'" class="muted">已完成</text>
        </view>
      </view>
    </view>

    <view v-if="!list.length" class="empty">暂无订单</view>
  </view>
</template>

<script>
import { pageOrder, changeOrderStatus } from '@/api'

export default {
  data() {
    return { list: [], scope: 'mine' }
  },
  onShow() {
    if (!uni.getStorageSync('token')) {
      uni.showToast({ title: '请先登录', icon: 'none' })
      uni.switchTab({ url: '/pages/mine/index' })
      return
    }
    this.load()
  },
  methods: {
    switchScope(s) {
      this.scope = s
      this.load()
    },
    async load() {
      const data = await pageOrder({ pageNum: 1, pageSize: 20, scope: this.scope })
      this.list = (data && data.records) || []
    },
    statusText(s) {
      return { pending: '待接单', accepted: '已接单', delivering: '配送中',
        finished: '已完成', cancelled: '已取消', expired: '已超时' }[s] || s
    },
    async start(o) {
      try {
        await changeOrderStatus(o.id, { targetStatus: 'delivering' })
        uni.showToast({ title: '已开始配送' })
        this.load()
      } catch (e) {
        // 错误提示已在 request.js 中统一处理
      }
    },
    finish(o) {
      uni.showModal({
        title: '确认送达',
        content: '演示环境以固定图片作为送达凭证提交',
        success: async res => {
          if (!res.confirm) return
          try {
            await changeOrderStatus(o.id, {
              targetStatus: 'finished',
              proofImage: 'https://example.com/proof/demo.png'
            })
            uni.showToast({ title: '订单完成' })
            this.load()
          } catch (e) {
            // 错误提示已在 request.js 中统一处理
          }
        }
      })
    }
  }
}
</script>

<style scoped>
.tabs { display: flex; background: #fff; border-bottom: 1rpx solid #e8eaef; }
.tab { flex: 1; text-align: center; padding: 26rpx 0; color: #8b93a1; }
.tab.active { color: #2563eb; font-weight: 600; border-bottom: 4rpx solid #2563eb; }
.title { font-size: 30rpx; font-weight: 600; }
.status { font-size: 24rpx; color: #2563eb; }
</style>
