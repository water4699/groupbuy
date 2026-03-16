<template>
  <div class="smart-analysis">
    <!-- 顶部Tab切换 -->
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
import { ref } from 'vue'
import { getForecast, getRecommend, getCluster, getRestock } from '@/api/smart'
import { ElMessage } from 'element-plus'

const activeTab = ref('forecast')

// ===== 销量预测 =====
const forecastDays = ref(7)
const forecastLoading = ref(false)
const forecastData = ref([])
const loadForecast = async () => {
  forecastLoading.value = true
  try {
    const res = await getForecast({ days: forecastDays.value })
    forecastData.value = res.data || []
    ElMessage.success(`预测完成，共 ${forecastData.value.length} 个商品`)
  } catch (e) {
    ElMessage.error('预测服务暂不可用，请确保Python微服务已启动')
  } finally { forecastLoading.value = false }
}

// ===== 智能推荐 =====
const recommendLimit = ref(10)
const recommendLoading = ref(false)
const recommendData = ref([])
const loadRecommend = async () => {
  recommendLoading.value = true
  try {
    const res = await getRecommend({ limit: recommendLimit.value })
    recommendData.value = res.data || []
  } catch (e) {
    ElMessage.error('推荐服务暂不可用')
  } finally { recommendLoading.value = false }
}
const scoreColor = (score) => {
  if (score >= 80) return '#67C23A'
  if (score >= 50) return '#E6A23C'
  return '#909399'
}

// ===== 用户聚类 =====
const clusterLoading = ref(false)
const clusterData = ref(null)
const loadCluster = async () => {
  clusterLoading.value = true
  try {
    const res = await getCluster()
    clusterData.value = res.data || null
    if (clusterData.value) {
      ElMessage.success(`聚类完成，K=${clusterData.value.n_clusters}，轮廓系数=${clusterData.value.silhouette_score}`)
    }
  } catch (e) {
    ElMessage.error('聚类服务暂不可用')
  } finally { clusterLoading.value = false }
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
const loadRestock = async () => {
  restockLoading.value = true
  try {
    const res = await getRestock({ safetyDays: safetyDays.value })
    restockData.value = res.data || []
    ElMessage.success(`分析完成，${restockData.value.length} 个商品需要补货`)
  } catch (e) {
    ElMessage.error('补货分析服务暂不可用')
  } finally { restockLoading.value = false }
}

// 自动加载当前tab
const onTabChange = (name) => {
  if (name === 'forecast' && forecastData.value.length === 0) loadForecast()
  if (name === 'recommend' && recommendData.value.length === 0) loadRecommend()
  if (name === 'cluster' && !clusterData.value) loadCluster()
  if (name === 'restock' && restockData.value.length === 0) loadRestock()
}
</script>

<style scoped>
.tab-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 5px; }
.tab-desc { color: #666; font-size: 13px; }
.stat-card { text-align: center; }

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
