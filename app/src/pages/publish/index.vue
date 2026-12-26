<template>
  <view>
    <view class="card">
      <view class="field">
        <text class="label">任务分类</text>
        <picker :range="categories" range-key="name" @change="onCategory">
          <view class="picker">{{ form.categoryName || '请选择' }}</view>
        </picker>
      </view>
      <view class="field">
        <text class="label">任务标题</text>
        <input v-model="form.title" placeholder="例如：帮取中通快递" />
      </view>
      <view class="field">
        <text class="label">取件地点</text>
        <input v-model="form.pickupAddr" placeholder="菜鸟驿站（南门）" />
      </view>
      <view class="field">
        <text class="label">送达地点</text>
        <input v-model="form.receiveAddr" placeholder="3 号宿舍楼 502" />
      </view>
      <view class="field">
        <text class="label">悬赏金额</text>
        <input v-model="form.reward" type="digit" placeholder="5.00" />
      </view>
      <view class="field">
        <text class="label">截止时间</text>
        <picker mode="date" @change="onDate">
          <view class="picker">{{ form.date || '选择日期' }}</view>
        </picker>
      </view>
      <view class="field">
        <text class="label">联系电话</text>
        <input v-model="form.contactPhone" placeholder="便于跑腿员联系你" />
      </view>
      <view class="field">
        <text class="label">任务说明</text>
        <textarea v-model="form.description" placeholder="补充说明" auto-height />
      </view>
    </view>
    <view style="padding: 0 20rpx">
      <button class="btn-primary" @click="submit">发布任务并支付</button>
    </view>
    <view class="muted" style="text-align:center;margin-top:20rpx">
      发布时冻结悬赏金额，平台收取 10% 服务费
    </view>
  </view>
</template>

<script>
import { categoryList, publishTask } from '@/api'

export default {
  data() {
    return {
      categories: [],
      form: {
        categoryId: null, categoryName: '', title: '', pickupAddr: '', receiveAddr: '',
        reward: '', date: '', contactPhone: '', description: ''
      }
    }
  },
  onShow() {
    this.loadCategories()
  },
  methods: {
    async loadCategories() {
      this.categories = (await categoryList()) || []
    },
    onCategory(e) {
      const c = this.categories[e.detail.value]
      this.form.categoryId = c.id
      this.form.categoryName = c.name
    },
    onDate(e) {
      this.form.date = e.detail.value
    },
    async submit() {
      const f = this.form
      if (!f.categoryId || !f.title || !f.pickupAddr || !f.receiveAddr || !f.reward
          || !f.date || !f.contactPhone) {
        uni.showToast({ title: '请填写完整信息', icon: 'none' })
        return
      }
      try {
        await publishTask({
          categoryId: f.categoryId,
          title: f.title,
          pickupAddr: f.pickupAddr,
          receiveAddr: f.receiveAddr,
          reward: Number(f.reward),
          deadline: f.date + 'T23:59:59',
          contactPhone: f.contactPhone,
          description: f.description
        })
        uni.showToast({ title: '发布成功' })
        this.form = { categoryId: null, categoryName: '', title: '', pickupAddr: '', receiveAddr: '',
          reward: '', date: '', contactPhone: '', description: '' }
        setTimeout(() => uni.switchTab({ url: '/pages/order/index' }), 800)
      } catch (e) {
        // 错误提示已在 request.js 中统一处理
      }
    }
  }
}
</script>

<style scoped>
.field { display: flex; align-items: center; padding: 22rpx 0; border-bottom: 1rpx solid #f1f3f6; }
.label { width: 170rpx; color: #6b7280; }
.field input, .field textarea { flex: 1; font-size: 28rpx; color: #1f2329; }
.picker { flex: 1; color: #1f2329; }
</style>
