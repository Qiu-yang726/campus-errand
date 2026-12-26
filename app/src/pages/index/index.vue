<template>
  <view>
    <view class="header">
      <view class="hello">{{ token ? '你好，' + userName : '帮帮跑 · 校园跑腿' }}</view>
      <view class="muted">{{ token ? '附近待接单任务' : '登录后即可抢单赚钱' }}</view>
    </view>

    <scroll-view scroll-x class="cates">
      <view class="cate" :class="{ active: !categoryId }" @click="pickCategory(null)">全部</view>
      <view v-for="c in categories" :key="c.id" class="cate"
            :class="{ active: categoryId === c.id }" @click="pickCategory(c.id)">{{ c.name }}</view>
    </scroll-view>

    <view v-for="t in list" :key="t.id" class="card">
      <view class="row">
        <text class="title">{{ t.title }}</text>
        <text class="price">￥{{ t.reward }}</text>
      </view>
      <view class="muted" style="margin-top:10rpx">{{ t.pickupAddr }} → {{ t.receiveAddr }}</view>
      <view class="row" style="margin-top:14rpx">
        <text class="muted">{{ t.taskNo }} · 截止 {{ t.deadline }}</text>
        <button size="mini" class="btn-primary" @click="onAccept(t)">抢单</button>
      </view>
    </view>

    <view v-if="!list.length" class="empty">暂无待接单任务</view>
  </view>
</template>

<script>
import { pageTask, categoryList, acceptTask } from '@/api'

export default {
  data() {
    return {
      list: [],
      categories: [],
      categoryId: null,
      token: '',
      userName: ''
    }
  },
  onShow() {
    this.token = uni.getStorageSync('token')
    this.userName = uni.getStorageSync('realName') || ''
    this.loadCategories().catch(() => {})
    this.load().catch(() => {})
  },
  methods: {
    async loadCategories() {
      this.categories = (await categoryList()) || []
    },
    pickCategory(id) {
      this.categoryId = id
      this.load()
    },
    async load() {
      const data = await pageTask({ pageNum: 1, pageSize: 20, status: 'pending', categoryId: this.categoryId })
      this.list = (data && data.records) || []
    },
    async onAccept(t) {
      if (!this.token) {
        uni.showToast({ title: '请先登录', icon: 'none' })
        return
      }
      uni.showModal({
        title: '确认抢单',
        content: '接单后请在截止时间前完成配送',
        success: async res => {
          if (!res.confirm) return
          try {
            await acceptTask(t.id)
            uni.showToast({ title: '抢单成功' })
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
.header { background: #fff; border-bottom: 1rpx solid #e8eaef; color: #1f2329; padding: 36rpx 30rpx; }
.hello { font-size: 36rpx; font-weight: 600; }
.header .muted { color: #8b93a1; margin-top: 8rpx; }
.cates { white-space: nowrap; background: #fff; border-bottom: 1rpx solid #e8eaef; padding: 16rpx 10rpx; }
.cate { display: inline-block; padding: 10rpx 26rpx; margin: 0 8rpx; border-radius: 30rpx;
  background: #f6f7f9; color: #6b7280; font-size: 26rpx; }
.cate.active { background: #eff6ff; color: #2563eb; font-weight: 500; }
.title { font-size: 30rpx; font-weight: 600; }
</style>
