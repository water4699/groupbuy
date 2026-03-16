<template>
  <div class="profile">
    <el-card>
      <template #header><span>个人信息</span></template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户名">{{ userStore.user?.username }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ userStore.user?.phone || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="角色">{{ roleText }}</el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ userStore.user?.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const roleText = computed(() => {
  const map = { USER: '普通用户', LEADER: '团长', ADMIN: '管理员' }
  return map[userStore.user?.role] || '未知'
})
</script>

<style scoped>
.profile { max-width: 800px; margin: 0 auto; }
</style>
