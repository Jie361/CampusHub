import { defineStore } from 'pinia'
import { ref } from 'vue'
import { notificationApi } from '../api/notification'

export const useNotificationStore = defineStore('notification', () => {
  const unreadCount = ref(0)

  async function fetchUnreadCount() {
    const res = await notificationApi.getUnreadCount()
    unreadCount.value = res.data.count
  }

  function decrement() {
    unreadCount.value = Math.max(0, unreadCount.value - 1)
  }

  function reset() {
    unreadCount.value = 0
  }

  return { unreadCount, fetchUnreadCount, decrement, reset }
})
