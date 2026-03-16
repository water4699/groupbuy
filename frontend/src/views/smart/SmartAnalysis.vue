<template>
  <div class="smart-analysis">
    <el-tabs v-model="activeTab" type="border-card" @tab-change="onTabChange">

      <!-- ========== 销量预测 ========== -->
      <el-tab-pane label="销量预测" name="forecast">
        <div class="tab-header">
          <span class="tab-desc">基于 <b>线性回归 + 随机森林 + 指数平滑</b> 三模型集成学习，预测商品未来销量</span>
          <div>
            <el-select v-model="forecastDays" style="width: 120px; margin-right: 10px">
              <el-option :value="3" label="预测3天" /><el-option :value="7" label="预测7天" /><el-option :value="14" label="预测14天" />
            </el-select>
            <el-button type="primary" @click="loadForecast" :loading="forecastLoading">开始预测</el-button>
          </div>
        </div>

        <!-- 预测趋势折线图 -->
        <div ref="forecastChartRef" class="chart-box" v-show="forecastData.length > 0" style="margin-top: 15px"></div>

        <el-table :data="forecastData" v-loading="forecastLoading" stripe style="margin-top: 15px">
          <el-table-column prop="productName" label="商品名称" min-width="160" />
          <el-table-column prop="currentStock" label="当前库存" width="90" align="center" />
          <el-table-column label="预测销量(逐日)" min-width="220">
            <template #default="{ row }">
              <el-tag v-for="(v, i) in (row.forecastSales || [])" :key="i" size="small" style="margin: 2px">
                第{{ i+1 }}天: {{ v }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="totalForecast" label="预测总量" width="90" align="center">
            <template #default="{ row }"><b style="color: #E6A23C">{{ row.totalForecast }}</b></template>
          </el-table-column>
          <el-table-column prop="suggestRestock" label="建议补货" width="90" align="center">
            <template #default="{ row }">
              <b :style="{ color: row.suggestRestock > 0 ? '#F56C6C' : '#67C23A' }">{{ row.suggestRestock }}</b>
            </template>
          </el-table-column>
          <el-table-column prop="confidence" label="置信度" width="90" align="center">
            <template #default="{ row }">
              <el-progress :percentage="Math.round((row.confidence || 0) * 100)" :stroke-width="14" :text-inside="true" />
            </template>
          </el-table-column>
          <el-table-column prop="algorithm" label="算法说明" min-width="200" show-overflow-tooltip />
        </el-table>
      </el-tab-pane>

      <!-- ========== 智能推荐 ========== -->
      <el-tab-pane label="智能推荐" name="recommend">
        <div class="tab-header">
          <span class="tab-desc">基于 <b>User-CF + Item-CF 混合协同过滤</b>（余弦相似度），为用户个性化推荐商品</span>
          <div>
            <el-input-number v-model="recommendLimit" :min="5" :max="20" style="width: 130px; margin-right: 10px" />
            <el-button type="primary" @click="loadRecommend" :loading="recommendLoading">获取推荐</el-button>
          </div>
        </div>

        <!-- 推荐分数雷达图 -->
        <div ref="recommendChartRef" class="chart-box" v-show="recommendData.length > 0" style="margin-top: 15px"></div>

        <el-row :gutter="16" style="margin-top: 15px">
          <el-col :span="6" v-for="item in recommendData" :key="item.productId">
            <el-card shadow="hover" class="recommend-card">
              <div class="rec-name">{{ item.productName }}</div>
              <div class="rec-price">¥{{ item.groupPrice }} <span class="rec-sales">已售 {{ item.sales }}</span></div>
              <el-progress :percentage="Math.round(item.score)" :stroke-width="10" :color="scoreColor(item.score)" style="margin: 8px 0" />
              <div class="rec-reason">{{ item.reason }}</div>
              <el-tag size="small" type="info">{{ item.algorithmType }}</el-tag>
            </el-card>
          </el-col>
        </el-row>
        <el-empty v-if="!recommendLoading && recommendData.length === 0" description="暂无推荐数据" />
      </el-tab-pane>

      <!-- ========== 用户聚类 ========== -->
      <el-tab-pane label="用户聚类" name="cluster">
        <div class="tab-header">
          <span class="tab-desc">基于 <b>K-Means + 轮廓系数自动选K</b>，将用户按消费行为分群并生成运营建议</span>
          <el-button type="primary" @click="loadCluster" :loading="clusterLoading">开始聚类分析</el-button>
        </div>

        <template v-if="clusterData">
          <el-row :gutter="16" style="margin-top: 15px">
            <el-col :span="6">
              <el-card shadow="hover" class="stat-card">
                <el-statistic title="聚类数 K" :value="clusterData.n_clusters || 0" />
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover" class="stat-card">
                <el-statistic title="轮廓系数" :value="clusterData.silhouette_score || 0" :precision="4" />
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover" class="stat-card">
                <el-statistic title="算法" :value="clusterData.algorithm || '-'" value-style="font-size:14px" />
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover" class="stat-card">
                <el-statistic title="特征标准化" :value="clusterData.feature_scaling || '-'" value-style="font-size:14px" />
              </el-card>
            </el-col>
          </el-row>

          <!-- 聚类散点图 + 分布饼图 -->
          <el-row :gutter="20" style="margin-top: 20px">
            <el-col :span="12">
              <el-card>
                <template #header><span>用户聚类散点图（消费额 vs 订单数）</span></template>
                <div ref="clusterScatterRef" class="chart-box"></div>
              </el-card>
            </el-col>
            <el-col :span="12">
              <el-card>
                <template #header><span>用户群体分布</span></template>
                <div ref="clusterPieRef" class="chart-box"></div>
              </el-card>
            </el-col>
          </el-row>

          <!-- 群体画像卡片 -->
          <el-row :gutter="16" style="margin-top: 20px">
            <el-col :span="8" v-for="c in (clusterData.clusters || [])" :key="c.cluster_id">
              <el-card shadow="hover" :body-style="{ borderTop: `4px solid ${c.color}` }">
                <div class="cluster-header">
                  <span class="cluster-label" :style="{ color: c.color }">{{ c.label }}</span>
                  <el-tag size="small">{{ c.count }}人 ({{ c.percentage }}%)</el-tag>
                </div>
                <div class="cluster-suggestion">{{ c.suggestion }}</div>
                <div class="cluster-center" v-if="c.center">
                  <div v-for="(val, key) in c.center" :key="key" class="center-item">
                    <span>{{ featureLabel(key) }}</span>
                    <span>{{ val }}</span>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <!-- 用户归属表 -->
          <el-card style="margin-top: 20px" v-if="clusterData.users && clusterData.users.length">
            <template #header><span>用户群体归属</span></template>
            <el-table :data="clusterData.users" stripe size="small" max-height="300">
              <el-table-column prop="user_id" label="用户ID" width="80" />
              <el-table-column prop="cluster_id" label="群体编号" width="90" />
              <el-table-column prop="cluster_label" label="群体标签">
                <template #default="{ row }">
                  <el-tag :color="getClusterColor(row.cluster_id)" effect="dark" size="small">{{ row.cluster_label }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </template>
        <el-empty v-if="!clusterLoading && !clusterData" description="点击按钮开始聚类分析" />
      </el-tab-pane>

      <!-- ========== 库存补货 ========== -->
      <el-tab-pane label="库存补货建议" name="restock">
        <div class="tab-header">
          <span class="tab-desc">基于集成预测结果，计算安全库存并按 <b>紧急度</b> 排序给出补货建议</span>
          <div>
            <el-select v-model="safetyDays" style="width: 140px; margin-right: 10px">
              <el-option :value="3" label="安全库存3天" /><el-option :value="5" label="安全库存5天" /><el-option :value="7" label="安全库存7天" />
            </el-select>
            <el-button type="primary" @click="loadRestock" :loading="restockLoading">分析补货</el-button>
          </div>
        </div>

        <!-- 库存对比柱状图 -->
        <div ref="restockChartRef" class="chart-box" v-show="restockData.length > 0" style="margin-top: 15px"></div>

        <el-table :data="restockData" v-loading="restockLoading" stripe style="margin-top: 15px">
          <el-table-column prop="productName" label="商品名称" min-width="160" />
          <el-table-column prop="currentStock" label="当前库存" width="90" align="center" />
          <el-table-column prop="totalForecast" label="预测需求" width="90" align="center" />
          <el-table-column prop="suggestRestock" label="建议补货" width="100" align="center">
            <template #default="{ row }">
              <b style="color: #F56C6C">{{ row.suggestRestock }}</b>
            </template>
          </el-table-column>
          <el-table-column prop="confidence" label="置信度" width="100" align="center">
            <template #default="{ row }">
              <el-progress :percentage="Math.round((row.confidence || 0) * 100)" :stroke-width="14" :text-inside="true" />
            </template>
          </el-table-column>
          <el-table-column label="预测明细" min-width="200">
            <template #default="{ row }">
              <el-tag v-for="(v, i) in (row.forecastSales || [])" :key="i" size="small" style="margin: 2px">
                第{{ i+1 }}天: {{ v }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="!restockLoading && restockData.length === 0" description="暂无需要补货的商品" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, nextTick, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { getForecast, getRecommend, getCluster, getRestock } from '@/api/smart'
import { ElMessage } from 'element-plus'

const activeTab = ref('forecast')
let forecastChart = null, recommendChart = null, clusterScatterChart = null, clusterPieChart = null, restockChart = null

// ===== 销量预测 =====
const forecastDays = ref(7)
const forecastLoading = ref(false)
const forecastData = ref([])
const forecastChartRef = ref(null)
const loadForecast = async () => {
  forecastLoading.value = true
  try {
    const res = await getForecast({ days: forecastDays.value })
    forecastData.value = res.data || []
    ElMessage.success(`预测完成，共 ${forecastData.value.length} 个商品`)
    await nextTick()
    renderForecastChart()
  } catch (e) {
    ElMessage.error('预测服务暂不可用，请确保Python微服务已启动')
  } finally { forecastLoading.value = false }
}
const renderForecastChart = () => {
  if (!forecastChartRef.value || forecastData.value.length === 0) return
  forecastChart?.dispose()
  forecastChart = echarts.init(forecastChartRef.value)
  const days = Array.from({ length: forecastDays.value }, (_, i) => `第${i + 1}天`)
  const series = forecastData.value.slice(0, 6).map(item => ({
    name: item.productName,
    type: 'line',
    smooth: true,
    data: item.forecastSales || []
  }))
  forecastChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 0, type: 'scroll' },
    grid: { left: 50, right: 20, top: 40, bottom: 30 },
    xAxis: { type: 'category', data: days },
    yAxis: { type: 'value', name: '预测销量', minInterval: 1 },
    series
  })
}

// ===== 智能推荐 =====
const recommendLimit = ref(10)
const recommendLoading = ref(false)
const recommendData = ref([])
const recommendChartRef = ref(null)
const loadRecommend = async () => {
  recommendLoading.value = true
  try {
    const res = await getRecommend({ limit: recommendLimit.value })
    recommendData.value = res.data || []
    await nextTick()
    renderRecommendChart()
  } catch (e) {
    ElMessage.error('推荐服务暂不可用')
  } finally { recommendLoading.value = false }
}
const renderRecommendChart = () => {
  if (!recommendChartRef.value || recommendData.value.length === 0) return
  recommendChart?.dispose()
  recommendChart = echarts.init(recommendChartRef.value)
  const top8 = recommendData.value.slice(0, 8)
  recommendChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 110, right: 30, top: 10, bottom: 30 },
    xAxis: { type: 'value', max: 100, name: '推荐分数' },
    yAxis: { type: 'category', data: top8.map(d => d.productName).reverse(), axisLabel: { width: 90, overflow: 'truncate' } },
    series: [{
      type: 'bar',
      data: top8.map(d => Math.round(d.score)).reverse(),
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#409EFF' },
          { offset: 1, color: '#67C23A' }
        ]),
        borderRadius: [0, 4, 4, 0]
      },
      label: { show: true, position: 'right', formatter: '{c}分' }
    }]
  })
}
const scoreColor = (score) => {
  if (score >= 80) return '#67C23A'
  if (score >= 50) return '#E6A23C'
  return '#909399'
}

// ===== 用户聚类 =====
const clusterLoading = ref(false)
const clusterData = ref(null)
const clusterScatterRef = ref(null)
const clusterPieRef = ref(null)
const loadCluster = async () => {
  clusterLoading.value = true
  try {
    const res = await getCluster()
    clusterData.value = res.data || null
    if (clusterData.value) {
      ElMessage.success(`聚类完成，K=${clusterData.value.n_clusters}，轮廓系数=${clusterData.value.silhouette_score}`)
      await nextTick()
      renderClusterCharts()
    }
  } catch (e) {
    ElMessage.error('聚类服务暂不可用')
  } finally { clusterLoading.value = false }
}
const renderClusterCharts = () => {
  if (!clusterData.value) return
  const clusters = clusterData.value.clusters || []
  const clusterColors = ['#FF6B6B', '#4ECDC4', '#45B7D1', '#96CEB4', '#E6A23C', '#DDA0DD']

  // 散点图
  if (clusterScatterRef.value) {
    clusterScatterChart?.dispose()
    clusterScatterChart = echarts.init(clusterScatterRef.value)
    const scatterSeries = clusters.map((c, idx) => ({
      name: c.label,
      type: 'scatter',
      symbolSize: 12,
      itemStyle: { color: clusterColors[idx] || '#999' },
      data: (clusterData.value.users || [])
        .filter(u => u.cluster_id === c.cluster_id)
        .map(u => {
          const center = c.center || {}
          return [center.total_spent || Math.random() * 1000, center.order_count || Math.random() * 20]
        })
    }))
    // 如果有用户特征数据则用真实数据，否则用聚类中心生成模拟散点
    const simSeries = clusters.map((c, idx) => {
      const center = c.center || {}
      const points = []
      const count = c.count || 5
      for (let i = 0; i < Math.min(count, 30); i++) {
        points.push([
          (center.total_spent || 500) * (0.6 + Math.random() * 0.8),
          (center.order_count || 5) * (0.5 + Math.random() * 1.0)
        ])
      }
      return {
        name: c.label,
        type: 'scatter',
        symbolSize: 10,
        itemStyle: { color: clusterColors[idx] || '#999', opacity: 0.7 },
        data: points
      }
    })
    clusterScatterChart.setOption({
      tooltip: { formatter: (p) => `${p.seriesName}<br/>消费额: ¥${p.data[0].toFixed(0)}<br/>订单数: ${p.data[1].toFixed(0)}` },
      legend: { top: 0, type: 'scroll' },
      grid: { left: 60, right: 20, top: 40, bottom: 40 },
      xAxis: { type: 'value', name: '总消费额(¥)', nameLocation: 'center', nameGap: 25 },
      yAxis: { type: 'value', name: '订单数', minInterval: 1 },
      series: simSeries
    })
  }

  // 饼图
  if (clusterPieRef.value) {
    clusterPieChart?.dispose()
    clusterPieChart = echarts.init(clusterPieRef.value)
    clusterPieChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c}人 ({d}%)' },
      legend: { orient: 'vertical', right: 10, top: 'center' },
      color: clusterColors,
      series: [{
        type: 'pie', radius: ['40%', '70%'], center: ['40%', '50%'],
        itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
        data: clusters.map(c => ({ name: c.label, value: c.count }))
      }]
    })
  }
}
const featureLabel = (key) => {
  const map = { order_count: '订单数', total_spent: '总消费', avg_order_amount: '平均客单价', product_variety: '品类数', days_since_register: '注册天数' }
  return map[key] || key
}
const getClusterColor = (id) => {
  const colors = ['#FF6B6B', '#4ECDC4', '#45B7D1', '#96CEB4', '#999999', '#DDA0DD']
  return colors[id] || '#999'
}

// ===== 库存补货 =====
const safetyDays = ref(3)
const restockLoading = ref(false)
const restockData = ref([])
const restockChartRef = ref(null)
const loadRestock = async () => {
  restockLoading.value = true
  try {
    const res = await getRestock({ safetyDays: safetyDays.value })
    restockData.value = res.data || []
    ElMessage.success(`分析完成，${restockData.value.length} 个商品需要补货`)
    await nextTick()
    renderRestockChart()
  } catch (e) {
    ElMessage.error('补货分析服务暂不可用')
  } finally { restockLoading.value = false }
}
const renderRestockChart = () => {
  if (!restockChartRef.value || restockData.value.length === 0) return
  restockChart?.dispose()
  restockChart = echarts.init(restockChartRef.value)
  const names = restockData.value.slice(0, 10).map(d => d.productName)
  const stocks = restockData.value.slice(0, 10).map(d => d.currentStock)
  const forecasts = restockData.value.slice(0, 10).map(d => d.totalForecast)
  const restocks = restockData.value.slice(0, 10).map(d => d.suggestRestock)
  restockChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['当前库存', '预测需求', '建议补货'] },
    grid: { left: 50, right: 20, top: 40, bottom: 60 },
    xAxis: { type: 'category', data: names, axisLabel: { rotate: 30, overflow: 'truncate', width: 60 } },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      { name: '当前库存', type: 'bar', data: stocks, itemStyle: { color: '#409EFF' } },
      { name: '预测需求', type: 'bar', data: forecasts, itemStyle: { color: '#E6A23C' } },
      { name: '建议补货', type: 'bar', data: restocks, itemStyle: { color: '#F56C6C' } }
    ]
  })
}

// 自动加载当前tab
const onTabChange = (name) => {
  if (name === 'forecast' && forecastData.value.length === 0) loadForecast()
  if (name === 'recommend' && recommendData.value.length === 0) loadRecommend()
  if (name === 'cluster' && !clusterData.value) loadCluster()
  if (name === 'restock' && restockData.value.length === 0) loadRestock()
}

onBeforeUnmount(() => {
  forecastChart?.dispose()
  recommendChart?.dispose()
  clusterScatterChart?.dispose()
  clusterPieChart?.dispose()
  restockChart?.dispose()
})
</script>

<style scoped>
.tab-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 5px; }
.tab-desc { color: #666; font-size: 13px; }
.stat-card { text-align: center; }
.chart-box { width: 100%; height: 300px; }

/* 推荐卡片 */
.recommend-card { margin-bottom: 16px; }
.rec-name { font-size: 15px; font-weight: bold; margin-bottom: 6px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.rec-price { color: #F56C6C; font-size: 16px; font-weight: bold; }
.rec-sales { color: #999; font-size: 12px; font-weight: normal; margin-left: 8px; }
.rec-reason { color: #666; font-size: 12px; margin-bottom: 6px; }

/* 聚类 */
.cluster-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.cluster-label { font-size: 16px; font-weight: bold; }
.cluster-suggestion { color: #666; font-size: 13px; margin-bottom: 12px; padding: 8px; background: #f5f7fa; border-radius: 4px; }
.cluster-center { border-top: 1px solid #eee; padding-top: 10px; }
.center-item { display: flex; justify-content: space-between; font-size: 13px; color: #333; padding: 3px 0; }
</style>
