<template>
  <div class="message-page">
    <el-card>
      <template #header>
        <div class="header">
          <span>消息通知</span>
          <div>
            <el-button size="small" @click="markAllRead" :disabled="unreadCount === 0">全部已读</el-button>
            <el-radio-group v-model="filter" size="small" @change="fetchMessages" style="margin-left: 10px">
              <el-radio-button label="all">全部</el-radio-button>
              <el-radio-button label="unread">未读({{ unreadCount }})</el-radio-button>
            </el-radio-group>
          </div>
        </div>
      </template>

      <div v-if="messages.length > 0">
        <div v-for="msg in messages" :key="msg.id" class="msg-item" :class="{ unread: msg.readStatus === 0 }" @click="handleRead(msg)">
          <div class="msg-header">
            <div>
              <el-tag :type="typeTag(msg.type)" size="small">{{ typeLabel(msg.type) }}</el-tag>
              <span class="msg-title">{{ msg.title }}</span>
              <el-badge v-if="msg.readStatus === 0" is-dot class="dot" />
            </div>
            <div class="msg-actions">
              <span class="msg-time">{{ msg.createTime }}</span>
              <el-button type="danger" size="small" text @click.stop="handleDelete(msg.id)">删除</el-button>
            </div>
          </div>
          <div class="msg-content">{{ msg.content }}</div>
        </div>
      </div>

      <el-empty v-else description="暂无消息" />

      <el-pagination v-model:current-page="pageNum" :page-size="10" :total="total"
        layout="total, prev, pager, next" @current-change="fetchMessages" style="margin-top: 15px" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/api/request'
import { ElMessage } from 'element-plus'

const messages = ref([])
const total = ref(0)
const pageNum = ref(1)
const filter = ref('all')
const unreadCount = ref(0)

const fetchMessages = async () => {
  const params = { pageNum: pageNum.value, pageSize: 10 }
  if (filter.value === 'unread') params.readStatus = 0
  const res = await request.get('/messages', { params })
  messages.value = res.data?.records || []
  total.value = res.data?.total || 0
  fetchUnreadCount()
}

const fetchUnreadCount = async () => {
  const res = await request.get('/messages/unread-count')
  unreadCount.value = res.data || 0
}

const handleRead = async (msg) => {
  if (msg.readStatus === 0) {
    await request.put(`/messages/${msg.id}/read`)
    msg.readStatus = 1
    unreadCount.value = Math.max(0, unreadCount.value - 1)
  }
}

const markAllRead = async () => {
  await request.put('/messages/read-all')
  messages.value.forEach(m => m.readStatus = 1)
  unreadCount.value = 0
  ElMessage.success('已全部标记为已读')
}

const handleDelete = async (id) => {
  await request.delete(`/messages/${id}`)
  ElMessage.success('已删除')
  fetchMessages()
}

const typeLabel = (type) => ({ ORDER: '订单', SYSTEM: '系统', ACTIVITY: '活动' }[type] || '通知')
const typeTag = (type) => ({ ORDER: 'warning', SYSTEM: 'info', ACTIVITY: 'success' }[type] || '')

onMounted(fetchMessages)
</script>

<style scoped>
.header { display: flex; justify-content: space-between; align-items: center; }
.msg-item { padding: 14px; border-bottom: 1px solid #f0f0f0; cursor: pointer; transition: background 0.2s; }
.msg-item:hover { background: #f9f9f9; }
.msg-item.unread { background: #ecf5ff; }
.msg-header { display: flex; justify-content: space-between; align-items: center; }
.msg-title { font-weight: 500; margin-left: 8px; font-size: 14px; }
.msg-time { color: #999; font-size: 12px; margin-right: 8px; }
.msg-content { color: #666; font-size: 13px; margin-top: 6px; line-height: 1.5; }
.msg-actions { display: flex; align-items: center; }
.dot { margin-left: 6px; }
</style>
