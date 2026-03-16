<template>
  <div class="product-detail">
    <el-card v-loading="loading">
      <template #header>
        <div class="header">
          <span>商品详情</span>
          <el-button @click="$router.back()">返回</el-button>
        </div>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="商品ID">{{ product.id }}</el-descriptions-item>
        <el-descriptions-item label="商品名称">{{ product.name }}</el-descriptions-item>
        <el-descriptions-item label="原价">¥{{ product.originalPrice }}</el-descriptions-item>
        <el-descriptions-item label="团购价">¥{{ product.groupPrice }}</el-descriptions-item>
        <el-descriptions-item label="库存">{{ product.stock }}</el-descriptions-item>
        <el-descriptions-item label="销量">{{ product.sales }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="product.status === 1 ? 'success' : 'info'">{{ product.status === 1 ? '上架' : '下架' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="单位">{{ product.unit }}</el-descriptions-item>
        <el-descriptions-item label="商品描述" :span="2">{{ product.description }}</el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getProductDetail } from '@/api/product'

const route = useRoute()
const loading = ref(false)
const product = ref({})

onMounted(async () => {
  loading.value = true
  try {
    const res = await getProductDetail(route.params.id)
    product.value = res.data || {}
  } finally { loading.value = false }
})
</script>

<style scoped>
.header { display: flex; justify-content: space-between; align-items: center; }
</style>
