<template>
  <div class="order-list">
    <el-card>
      <template #header>
        <div class="header">
          <span>订单列表</span>
          <el-button type="success" size="small" @click="handleExport" :disabled="list.length === 0">导出Excel</el-button>
        </div>
      </template>
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item>
          <el-select v-model="query.status" placeholder="订单状态" clearable>
            <el-option label="待支付" :value="0" />
            <el-option label="已支付" :value="1" />
            <el-option label="配送中" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已取消" :value="4" />
            <el-option label="已退款" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-input v-model="query.keyword" placeholder="搜索订单号" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">搜索</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="receiverName" label="收货人" width="100" />
        <el-table-column prop="totalAmount" label="总金额" width="100">
          <template #default="{ row }">¥{{ row.totalAmount }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="170" />
        <el-table-column label="操作" width="280">
          <template #default="{ row }">
            <el-button size="small" @click="$router.push(`/orders/${row.id}`)">详情</el-button>
            <el-button size="small" type="success" v-if="row.status === 0" @click="handlePay(row.id)">支付</el-button>
            <el-button size="small" type="warning" v-if="row.status === 0" @click="handleCancel(row.id)">取消</el-button>
            <el-button size="small" type="primary" v-if="row.status === 1" @click="handleDeliver(row.id)">发货</el-button>
            <el-button size="small" type="success" v-if="row.status === 2" @click="handleConfirm(row.id)">确认收货</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="fetchData"
        style="margin-top: 20px"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getOrderList, getUserOrders, getLeaderOrders, payOrder, cancelOrder, deliverOrder, confirmOrder } from '@/api/order'
import { ElMessage } from 'element-plus'
import { exportCSV } from '@/utils/export'

const userStore = useUserStore()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ status: null, keyword: '', pageNum: 1, pageSize: 10 })

const statusText = s => ['待支付', '已支付', '配送中', '已完成', '已取消', '已退款'][s] || '未知'
const statusType = s => ['warning', 'primary', '', 'success', 'info', 'danger'][s] || 'info'

const fetchData = async () => {
  loading.value = true
  try {
    const params = { pageNum: query.pageNum, pageSize: query.pageSize }
    if (query.status !== null && query.status !== '') params.status = query.status
    if (query.keyword) params.keyword = query.keyword

    let res
    const role = userStore.user?.role
    if (role === 'ADMIN') {
      res = await getOrderList(params)
    } else if (role === 'LEADER') {
      params.leaderId = userStore.user?.id
      res = await getLeaderOrders(params)
    } else {
      params.userId = userStore.user?.id
      res = await getUserOrders(params)
    }
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error('获取订单失败', e)
  } finally {
    loading.value = false
  }
}

const handlePay = async id => { await payOrder(id); ElMessage.success('支付成功'); fetchData() }
const handleCancel = async id => { await cancelOrder(id); ElMessage.success('已取消'); fetchData() }
const handleDeliver = async id => { await deliverOrder(id); ElMessage.success('已发货'); fetchData() }
const handleConfirm = async id => { await confirmOrder(id); ElMessage.success('已确认收货'); fetchData() }

const handleExport = () => {
  const columns = [
    { key: 'orderNo', label: '订单号' },
    { key: 'receiverName', label: '收货人' },
    { key: 'receiverPhone', label: '联系电话' },
    { key: 'receiverAddress', label: '收货地址' },
    { key: 'totalAmount', label: '总金额' },
    { key: 'payAmount', label: '实付金额' },
    { key: 'statusLabel', label: '订单状态' },
    { key: 'createTime', label: '下单时间' }
  ]
  const exportData = list.value.map(row => ({ ...row, statusLabel: statusText(row.status) }))
  exportCSV(exportData, columns, '订单数据')
  ElMessage.success('导出成功')
}

onMounted(fetchData)
</script>

<style scoped>
.header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 20px; }
</style>
