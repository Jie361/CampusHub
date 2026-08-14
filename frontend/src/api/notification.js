import request from '../utils/request'
import { mapNotificationToView } from '../utils/apiMapper'

function parseSortTime(value) {
  if (!value || value === '-') return 0
  const time = new Date(value).getTime()
  return Number.isNaN(time) ? 0 : time
}

export const notificationApi = {
  async getList() {
    const res = await request.get('/notifications')
    const list = (res.data || [])
      .map(mapNotificationToView)
      .sort((a, b) => parseSortTime(b.createdAt) - parseSortTime(a.createdAt))
    return { ...res, data: { records: list, total: list.length } }
  },
  markRead(id) {
    return request.post(`/notifications/${id}/read`)
  },
  markAllRead() {
    return request.post('/notifications/read-all')
  },
  async getUnreadCount() {
    const res = await request.get('/notifications')
    const count = (res.data || []).filter((item) => !item.isRead).length
    return { ...res, data: { count } }
  }
}
