<template>
  <div class="leader-list">
    <el-card>
      <template #header><span>团长管理</span></template>
      <el-tabs v-model="activeTab" @tab-change="fetchData">
        <el-tab-pane label="全部团长" name="all" />
        <el-tab-pane label="待审核" name="pending" />
      </el-tabs>
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="phone" label="电话" width="120" />
        <el-table-column prop="community" label="社区" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ row.statusDesc }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="160" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="$router.push(`/leader/${row.id}`)">详情</el-button>
            <template v-if="row.status === 0">
              <el-button size="small" type="success" @click="handleAudit(row.id, true)">通过</el-button>
              <el-button size="small" type="danger" @click="handleAudit(row.id, false)">拒绝</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-if="activeTab === 'all'" v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, prev, pager, next" @current-change="fetchData" style="margin-top: 20px" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getLeaderList, getPendingLeaders, auditLeader } from '@/api/leader'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const activeTab = ref('all')
const query = reactive({ pageNum: 1, pageSize: 10 })

const statusType = s => ['warning', 'success', 'danger'][s] || 'info'

const fetchData = async () => {
  loading.value = true
  try {
    if (activeTab.value === 'pending') {
      const res = await getPendingLeaders()
      list.value = res.data || []
    } else {
      const res = await getLeaderList(query)
      list.value = res.data?.records || []
      total.value = res.data?.total || 0
    }
  } finally { loading.value = false }
}

const handleAudit = async (id, approved) => {
  await auditLeader(id, approved, '')
  ElMessage.success(approved ? '已通过' : '已拒绝')
  fetchData()
}

onMounted(fetchData)
</script>
