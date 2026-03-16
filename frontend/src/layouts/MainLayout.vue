<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="logo">社区团购系统</div>
      <el-menu :default-active="route.path" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409EFF">
        <el-menu-item index="/home"><el-icon><HomeFilled /></el-icon>首页</el-menu-item>
        <el-menu-item index="/products"><el-icon><Goods /></el-icon>商品管理</el-menu-item>
        <el-menu-item index="/categories"><el-icon><Menu /></el-icon>分类管理</el-menu-item>
        <el-menu-item index="/activities"><el-icon><Calendar /></el-icon>团购活动</el-menu-item>
        <el-menu-item index="/cart"><el-icon><ShoppingCart /></el-icon>购物车<el-badge v-if="cartStore.totalCount > 0" :value="cartStore.totalCount" class="cart-badge" /></el-menu-item>
        <el-menu-item index="/orders"><el-icon><List /></el-icon>订单管理</el-menu-item>
        <el-menu-item index="/leader/list" v-if="userStore.isAdmin"><el-icon><User /></el-icon>团长管理</el-menu-item>
        <el-menu-item index="/leader/apply" v-if="!userStore.isLeader && !userStore.isAdmin"><el-icon><UserFilled /></el-icon>申请团长</el-menu-item>
        <el-menu-item index="/smart"><el-icon><DataAnalysis /></el-icon>智能分析</el-menu-item>
        <el-menu-item index="/logs" v-if="userStore.isAdmin"><el-icon><Document /></el-icon>操作日志</el-menu-item>
        <el-menu-item index="/messages"><el-icon><Bell /></el-icon>消息通知</el-menu-item>
        <el-menu-item index="/addresses"><el-icon><Location /></el-icon>收货地址</el-menu-item>
        <el-menu-item index="/profile"><el-icon><Setting /></el-icon>个人中心</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span>欢迎，{{ userStore.user?.username }}</span>
        <el-button type="text" @click="handleLogout">退出登录</el-button>
      </el-header>
      <el-main class="main"><router-view /></el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout { height: 100vh; }
.aside { background: #304156; }
.logo { height: 60px; line-height: 60px; text-align: center; color: #fff; font-size: 18px; font-weight: bold; }
.header { background: #fff; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 1px 4px rgba(0,0,0,.1); }
.main { background: #f5f7fa; }
.cart-badge { margin-left: 6px; }
</style>
