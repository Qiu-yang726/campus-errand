<template>
  <div class="page">
    <div class="stat-grid" style="margin-bottom:16px">
      <div class="stat-item"><div class="stat-label">今日订单量</div><div class="stat-value">{{ d.orderCount || 0 }}</div></div>
      <div class="stat-item"><div class="stat-label">今日成交额(元)</div><div class="stat-value">{{ d.amount || 0 }}</div></div>
      <div class="stat-item"><div class="stat-label">活跃跑腿员</div><div class="stat-value">{{ d.runnerOnline || 0 }}</div></div>
      <div class="stat-item"><div class="stat-label">AI 咨询量</div><div class="stat-value">{{ d.aiCount || 0 }}</div></div>
    </div>
    <div style="display:grid;grid-template-columns:1fr 1fr;gap:16px">
      <div class="card"><div class="card-title">近 7 日订单趋势</div><div ref="trendRef" style="height:300px"></div></div>
      <div class="card"><div class="card-title">分类任务占比</div><div ref="pieRef" style="height:300px"></div></div>
      <div class="card"><div class="card-title">今日各时段下单量</div><div ref="hourRef" style="height:280px"></div></div>
      <div class="card"><div class="card-title">跑腿员接单排行</div>
        <el-table :data="d.rank || []" size="small">
          <el-table-column type="index" label="名次" width="70" />
          <el-table-column prop="name" label="跑腿员" />
          <el-table-column prop="total" label="完成单量" width="110" />
          <el-table-column prop="amount" label="交易额(元)" width="120" />
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { statOverview } from '@/api'

const d = ref({})
const trendRef = ref(null)
const pieRef = ref(null)
const hourRef = ref(null)
let charts = []
let timer = null

const render = () => {
  charts.forEach(c => c.dispose())
  charts = []
  const trend = echarts.init(trendRef.value)
  trend.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: (d.value.trend || []).map(i => i.day) },
    yAxis: { type: 'value' },
    series: [{ type: 'line', smooth: true, areaStyle: {}, data: (d.value.trend || []).map(i => i.total) }]
  })
  const pie = echarts.init(pieRef.value)
  pie.setOption({
    tooltip: { trigger: 'item' },
    series: [{
      type: 'pie', radius: ['40%', '68%'],
      data: (d.value.categoryStat || []).filter(i => i.total > 0).map(i => ({ name: i.name, value: i.total }))
    }]
  })
  const hour = echarts.init(hourRef.value)
  hour.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: (d.value.hourStat || []).map(i => i.hour + '时') },
    yAxis: { type: 'value' },
    series: [{ type: 'bar', barWidth: '50%', data: (d.value.hourStat || []).map(i => i.total) }]
  })
  charts.push(trend, pie, hour)
}

const load = async () => {
  d.value = await statOverview({})
  render()
}

const onResize = () => charts.forEach(c => c.resize())

onMounted(async () => {
  await load()
  timer = setInterval(load, 30000)
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  clearInterval(timer)
  window.removeEventListener('resize', onResize)
  charts.forEach(c => c.dispose())
})
</script>
