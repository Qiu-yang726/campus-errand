<template>
  <div class="page">
    <div class="card">
      <el-table :data="list" border>
        <el-table-column prop="taskId" label="订单ID" width="90" />
        <el-table-column prop="score" label="评分" width="120">
          <template #default="{ row }"><el-rate :model-value="Number(row.score)" disabled /></template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="220" show-overflow-tooltip />
        <el-table-column prop="reply" label="我的回复" min-width="180" show-overflow-tooltip />
        <el-table-column prop="createTime" label="评价时间" width="170" />
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button v-if="!row.reply" link type="primary" @click="openReply(row)">回复</el-button>
            <span v-else>已回复</span>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination style="margin-top:12px;justify-content:flex-end" layout="total, prev, pager, next"
        :total="total" :page-size="10" v-model:current-page="pageNum" @current-change="load" />
    </div>

    <el-dialog v-model="visible" title="回复评价" width="420px">
      <el-input v-model="replyText" type="textarea" :rows="3" maxlength="150" show-word-limit />
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="submitReply">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { pageReview, replyReview } from '@/api'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const visible = ref(false)
const replyText = ref('')
const currentId = ref(null)

const load = async () => {
  const data = await pageReview({ pageNum: pageNum.value, pageSize: 10 })
  list.value = data.records
  total.value = data.total
}

const openReply = row => {
  currentId.value = row.id
  replyText.value = ''
  visible.value = true
}

const submitReply = async () => {
  if (!replyText.value) {
    ElMessage.warning('请填写回复内容')
    return
  }
  await replyReview(currentId.value, { reply: replyText.value })
  visible.value = false
  ElMessage.success('回复成功')
  load()
}

load()
</script>
