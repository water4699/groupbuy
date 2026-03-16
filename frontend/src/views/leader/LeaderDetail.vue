<template>
  <div class="leader-detail">
    <el-card v-loading="loading">
      <template #header>
        <div class="header">
          <span>团长详情</span>
          <el-button @click="$router.back()">返回</el-button>
        </div>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="团长ID">{{ leader.id }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ leader.name }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ leader.phone }}</el-descriptions-item>
        <el-descriptions-item label="所属社区">{{ leader.community }}</el-descriptions-item>
        <el-descriptions-item label="详细地址" :span="2">{{ leader.address }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusType(leader.status)">{{ leader.statusDesc }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="佣金比例">{{ (leader.commissionRate * 100).toFixed(1) }}%</el-descriptions-item>
        <el-descriptions-item label="累计销售额">¥{{ leader.totalSales }}</el-descriptions-item>
        <el-descriptions-item label="累计订单">{{ leader.totalOrders }}</el-descriptions-item>
        <el-descriptions-item label="累计佣金">¥{{ leader.totalCommission }}</el-descriptions-item>
        <el-descriptions-item label="可提现佣金">¥{{ leader.availableCommission }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ leader.createTime }}</el-descriptions-item>
        <el-descriptions-item label="审核时间">{{ leader.auditTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审核备注" :span="2">{{ leader.auditRemark || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getLeaderDetail } from '@/api/leader'

const route = useRoute()
const loading = ref(false)
const leader = ref({})

const statusType = s => ['warning', 'success', 'danger'][s] || 'info'

onMounted(async () => {
  loading.value = true
  try {
    const res = await getLeaderDetail(route.params.id)
    leader.value = res.data || {}
  } finally { loading.value = false }
})
</script>

<style scoped>
.header { display: flex; justify-content: space-between; align-items: center; }
</style>
