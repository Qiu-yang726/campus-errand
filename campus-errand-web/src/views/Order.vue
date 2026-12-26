<template>
  <div class="page">
    <div class="card">
      <div class="toolbar">
        <el-radio-group v-model="query.scope" @change="load">
          <el-radio-button label="mine">我发布的</el-radio-button>
          <el-radio-button label="taken">我接的单</el-radio-button>
        </el-radio-group>
        <el-select v-model="query.status" placeholder="状态" style="width:140px" clearable @change="load">
          <el-option v-for="(v, k) in statusMap" :key="k" :label="v" :value="k" />
        </el-select>
      </div>
      <el-table :data="list" border>
        <el-table-column prop="taskNo" label="订单号" width="150" />
        <el-table-column prop="title" label="任务" min-width="160" show-overflow-tooltip />
        <el-table-column prop="reward" label="金额(元)" width="90" />
        <el-table-column prop="publisherName" label="发布人" width="90" />
        <el-table-column prop="runnerName" label="跑腿员" width="90" />
        <el-table-column prop="createTime" label="下单时间" width="160" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusMap[row.status] || row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'accepted'" link type="primary" @click="start(row)">开始配送</el-button>
            <el-button v-if="row.status === 'delivering'" link type="success" @click="finish(row)">确认送达</el-button>
            <el-button v-if="row.status === 'finished'" link type="warning" @click="openReview(row)">评价</el-button>
            <el-button v-if="row.status === 'pending'" link type="danger" @click="cancel(row)">取消</el-button>
            <el-button link @click="showTrack(row)">轨迹</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination style="margin-top:12px;justify-content:flex-end" layout="total, prev, pager, next"
        :total="total" :page-size="query.pageSize" v-model:current-page="query.pageNum" @current-change="load" />
    </div>

    <el-dialog v-model="proofVisible" title="上传送达凭证" width="420px">
      <el-input v-model="proofUrl" placeholder="图片地址（演示环境可用任意图片链接）" />
      <template #footer>
        <el-button @click="proofVisible = false">取消</el-button>
        <el-button type="primary" @click="onFinish">确认送达</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reviewVisible" title="订单评价" width="460px">
      <el-rate v-model="review.score" allow-half show-score />
      <el-input v-model="review.content" type="textarea" :rows="4" maxlength="200" show-word-limit
        placeholder="说说本次服务体验" style="margin-top:12px" />
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="trackVisible" title="订单轨迹" width="420px">
      <el-timeline v-if="track">
        <el-timeline-item :timestamp="track.createTime" color="#909399">订单创建</el-timeline-item>
        <el-timeline-item v-if="track.acceptTime" :timestamp="track.acceptTime" color="#409eff">跑腿员接单</el-timeline-item>
        <el-timeline-item v-if="track.finishTime" :timestamp="track.finishTime" color="#67c23a">订单完成</el-timeline-item>
      </el-timeline>
      <el-empty v-else description="暂无轨迹" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageOrder, changeOrderStatus, orderTrack, addReview, cancelTask } from '@/api'

const statusMap = { pending: '待接单', accepted: '已接单', delivering: '配送中',
  finished: '已完成', cancelled: '已取消', expired: '已超时' }
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, scope: 'mine', status: '' })
const proofVisible = ref(false)
const proofUrl = ref('')
const finishRow = ref(null)
const reviewVisible = ref(false)
const review = reactive({ taskId: null, toUserId: null, score: 5, content: '' })
const trackVisible = ref(false)
const track = ref(null)

const load = async () => {
  const data = await pageOrder(query)
  list.value = data.records
  total.value = data.total
}

const start = async row => {
  await changeOrderStatus(row.id, { targetStatus: 'delivering' })
  ElMessage.success('已开始配送')
  load()
}

const finish = row => {
  finishRow.value = row
  proofUrl.value = ''
  proofVisible.value = true
}

const onFinish = async () => {
  if (!proofUrl.value) {
    ElMessage.warning('请填写凭证图片地址')
    return
  }
  await changeOrderStatus(finishRow.value.id, { targetStatus: 'finished', proofImage: proofUrl.value })
  proofVisible.value = false
  ElMessage.success('订单已完成，货款已结算给跑腿员')
  load()
}

const cancel = async row => {
  await ElMessageBox.confirm('取消后悬赏金额将退回余额，确认取消？', '提示')
  await cancelTask(row.id, { cancelReason: '发布人主动取消' })
  ElMessage.success('已取消并退款')
  load()
}

const openReview = row => {
  review.taskId = row.id
  review.toUserId = row.runnerId
  review.score = 5
  review.content = ''
  reviewVisible.value = true
}

const submitReview = async () => {
  await addReview({ taskId: review.taskId, toUserId: review.toUserId,
    score: review.score, content: review.content })
  reviewVisible.value = false
  ElMessage.success('评价成功')
}

const showTrack = async row => {
  track.value = await orderTrack(row.id)
  trackVisible.value = true
}

const statusType = s => ({ pending: 'warning', accepted: 'primary', delivering: 'primary',
  finished: 'success', cancelled: 'info', expired: 'danger' }[s] || '')

load()
</script>
