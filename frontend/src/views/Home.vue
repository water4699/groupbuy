<template>
  <div class="home">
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

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header><span>订单状态分布</span></template>
          <div v-if="Object.keys(stats.orderStatusDistribution).length">
            <div v-for="(count, name) in stats.orderStatusDistribution" :key="name" class="status-row">
              <span class="status-label">{{ name }}</span>
              <el-progress :percentage="totalOrders > 0 ? Math.round(count / totalOrders * 100) : 0" :format="() => count + '单'" />
            </div>
          </div>
          <el-empty v-else description="暂无数据" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header><span>团长销售排行</span></template>
          <el-table :data="stats.topLeaders" stripe size="small">
            <el-table-column prop="leaderName" label="团长" />
            <el-table-column prop="totalSales" label="销售额" width="120">
              <template #default="{ row }">¥{{ row.totalSales }}</template>
            </el-table-column>
            <el-table-column prop="totalOrders" label="订单数" width="80" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px">
      <template #header><span>热销商品 Top 5</span></template>
      <el-table :data="stats.topProducts" stripe>
        <el-table-column prop="productName" label="商品名称" />
        <el-table-column prop="groupPrice" label="团购价" width="120">
          <template #default="{ row }">¥{{ row.groupPrice }}</template>
        </el-table-column>
        <el-table-column prop="sales" label="销量" width="100" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '@/api/request'

const stats = ref({
  totalProducts: 0, totalActivities: 0, todayOrders: 0, totalLeaders: 0,
  totalUsers: 0, totalOrders: 0, totalSales: 0, todaySales: 0,
  orderStatusDistribution: {},
  topProducts: [],
  topLeaders: []
})

const totalOrders = computed(() => {
  return Object.values(stats.value.orderStatusDistribution).reduce((a, b) => a + b, 0)
})

onMounted(async () => {
  try {
    const res = await request.get('/admin/dashboard')
    if (res.data) {
      stats.value = { ...stats.value, ...res.data }
    }
  } catch (e) {
    console.error('获取仪表盘数据失败', e)
  }
})
</script>

<style scoped>
.stat-card { text-align: center; }
.status-row { display: flex; align-items: center; margin-bottom: 8px; }
.status-label { width: 60px; flex-shrink: 0; font-size: 13px; color: #666; }
.status-row .el-progress { flex: 1; }
</style>
