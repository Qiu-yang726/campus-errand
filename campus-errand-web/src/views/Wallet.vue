<template>
  <div class="page">
    <div class="stat-grid" style="margin-bottom:16px">
      <div class="stat-item"><div class="stat-label">可用余额(元)</div><div class="stat-value">{{ summary.balance }}</div></div>
      <div class="stat-item"><div class="stat-label">冻结金额(元)</div><div class="stat-value">{{ summary.frozenAmount }}</div></div>
      <div class="stat-item"><div class="stat-label">累计收入(元)</div><div class="stat-value">{{ summary.totalIncome }}</div></div>
      <div class="stat-item"><div class="stat-label">当前信用分</div><div class="stat-value">{{ summary.creditScore }}</div></div>
    </div>
    <div class="card">
      <div class="toolbar">
        <el-button type="primary" @click="openRecharge">充值</el-button>
        <el-button @click="openWithdraw">提现</el-button>
        <el-select v-model="type" placeholder="流水类型" style="width:150px" clearable @change="load">
          <el-option label="充值" value="recharge" />
          <el-option label="支付" value="pay" />
          <el-option label="跑腿收入" value="income" />
          <el-option label="平台佣金" value="commission" />
          <el-option label="退款" value="refund" />
          <el-option label="提现" value="withdraw" />
        </el-select>
      </div>
      <el-table :data="records" border>
        <el-table-column prop="createTime" label="时间" width="170" />
        <el-table-column prop="type" label="类型" width="110">
          <template #default="{ row }">{{ typeText(row.type) }}</template>
        </el-table-column>
        <el-table-column prop="amount" label="变动金额" width="120">
          <template #default="{ row }">
            <span :style="{ color: row.amount > 0 ? '#16a34a' : '#dc2626' }">{{ row.amount > 0 ? '+' : '' }}{{ row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="balance" label="变动后余额" width="120" />
        <el-table-column prop="remark" label="备注" min-width="180" />
      </el-table>
      <el-pagination style="margin-top:12px;justify-content:flex-end" layout="total, prev, pager, next"
        :total="total" :page-size="10" v-model:current-page="pageNum" @current-change="load" />
    </div>

    <el-dialog v-model="dialog" :title="dialogTitle" width="380px">
      <el-input-number v-model="amount" :min="1" :max="maxAmount" :precision="2" style="width:100%" />
      <p class="hint">{{ dialogTip }}</p>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="submit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { walletSummary, walletRecords, recharge, withdraw } from '@/api'

const summary = ref({})
const records = ref([])
const total = ref(0)
const pageNum = ref(1)
const type = ref('')
const dialog = ref(false)
const dialogTitle = ref('')
const dialogTip = ref('')
const amount = ref(50)
const maxAmount = ref(500)
const mode = ref('recharge')

const typeText = t => ({ recharge: '充值', pay: '支付', income: '跑腿收入',
  commission: '平台佣金', refund: '退款', withdraw: '提现' }[t] || t)

const loadSummary = async () => { summary.value = await walletSummary() }
const load = async () => {
  const data = await walletRecords({ pageNum: pageNum.value, pageSize: 10, type: type.value })
  records.value = data.records
  total.value = data.total
}

const openRecharge = () => {
  mode.value = 'recharge'
  dialogTitle.value = '账户充值'
  dialogTip.value = '单次充值 1 至 500 元，单日累计不超过 2000 元'
  amount.value = 50
  maxAmount.value = 500
  dialog.value = true
}

const openWithdraw = () => {
  mode.value = 'withdraw'
  dialogTitle.value = '余额提现'
  dialogTip.value = '余额满 10 元可提现，提现金额为整数元，T+1 到账'
  amount.value = 10
  maxAmount.value = 100000
  dialog.value = true
}

const submit = async () => {
  if (mode.value === 'recharge') {
    await recharge({ amount: amount.value, payType: 'alipay' })
    ElMessage.success('充值成功')
  } else {
    await withdraw({ amount: amount.value })
    ElMessage.success('提现申请已提交')
  }
  dialog.value = false
  loadSummary()
  load()
}

loadSummary()
load()
</script>

<style scoped>.hint { color: var(--app-muted); font-size:12px; line-height:1.6; }</style>
