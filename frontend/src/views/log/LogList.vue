<template>
  <div class="log-page">
    <el-card>
      <template #header><span>操作日志</span></template>
      <el-form :inline="true" class="search-form">
        <el-form-item>
          <el-select v-model="query.module" placeholder="操作模块" clearable>
            <el-option label="商品管理" value="商品管理" />
            <el-option label="订单管理" value="订单管理" />
            <el-option label="团购活动" value="团购活动" />
            <el-option label="团长管理" value="团长管理" />
            <el-option label="用户认证" value="用户认证" />
            <el-option label="分类管理" value="分类管理" />
            <el-option label="消息通知" value="消息通知" />
            <el-option label="文件上传" value="文件上传" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-input v-model="query.username" placeholder="操作用户" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">搜索</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="list" v-loading="loading" stripe size="small">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="操作用户" width="100" />
        <el-table-column prop="module" label="模块" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ row.module }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="action" label="操作" width="80">
          <template #default="{ row }">
            <el-tag :type="actionType(row.action)" size="small">{{ row.action }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="180" show-overflow-tooltip />
        <el-table-column prop="requestUrl" label="请求路径" min-width="200" show-overflow-tooltip />
        <el-table-column prop="requestMethod" label="方法" width="70" />
        <el-table-column prop="ip" label="IP" width="120" />
        <el-table-column prop="createTime" label="操作时间" width="170" />
      </el-table>

      <el-pagination v-model:current-page="query.pageNum" :page-size="15" :total="total"
        layout="total, prev, pager, next" @current-change="fetchData" style="margin-top: 15px" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/api/request'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ module: '', username: '', pageNum: 1 })

const fetchData = async () => {
  loading.value = true
  try {
    const params = { pageNum: query.pageNum, pageSize: 15 }
    if (query.module) params.module = query.module
    if (query.username) params.username = query.username
    const res = await request.get('/admin/logs', { params })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

const actionType = (action) => {
  if (action === 'CREATE') return 'success'
  if (action === 'UPDATE') return 'warning'
  if (action === 'DELETE') return 'danger'
  return 'info'
}

onMounted(fetchData)
</script>

<style scoped>
.search-form { margin-bottom: 15px; }
</style>
