<template>
  <div class="page">
    <div class="card" style="max-width:760px">
      <div class="card-title">发布跑腿任务</div>
      <el-form :model="form" label-width="110px">
        <el-form-item label="任务分类" required>
          <el-select v-model="form.categoryId" placeholder="请选择" style="width:260px">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="任务标题" required>
          <el-input v-model="form.title" maxlength="40" show-word-limit placeholder="例如：帮取中通快递到 3 栋 502" />
        </el-form-item>
        <el-form-item label="取件地点" required>
          <el-input v-model="form.pickupAddr" placeholder="例如：菜鸟驿站（南门）" />
        </el-form-item>
        <el-form-item label="送达地点" required>
          <el-input v-model="form.receiveAddr" placeholder="例如：3 号宿舍楼 502" />
        </el-form-item>
        <el-form-item label="悬赏金额" required>
          <el-input-number v-model="form.reward" :min="1" :max="200" :precision="2" :step="1" />
          <span class="hint">元，平台按 10% 收取服务费</span>
        </el-form-item>
        <el-form-item label="截止时间" required>
          <el-date-picker v-model="form.deadline" type="datetime" placeholder="选择送达截止时间"
            value-format="YYYY-MM-DDTHH:mm:ss" style="width:260px" />
        </el-form-item>
        <el-form-item label="联系电话" required>
          <el-input v-model="form.contactPhone" placeholder="便于跑腿员联系您" style="width:260px" />
        </el-form-item>
        <el-form-item label="任务说明">
          <el-input v-model="form.description" type="textarea" :rows="4" maxlength="300" show-word-limit
            placeholder="补充物品信息、注意事项等" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="onSubmit">发布并支付</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { publishTask, categoryList } from '@/api'

const categories = ref([])
const loading = ref(false)
const form = reactive({
  categoryId: null, title: '', pickupAddr: '', receiveAddr: '', reward: 5,
  deadline: '', contactPhone: '', description: ''
})

const onSubmit = async () => {
  if (!form.categoryId || !form.title || !form.pickupAddr || !form.receiveAddr
      || !form.deadline || !form.contactPhone) {
    ElMessage.warning('请把带 * 的必填项填写完整')
    return
  }
  loading.value = true
  try {
    await publishTask(form)
    ElMessage.success('发布成功，悬赏金额已冻结')
    reset()
  } finally {
    loading.value = false
  }
}

const reset = () => {
  Object.assign(form, { categoryId: null, title: '', pickupAddr: '', receiveAddr: '',
    reward: 5, deadline: '', contactPhone: '', description: '' })
}

onMounted(async () => { categories.value = await categoryList() })
</script>

<style scoped>.hint { color: var(--app-muted); font-size:12px; margin-left:8px; }</style>
