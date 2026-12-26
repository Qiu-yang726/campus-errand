<template>
  <div class="page">
    <!-- 管理员视角：认证审核 -->
    <div class="card" v-if="isAdmin">
      <div class="toolbar">
        <el-select v-model="query.auditStatus" placeholder="审核状态" style="width:150px" clearable @change="load">
          <el-option label="待审核" value="pending" />
          <el-option label="已通过" value="passed" />
          <el-option label="已驳回" value="rejected" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="姓名 / 学号" style="width:180px" clearable />
        <el-button type="primary" @click="load">查询</el-button>
      </div>
      <el-table :data="list" border>
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="studentNo" label="学号" width="140" />
        <el-table-column prop="idCardNo" label="身份证号" width="190" />
        <el-table-column prop="createTime" label="提交时间" width="170" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="{ pending: 'warning', passed: 'success', rejected: 'danger' }[row.auditStatus]">
              {{ { pending: '待审核', passed: '已通过', rejected: '已驳回' }[row.auditStatus] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditRemark" label="审核意见" min-width="140" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <template v-if="row.auditStatus === 'pending'">
              <el-button link type="success" @click="audit(row, 'passed')">通过</el-button>
              <el-button link type="danger" @click="audit(row, 'rejected')">驳回</el-button>
            </template>
            <span v-else>已处理</span>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination style="margin-top:12px;justify-content:flex-end" layout="total, prev, pager, next"
        :total="total" :page-size="query.pageSize" v-model:current-page="query.pageNum" @current-change="load" />
    </div>

    <!-- 学生 / 跑腿员视角：提交认证 -->
    <div class="card" v-else style="max-width:620px">
      <div class="card-title">跑腿员实名认证</div>
      <el-alert v-if="cert" :title="statusTip" :type="statusType" :closable="false" style="margin-bottom:16px" />
      <el-form :model="form" label-width="100px">
        <el-form-item label="真实姓名"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="学号"><el-input v-model="form.studentNo" /></el-form-item>
        <el-form-item label="身份证号"><el-input v-model="form.idCardNo" /></el-form-item>
        <el-form-item label="证件正面"><el-input v-model="form.idCardFront" placeholder="图片地址" /></el-form-item>
        <el-form-item label="证件反面"><el-input v-model="form.idCardBack" placeholder="图片地址" /></el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submit">提交认证</el-button>
          <span class="hint">提交后由管理员在 1 个工作日内审核</span>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageCert, auditCert, submitCert, myCert } from '@/api'
import user from '@/store/user'

const isAdmin = computed(() => user.role === 'admin')
const list = ref([])
const total = ref(0)
const cert = ref(null)
const query = reactive({ pageNum: 1, pageSize: 10, auditStatus: 'pending', keyword: '' })
const form = reactive({ realName: '', studentNo: '', idCardNo: '', idCardFront: '', idCardBack: '' })

const statusTip = computed(() => cert.value
  ? ({ pending: '认证审核中，请耐心等待', passed: '认证已通过，可以开始接单',
       rejected: '认证被驳回：' + (cert.value.auditRemark || '资料不清晰') }[cert.value.auditStatus])
  : '尚未提交认证')
const statusType = computed(() => cert.value
  ? ({ pending: 'warning', passed: 'success', rejected: 'error' }[cert.value.auditStatus]) : 'info')

const load = async () => {
  const data = await pageCert(query)
  list.value = data.records
  total.value = data.total
}

const audit = async (row, status) => {
  let remark = ''
  if (status === 'rejected') {
    const r = await ElMessageBox.prompt('请填写驳回原因', '驳回认证', { inputPattern: /\S+/, inputErrorMessage: '原因不能为空' })
    remark = r.value
  }
  await auditCert({ id: row.id, auditStatus: status, auditRemark: remark })
  ElMessage.success('审核完成')
  load()
}

const submit = async () => {
  if (!form.realName || !form.studentNo || !form.idCardNo || !form.idCardFront || !form.idCardBack) {
    ElMessage.warning('请填写完整资料')
    return
  }
  await submitCert(form)
  ElMessage.success('提交成功，等待审核')
  cert.value = await myCert()
}

onMounted(async () => {
  if (isAdmin.value) { load() } else { cert.value = await myCert() }
})
</script>

<style scoped>.hint { color: var(--app-muted); font-size:12px; margin-left:12px; }</style>
