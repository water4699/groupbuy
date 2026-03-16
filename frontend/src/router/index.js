import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  { path: '/login', name: 'Login', component: () => import('@/views/user/Login.vue') },
  { path: '/register', name: 'Register', component: () => import('@/views/user/Register.vue') },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/home',
    children: [
      { path: 'home', name: 'Home', component: () => import('@/views/Home.vue') },
      { path: 'profile', name: 'Profile', component: () => import('@/views/user/Profile.vue') },
      // 商品
      { path: 'products', name: 'ProductList', component: () => import('@/views/product/ProductList.vue') },
      { path: 'products/:id', name: 'ProductDetail', component: () => import('@/views/product/ProductDetail.vue') },
      { path: 'products/edit/:id?', name: 'ProductEdit', component: () => import('@/views/product/ProductEdit.vue') },
      // 分类
      { path: 'categories', name: 'CategoryList', component: () => import('@/views/category/CategoryList.vue') },
      // 活动
      { path: 'activities', name: 'ActivityList', component: () => import('@/views/activity/ActivityList.vue') },
      { path: 'activities/:id', name: 'ActivityDetail', component: () => import('@/views/activity/ActivityDetail.vue') },
      { path: 'activities/edit/:id?', name: 'ActivityEdit', component: () => import('@/views/activity/ActivityEdit.vue') },
      // 订单
      { path: 'orders', name: 'OrderList', component: () => import('@/views/order/OrderList.vue') },
      { path: 'orders/:id', name: 'OrderDetail', component: () => import('@/views/order/OrderDetail.vue') },
      { path: 'checkout', name: 'Checkout', component: () => import('@/views/order/Checkout.vue') },
      // 购物车
      { path: 'cart', name: 'Cart', component: () => import('@/views/cart/CartList.vue') },
      // 团长
      { path: 'leader/apply', name: 'LeaderApply', component: () => import('@/views/leader/LeaderApply.vue') },
      { path: 'leader/list', name: 'LeaderList', component: () => import('@/views/leader/LeaderList.vue') },
      { path: 'leader/:id', name: 'LeaderDetail', component: () => import('@/views/leader/LeaderDetail.vue') },
      // 智能分析
      { path: 'smart', name: 'SmartAnalysis', component: () => import('@/views/smart/SmartAnalysis.vue') },
      // 消息
      { path: 'messages', name: 'MessageList', component: () => import('@/views/message/MessageList.vue') },
      // 操作日志（管理员）
      { path: 'logs', name: 'LogList', component: () => import('@/views/log/LogList.vue') },
      // 地址
      { path: 'addresses', name: 'AddressList', component: () => import('@/views/address/AddressList.vue') },
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (to.path !== '/login' && to.path !== '/register' && !userStore.isLoggedIn) {
    next('/login')
  } else {
    next()
  }
})

export default router
