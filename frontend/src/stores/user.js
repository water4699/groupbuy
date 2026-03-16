import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, getUserInfo } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
  const token = ref(localStorage.getItem('token') || '')

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => user.value?.role === 'ADMIN')
  const isLeader = computed(() => user.value?.role === 'LEADER')

  async function login(form) {
    const res = await loginApi(form)
    token.value = res.data.token || 'mock-token'
    user.value = res.data.user
    localStorage.setItem('token', token.value)
    localStorage.setItem('user', JSON.stringify(user.value))
    return res
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  async function fetchUserInfo() {
    if (!user.value?.id) return
    const res = await getUserInfo(user.value.id)
    user.value = res.data
    localStorage.setItem('user', JSON.stringify(user.value))
  }

  return { user, token, isLoggedIn, isAdmin, isLeader, login, logout, fetchUserInfo }
})
