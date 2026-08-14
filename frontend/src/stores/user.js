import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { userApi } from '../api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userId = ref(localStorage.getItem('userId') || '')
  const username = ref(localStorage.getItem('username') || '')
  const creditScore = ref(null)

  const isLoggedIn = computed(() => !!token.value)

  function setAuth(data) {
    const info = data.userInfo || data
    token.value = data.token
    userId.value = String(info.userId)
    username.value = info.nickname || info.username || ''
    localStorage.setItem('token', data.token)
    localStorage.setItem('userId', String(info.userId))
    localStorage.setItem('username', username.value)
  }

  function clearAuth() {
    token.value = ''
    userId.value = ''
    username.value = ''
    creditScore.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('username')
  }

  async function fetchProfile() {
    const res = await userApi.getProfile()
    username.value = res.data.username
    creditScore.value = res.data.creditScore == null ? null : Math.min(100, res.data.creditScore)
    localStorage.setItem('username', res.data.username)
    return res.data
  }

  return { token, userId, username, creditScore, isLoggedIn, setAuth, clearAuth, fetchProfile }
})
