<template>
  <div class="activity-list">
    <el-card>
      <template #header>
        <div class="header">
          <span>团购活动</span>
          <el-button type="primary" @click="$router.push('/activities/edit')">新建活动</el-button>
        </div>
      </template>
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item>
          <el-select v-model="query.status" placeholder="状态" clearable>
            <el-option label="未开始" :value="0" /><el-option label="进行中" :value="1" /><el-option label="已结束" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" @click="fetchData">搜索</el-button></el-form-item>
      </el-form>
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="活动标题" />
        <el-table-column prop="startTime" label="开始时间" width="160" />
        <el-table-column prop="endTime" label="结束时间" width="160" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <el-button size="small" @click="$router.push(`/activities/${row.id}`)">详情</el-button>
            <el-button size="small" type="primary" @click="$router.push(`/activities/edit/${row.id}`)">编辑</el-button>
            <el-button size="small" type="success" v-if="row.status === 0" @click="handleStart(row.id)">开始</el-button>
            <el-button size="small" type="warning" v-if="row.status === 1" @click="handleEnd(row.id)">结束</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, prev, pager, next" @current-change="fetchData" style="margin-top: 20px" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getActivityList, startActivity, endActivity } from '@/api/activity'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ status: null, pageNum: 1, pageSize: 10 })

const statusText = s => ['未开始', '进行中', '已结束'][s] || '未知'
const statusType = s => ['info', 'success', 'warning'][s] || 'info'

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getActivityList(query)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

const handleStart = async id => { await startActivity(id); ElMessage.success('活动已开始'); fetchData() }
const handleEnd = async id => { await endActivity(id); ElMessage.success('活动已结束'); fetchData() }

onMounted(fetchData)
</script>

<style scoped>
.header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 20px; }
</style>
