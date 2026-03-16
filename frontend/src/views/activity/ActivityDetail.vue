<template>
  <div class="activity-detail">
    <el-card v-loading="loading">
      <template #header>
        <div class="header">
          <span>活动详情</span>
          <el-button @click="$router.back()">返回</el-button>
        </div>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="活动ID">{{ activity.id }}</el-descriptions-item>
        <el-descriptions-item label="活动标题">{{ activity.title }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ activity.startTime }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ activity.endTime }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusType(activity.status)">{{ statusText(activity.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="团长ID">{{ activity.leaderId }}</el-descriptions-item>
        <el-descriptions-item label="活动描述" :span="2">{{ activity.description }}</el-descriptions-item>
      </el-descriptions>
      <h4 style="margin: 20px 0 10px">活动商品</h4>
      <el-table :data="activity.products || []" stripe>
        <el-table-column prop="productId" label="商品ID" width="100" />
        <el-table-column prop="productName" label="商品名称" />
        <el-table-column prop="activityPrice" label="活动价" width="120">
          <template #default="{ row }">¥{{ row.activityPrice }}</template>
        </el-table-column>
        <el-table-column prop="activityStock" label="活动库存" width="100" />
        <el-table-column prop="soldQuantity" label="已售" width="80" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getActivityDetail } from '@/api/activity'

const route = useRoute()
const loading = ref(false)
const activity = ref({})

const statusText = s => ['未开始', '进行中', '已结束'][s] || '未知'
const statusType = s => ['info', 'success', 'warning'][s] || 'info'

onMounted(async () => {
  loading.value = true
  try {
    const res = await getActivityDetail(route.params.id)
    activity.value = res.data || {}
  } finally { loading.value = false }
})
</script>

<style scoped>
.header { display: flex; justify-content: space-between; align-items: center; }
</style>
