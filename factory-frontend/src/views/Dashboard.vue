<template>
  <div class="dashboard-container">
    <div class="header-section">
      <h2 class="page-title">生产概览</h2>
      <p class="page-subtitle">实时指标与分析数据</p>
    </div>

    <!-- Metric Cards -->
    <el-row :gutter="24" class="metric-row">
      <el-col :span="6" v-for="(metric, index) in metrics" :key="index">
        <div class="glass-panel metric-card" :style="{ '--glow-color': metric.color }">
          <div class="card-icon" :style="{ color: metric.color, backgroundColor: `${metric.color}20` }">
            <el-icon :size="28"><component :is="metric.icon" /></el-icon>
          </div>
          <div class="card-content">
            <div class="card-title">{{ metric.title }}</div>
            <div class="card-value">{{ metric.value }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- Charts Section -->
    <el-row :gutter="24" class="chart-row">
      <el-col :span="16">
        <div class="glass-panel chart-container">
          <h3 class="section-title">近7日产量趋势</h3>
          <div ref="lineChartRef" class="echarts-box"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="glass-panel chart-container">
          <h3 class="section-title">质检分布</h3>
          <div ref="pieChartRef" class="echarts-box"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, shallowRef } from 'vue'
import * as echarts from 'echarts'
import { getMetrics, getProductionTrend, getQualityDistribution } from '../api/dashboard'

const lineChartRef = shallowRef(null)
const pieChartRef = shallowRef(null)

const metrics = ref([
  { title: '今日订单', value: '--', icon: 'Document', color: '#3b82f6' },
  { title: '活跃工单', value: '--', icon: 'List', color: '#8b5cf6' },
  { title: '待检任务', value: '--', icon: 'Clock', color: '#f59e0b' },
  { title: '良率', value: '--', icon: 'Check', color: '#10b981' }
])

const loadData = async () => {
  try {
    const res = await getMetrics()
    const m = res.data || res
    metrics.value[0].value = m.todayOrders
    metrics.value[1].value = m.activeWorkOrders
    metrics.value[2].value = m.pendingQC
    metrics.value[3].value = m.yieldRate + '%'
  } catch (e) { /* use defaults */ }
}

onMounted(async () => {
  await loadData()
  initLineChart()
  initPieChart()

  window.addEventListener('resize', () => {
    lineChartRef.value?.chart?.resize()
    pieChartRef.value?.chart?.resize()
  })
})

const initLineChart = async () => {
  if (!lineChartRef.value) return
  const chart = echarts.init(lineChartRef.value)
  lineChartRef.value.chart = chart

  let xData = ['Mon','Tue','Wed','Thu','Fri','Sat','Sun']
  let yData = [0, 0, 0, 0, 0, 0, 0]

  try {
    const res = await getProductionTrend()
    const trendData = res.data || res
    if (trendData?.length > 0) {
      xData = trendData.map(d => d.date)
      yData = trendData.map(d => d.quantity)
    }
  } catch (e) { /* default */ }

  const darkTooltip = {
    backgroundColor: 'rgba(21, 27, 51, 0.95)',
    borderColor: 'rgba(148, 163, 184, 0.15)',
    borderWidth: 1,
    textStyle: { color: '#f1f5f9', fontSize: 12 }
  }

  chart.setOption({
    backgroundColor: 'transparent',
    tooltip: { trigger: 'axis', ...darkTooltip },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category', boundaryGap: false, data: xData,
      axisLine: { lineStyle: { color: 'rgba(148, 163, 184, 0.2)' } },
      axisLabel: { color: '#94a3b8' }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: 'rgba(148, 163, 184, 0.08)' } },
      axisLabel: { color: '#94a3b8' }
    },
    series: [{
      name: '产量', type: 'line', smooth: true, symbol: 'circle', symbolSize: 6,
      lineStyle: { width: 3, color: '#3b82f6' },
      itemStyle: { color: '#3b82f6', borderColor: '#0b1020', borderWidth: 2 },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(59, 130, 246, 0.45)' },
          { offset: 1, color: 'rgba(59, 130, 246, 0)' }
        ])
      },
      data: yData
    }]
  })
}

const initPieChart = async () => {
  if (!pieChartRef.value) return
  const chart = echarts.init(pieChartRef.value)
  pieChartRef.value.chart = chart

  const darkTooltip = {
    backgroundColor: 'rgba(21, 27, 51, 0.95)',
    borderColor: 'rgba(148, 163, 184, 0.15)',
    borderWidth: 1,
    textStyle: { color: '#f1f5f9', fontSize: 13 }
  }

  let data = [{ value: 0, name: '合格', itemStyle: { color: '#10b981' } }, { value: 0, name: '不合格', itemStyle: { color: '#ef4444' } }]
  try {
    const res = await getQualityDistribution()
    const qcData = res.data || res
    if (qcData?.length > 0) {
      data = qcData.map(d => ({
        value: d.value, name: d.name,
        itemStyle: { color: d.name === '合格' ? '#10b981' : '#ef4444' }
      }))
    }
  } catch (e) { /* default */ }

  chart.setOption({
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'item',
      ...darkTooltip,
      confine: true,
      padding: [8, 14],
      extraCssText: 'box-shadow: 0 4px 24px rgba(0,0,0,0.4); border-radius: 8px;',
      position: function (point, params, dom, rect, size) {
        const offsetX = 15
        const offsetY = 15
        const tipW = size.contentSize[0] + 28
        const tipH = size.contentSize[1] + 16
        let x = point[0] + offsetX
        let y = point[1] + offsetY
        if (x + tipW > size.viewSize[0]) x = point[0] - tipW - offsetX
        if (y + tipH > size.viewSize[1]) y = point[1] - tipH - offsetY
        x = Math.max(8, x)
        y = Math.max(8, y)
        return [x, y]
      },
      formatter: function (params) {
        return '<div style="font-weight:600;">' + params.marker + ' ' + params.name +
               '</div><div style="font-size:12px;color:#94a3b8;margin-top:3px;">' +
               '数量: ' + params.value + ' · ' + (params.percent || 0).toFixed(1) + '%</div>'
      }
    },
    legend: {
      bottom: '8%',
      textStyle: { color: '#94a3b8', fontSize: 13 },
      itemWidth: 12,
      itemHeight: 12
    },
    series: [{
      name: '质量',
      type: 'pie',
      radius: ['50%', '72%'],
      center: ['50%', '48%'],
      avoidLabelOverlap: true,
      itemStyle: {
        borderRadius: 8,
        borderColor: '#0b1020',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        scale: true,
        scaleSize: 8,
        label: { show: false }
      },
      labelLine: { show: false },
      data
    }]
  })
}
</script>

<style scoped>
.dashboard-container { animation: fadeIn 0.5s ease; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
.header-section { margin-bottom: 24px; }
.page-title { margin: 0 0 8px 0; font-size: 28px; font-weight: 600; color: var(--text-primary); }
.page-subtitle { margin: 0; color: var(--text-secondary); font-size: 14px; }
.metric-row { margin-bottom: 24px; }
.metric-card { padding: 20px; display: flex; align-items: flex-start; gap: 20px; position: relative; overflow: hidden; transition: transform 0.3s ease; }
.metric-card::before { content: ''; position: absolute; top: 0; left: 0; width: 100%; height: 100%; background: radial-gradient(circle at top right, var(--glow-color) 0%, transparent 40%); opacity: 0.1; }
.metric-card:hover { transform: translateY(-5px); }
.card-icon { width: 56px; height: 56px; border-radius: 16px; display: flex; justify-content: center; align-items: center; flex-shrink: 0; }
.card-content { flex: 1; }
.card-title { color: var(--text-secondary); font-size: 14px; margin-bottom: 8px; }
.card-value { font-size: 32px; font-weight: 700; color: var(--text-primary); }
.chart-row { margin-bottom: 24px; }
.chart-container { padding: 24px; height: 400px; display: flex; flex-direction: column; }
.section-title { margin: 0 0 16px 0; font-size: 16px; font-weight: 600; color: var(--text-primary); }
.echarts-box { flex: 1; width: 100%; }
</style>