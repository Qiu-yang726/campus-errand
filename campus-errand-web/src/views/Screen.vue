<template>
  <div class="page">
    <div class="stat-grid" style="margin-bottom:16px">
      <div class="stat-item"><div class="stat-label">今日订单量</div><div class="stat-value">{{ d.orderCount || 0 }}</div></div>
      <div class="stat-item"><div class="stat-label">今日成交额(元)</div><div class="stat-value">{{ d.amount || 0 }}</div></div>
      <div class="stat-item"><div class="stat-label">活跃跑腿员</div><div class="stat-value">{{ d.runnerOnline || 0 }}</div></div>
      <div class="stat-item"><div class="stat-label">AI 咨询量</div><div class="stat-value">{{ d.aiCount || 0 }}</div></div>
    </div>
    <div class="screen-grid">
      <div class="card"><div class="card-title">近 7 日订单趋势</div><div ref="trendRef" style="height:290px"></div></div>
      <div class="card"><div class="card-title">分类任务占比</div><div ref="pieRef" style="height:290px"></div></div>
      <div class="card"><div class="card-title">今日各时段下单量</div><div ref="hourRef" style="height:270px"></div></div>
      <div class="card">
        <div class="card-title">跑腿员接单排行</div>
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

const axisStyle = {
  axisLine: { lineStyle: { color: '#e5e7eb' } },
  axisTick: { show: false },
  axisLabel: { color: '#8b93a1', fontSize: 11 },
  splitLine: { lineStyle: { color: '#f1f3f6' } }
}
const tipStyle = {
  backgroundColor: '#ffffff',
  borderColor: '#e5e7eb',
  borderWidth: 1,
  textStyle: { color: '#1f2329', fontSize: 12 },
  extraCssText: 'box-shadow:0 2px 8px rgba(16,24,40,.08);border-radius:8px;'
}

const render = () => {
  charts.forEach(c => c.dispose())
  charts = []

  const trend = echarts.init(trendRef.value)
  trend.setOption({
    tooltip: { trigger: 'axis', ...tipStyle },
    grid: { left: 12, right: 16, top: 24, bottom: 8, containLabel: true },
    xAxis: { type: 'category', boundaryGap: false, data: (d.value.trend || []).map(i => i.day), ...axisStyle },
    yAxis: { type: 'value', ...axisStyle },
    series: [{
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 5,
      lineStyle: { width: 2, color: '#2563eb' },
      itemStyle: { color: '#2563eb' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(37,99,235,0.14)' },
          { offset: 1, color: 'rgba(37,99,235,0.01)' }
        ])
      },
      data: (d.value.trend || []).map(i => i.total)
    }]
  })

  const pie = echarts.init(pieRef.value)
  pie.setOption({
    tooltip: { trigger: 'item', ...tipStyle },
    legend: { bottom: 0, textStyle: { color: '#6b7280', fontSize: 11 }, itemWidth: 10, itemHeight: 10 },
    color: ['#2563eb', '#60a5fa', '#93c5fd', '#34d399', '#fbbf24', '#cbd5e1'],
    series: [{
      type: 'pie',
      radius: ['45%', '68%'],
      center: ['50%', '45%'],
      itemStyle: { borderColor: '#ffffff', borderWidth: 2, borderRadius: 4 },
      label: { color: '#4b5563', fontSize: 11, formatter: '{b} {d}%' },
      data: (d.value.categoryStat || []).filter(i => i.total > 0).map(i => ({ name: i.name, value: i.total }))
    }]
  })

  const hour = echarts.init(hourRef.value)
  hour.setOption({
    tooltip: { trigger: 'axis', ...tipStyle },
    grid: { left: 12, right: 16, top: 24, bottom: 8, containLabel: true },
    xAxis: { type: 'category', data: (d.value.hourStat || []).map(i => i.hour + '时'), ...axisStyle },
    yAxis: { type: 'value', ...axisStyle },
    series: [{
      type: 'bar',
      barWidth: '50%',
      itemStyle: {
        borderRadius: [4, 4, 0, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#2563eb' },
          { offset: 1, color: '#93c5fd' }
        ])
      },
      data: (d.value.hourStat || []).map(i => i.total)
    }]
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

<style scoped>
.screen-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
@media (max-width: 900px) { .screen-grid { grid-template-columns: 1fr; } }
</style>
