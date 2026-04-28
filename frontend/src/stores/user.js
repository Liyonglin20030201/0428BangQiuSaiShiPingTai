import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, getUserInfo, logout } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))
  
  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.roleCode === 'ADMIN')
  const isCoach = computed(() => userInfo.value?.roleCode === 'COACH')
  const isReferee = computed(() => userInfo.value?.roleCode === 'REFEREE')
  const isPlayer = computed(() => userInfo.value?.roleCode === 'PLAYER')
  
  function setToken(newToken) {
    token.value = newToken
    if (newToken) {
      localStorage.setItem('token', newToken)
    } else {
      localStorage.removeItem('token')
    }
  }
  
  function setUserInfo(info) {
    userInfo.value = info
    if (info) {
      localStorage.setItem('userInfo', JSON.stringify(info))
    } else {
      localStorage.removeItem('userInfo')
    }
  }
  
  async function handleLogin(loginForm) {
    const res = await login(loginForm)
    setToken(res.data.token)
    setUserInfo(res.data.user)
    return res
  }
  
  async function fetchUserInfo() {
    if (!token.value) return
    const res = await getUserInfo()
    setUserInfo(res.data)
    return res
  }
  
  function handleLogout() {
    setToken('')
    setUserInfo(null)
  }
  
  return {
    token,
    userInfo,
    isLoggedIn,
    isAdmin,
    isCoach,
    isReferee,
    isPlayer,
    setToken,
    setUserInfo,
    handleLogin,
    fetchUserInfo,
    handleLogout
  }
})
