<template>
  <div class="page">
    <div class="card">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="任务编号 / 标题" style="width:200px" clearable />
        <el-select v-model="query.categoryId" placeholder="任务分类" style="width:160px" clearable>
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-input v-model="query.pickupAddr" placeholder="取件地点" style="width:160px" clearable />
        <el-select v-model="query.status" placeholder="状态" style="width:140px" clearable>
          <el-option label="待接单" value="pending" />
          <el-option label="已接单" value="accepted" />
          <el-option label="配送中" value="delivering" />
          <el-option label="已完成" value="finished" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
      <el-table :data="list" border>
        <el-table-column prop="taskNo" label="任务编号" width="150" />
        <el-table-column prop="title" label="标题" min-width="160" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="pickupAddr" label="取件地点" width="150" show-overflow-tooltip />
        <el-table-column prop="receiveAddr" label="送达地点" width="150" show-overflow-tooltip />
        <el-table-column prop="reward" label="悬赏(元)" width="90" />
        <el-table-column prop="deadline" label="截止时间" width="160" />
        <el-table-column prop="publisherName" label="发布人" width="90" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="showDetail(row)">详情</el-button>
            <el-button v-if="row.status === 'pending'" link type="success" @click="onAccept(row)">抢单</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination style="margin-top:12px;justify-content:flex-end" layout="total, prev, pager, next"
        :total="total" :page-size="query.pageSize" v-model:current-page="query.pageNum" @current-change="load" />
    </div>

    <el-dialog v-model="detailVisible" title="任务详情" width="560px">
      <el-descriptions :column="2" border v-if="current">
        <el-descriptions-item label="任务编号">{{ current.taskNo }}</el-descriptions-item>
        <el-descriptions-item label="分类">{{ current.categoryName }}</el-descriptions-item>
        <el-descriptions-item label="标题" :span="2">{{ current.title }}</el-descriptions-item>
        <el-descriptions-item label="取件地点">{{ current.pickupAddr }}</el-descriptions-item>
        <el-descriptions-item label="送达地点">{{ current.receiveAddr }}</el-descriptions-item>
        <el-descriptions-item label="悬赏金额">{{ current.reward }} 元</el-descriptions-item>
        <el-descriptions-item label="联系人电话">{{ current.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="截止时间" :span="2">{{ current.deadline }}</el-descriptions-item>
        <el-descriptions-item label="任务说明" :span="2">{{ current.description || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageTask, categoryList, taskDetail, acceptTask } from '@/api'
import user from '@/store/user'

const list = ref([])
const total = ref(0)
const categories = ref([])
const detailVisible = ref(false)
const current = ref(null)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', categoryId: null, pickupAddr: '', status: '' })

const load = async () => {
  const data = await pageTask(query)
  list.value = data.records
  total.value = data.total
}

const reset = () => {
  Object.assign(query, { pageNum: 1, keyword: '', categoryId: null, pickupAddr: '', status: '' })
  load()
}

const showDetail = async row => {
  current.value = await taskDetail(row.id)
  detailVisible.value = true
}

const onAccept = async row => {
  if (user.role === 'student') {
    ElMessage.warning('学生账号不能接单，请先用跑腿员身份登录')
    return
  }
  await ElMessageBox.confirm('确认接下该任务？接单后请在截止时间前完成配送。', '提示')
  await acceptTask(row.id)
  ElMessage.success('接单成功，请尽快配送')
  load()
}

const statusText = s => ({ pending: '待接单', accepted: '已接单', delivering: '配送中',
  finished: '已完成', cancelled: '已取消', expired: '已超时' }[s] || s)
const statusType = s => ({ pending: 'warning', accepted: 'primary', delivering: 'primary',
  finished: 'success', cancelled: 'info', expired: 'danger' }[s] || '')

onMounted(async () => {
  categories.value = await categoryList()
  load()
})
</script>
