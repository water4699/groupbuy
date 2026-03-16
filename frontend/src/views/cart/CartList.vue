<template>
  <div class="cart-page">
    <el-card>
      <template #header>
        <div class="header">
          <span>购物车 ({{ cartStore.totalCount }}件)</span>
          <el-button type="danger" size="small" @click="handleClear" :disabled="cartStore.items.length === 0">清空购物车</el-button>
        </div>
      </template>

      <el-table :data="cartStore.items" stripe v-if="cartStore.items.length > 0">
        <el-table-column label="商品" min-width="250">
          <template #default="{ row }">
            <div class="product-info">
              <el-image v-if="row.mainImage" :src="row.mainImage" style="width: 60px; height: 60px; margin-right: 12px" fit="cover" />
              <div v-else class="img-placeholder">暂无图片</div>
              <span class="product-name">{{ row.productName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" width="120" align="center">
          <template #default="{ row }">
            <span class="price">¥{{ row.price.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="数量" width="160" align="center">
          <template #default="{ row }">
            <el-input-number v-model="row.quantity" :min="1" :max="row.stock" size="small"
              @change="(val) => cartStore.updateQuantity(row.productId, val, row.activityId)" />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120" align="center">
          <template #default="{ row }">
            <span class="subtotal">¥{{ (row.price * row.quantity).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center">
          <template #default="{ row }">
            <el-button type="danger" size="small" text @click="cartStore.removeItem(row.productId, row.activityId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-else description="购物车是空的，快去选购商品吧~">
        <el-button type="primary" @click="$router.push('/products')">去选购</el-button>
      </el-empty>

      <!-- 结算栏 -->
      <div class="checkout-bar" v-if="cartStore.items.length > 0">
        <div class="total-info">
          共 <b>{{ cartStore.totalCount }}</b> 件商品，合计：
          <span class="total-amount">¥{{ cartStore.totalAmount.toFixed(2) }}</span>
        </div>
        <el-button type="primary" size="large" @click="$router.push('/checkout')">去结算</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { useCartStore } from '@/stores/cart'
import { ElMessage, ElMessageBox } from 'element-plus'

const cartStore = useCartStore()

const handleClear = () => {
  ElMessageBox.confirm('确定要清空购物车吗？', '提示', { type: 'warning' })
    .then(() => {
      cartStore.clearCart()
      ElMessage.success('购物车已清空')
    })
    .catch(() => {})
}
</script>

<style scoped>
.header { display: flex; justify-content: space-between; align-items: center; }
.product-info { display: flex; align-items: center; }
.product-name { font-weight: 500; }
.img-placeholder { width: 60px; height: 60px; margin-right: 12px; background: #f5f7fa; display: flex; align-items: center; justify-content: center; color: #ccc; font-size: 12px; border-radius: 4px; }
.price { color: #409EFF; }
.subtotal { color: #F56C6C; font-weight: bold; font-size: 15px; }
.checkout-bar { display: flex; justify-content: flex-end; align-items: center; margin-top: 20px; padding-top: 20px; border-top: 1px solid #eee; }
.total-info { margin-right: 20px; font-size: 14px; }
.total-amount { color: #F56C6C; font-size: 20px; font-weight: bold; }
</style>
