<template>
  <div class="home">
    <!-- 核心KPI卡片 -->
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="商品总数" :value="stats.totalProducts" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="进行中活动" :value="stats.totalActivities" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="今日订单" :value="stats.todayOrders" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="团长数量" :value="stats.totalLeaders" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="总用户数" :value="stats.totalUsers" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="总订单数" :value="stats.totalOrders" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="总销售额" :value="stats.totalSales" prefix="¥" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="今日销售额" :value="stats.todaySales" prefix="¥" />
        </el-card>
      </el-col>
    </el-row>

    <!-- ECharts 图表区域 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header><span>近7天销售趋势</span></template>
          <div ref="salesChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header><span>近7天订单趋势</span></template>
          <div ref="ordersChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header><span>订单状态分布</span></template>
          <div ref="statusChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header><span>热销商品 Top 5</span></template>
          <div ref="hotChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 团长排行表格 -->
    <el-card style="margin-top: 20px">
      <template #header><span>团长销售排行</span></template>
      <el-table :data="stats.topLeaders" stripe>
        <el-table-column prop="leaderName" label="团长" />
        <el-table-column prop="totalSales" label="销售额" width="150">
          <template #default="{ row }">¥{{ row.totalSales }}</template>
        </el-table-column>
        <el-table-column prop="totalOrders" label="订单数" width="100" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import request from '@/api/request'

const stats = ref({
  totalProducts: 0, totalActivities: 0, todayOrders: 0, totalLeaders: 0,
  totalUsers: 0, totalOrders: 0, totalSales: 0, todaySales: 0,
  orderStatusDistribution: {},
  dailySalesTrend: [],
  dailyOrdersTrend: [],
  topProducts: [],
  topLeaders: []
})

const salesChartRef = ref(null)
const ordersChartRef = ref(null)
const statusChartRef = ref(null)
const hotChartRef = ref(null)

let salesChart = null
let ordersChart = null
let statusChart = null
let hotChart = null

const initCharts = () => {
  // 近7天销售额折线图
  salesChart = echarts.init(salesChartRef.value)
  const salesDates = stats.value.dailySalesTrend.map(d => d.date?.substring(5) || '')
  const salesAmounts = stats.value.dailySalesTrend.map(d => d.amount || 0)
  salesChart.setOption({
    tooltip: { trigger: 'axis', formatter: '{b}<br/>销售额: ¥{c}' },
    grid: { left: 50, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: salesDates },
    yAxis: { type: 'value', axisLabel: { formatter: '¥{value}' } },
    series: [{
      data: salesAmounts, type: 'line', smooth: true,
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
        { offset: 0, color: 'rgba(64,158,255,0.3)' },
        { offset: 1, color: 'rgba(64,158,255,0.02)' }
      ])},
      lineStyle: { color: '#409EFF', width: 3 },
      itemStyle: { color: '#409EFF' }
    }]
  })

  // 近7天订单量柱状图
  ordersChart = echarts.init(ordersChartRef.value)
  const orderDates = stats.value.dailyOrdersTrend.map(d => d.date?.substring(5) || '')
  const orderCounts = stats.value.dailyOrdersTrend.map(d => d.count || 0)
  ordersChart.setOption({
    tooltip: { trigger: 'axis', formatter: '{b}<br/>订单数: {c}' },
    grid: { left: 40, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: orderDates },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      data: orderCounts, type: 'bar',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#67C23A' },
          { offset: 1, color: '#95d475' }
        ]),
        borderRadius: [4, 4, 0, 0]
      }
    }]
  })

  // 订单状态饼图
  statusChart = echarts.init(statusChartRef.value)
  const statusData = Object.entries(stats.value.orderStatusDistribution).map(([name, value]) => ({ name, value }))
  statusChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}单 ({d}%)' },
    legend: { orient: 'vertical', right: 10, top: 'center' },
    color: ['#E6A23C', '#409EFF', '#67C23A', '#304156', '#909399', '#F56C6C'],
    series: [{
      type: 'pie', radius: ['40%', '70%'], center: ['40%', '50%'],
      avoidLabelOverlap: true,
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
      data: statusData
    }]
  })

  // 热销商品横向柱状图
  hotChart = echarts.init(hotChartRef.value)
  const productNames = stats.value.topProducts.map(p => p.productName).reverse()
  const productSales = stats.value.topProducts.map(p => p.sales).reverse()
  hotChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 100, right: 30, top: 10, bottom: 20 },
    xAxis: { type: 'value', minInterval: 1 },
    yAxis: { type: 'category', data: productNames, axisLabel: { width: 80, overflow: 'truncate' } },
    series: [{
      data: productSales, type: 'bar',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#F56C6C' },
          { offset: 1, color: '#E6A23C' }
        ]),
        borderRadius: [0, 4, 4, 0]
      }
    }]
  })
}

const handleResize = () => {
  salesChart?.resize()
  ordersChart?.resize()
  statusChart?.resize()
  hotChart?.resize()
}

onMounted(async () => {
  try {
    const res = await request.get('/admin/dashboard')
    if (res.data) {
      stats.value = { ...stats.value, ...res.data }
    }
  } catch (e) {
    console.error('获取仪表盘数据失败', e)
  }
  await nextTick()
  initCharts()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  salesChart?.dispose()
  ordersChart?.dispose()
  statusChart?.dispose()
  hotChart?.dispose()
})
</script>

<style scoped>
.stat-card { text-align: center; }
.chart-box { width: 100%; height: 300px; }
</style>
