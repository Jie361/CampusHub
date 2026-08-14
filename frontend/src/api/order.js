import request from '../utils/request'
import { mapOrderToView, mapPublishedTaskToOrderRow } from '../utils/apiMapper'

const ROLE_MAP = {
  helper: 'provider',
  publisher: 'requester'
}

function parseSortTime(value) {
  if (!value || value === '-') return 0
  const time = new Date(value).getTime()
  return Number.isNaN(time) ? 0 : time
}

export const orderApi = {
  accept(taskId) {
    return request.post(`/tasks/${taskId}/accept`)
  },
  async getList(params = {}) {
    if (params.role === 'publisher') {
      return this.getPublisherList(params)
    }

    const query = {
      role: ROLE_MAP[params.role] || undefined
    }
    const res = await request.get('/orders', { params: query })
    let list = (res.data || []).map(mapOrderToView)
    if (params.status) {
      list = list.filter((item) => item.status === params.status)
    }
    list.sort((a, b) => parseSortTime(b.createdAt) - parseSortTime(a.createdAt))
    return { ...res, data: { records: list, total: list.length } }
  },
  async getPublisherList(params = {}) {
    const userId = Number(localStorage.getItem('userId'))
    const [tasksRes, ordersRes] = await Promise.all([
      request.get('/tasks'),
      request.get('/orders', { params: { role: 'requester' } })
    ])

    const waitingTasks = (tasksRes.data || [])
      .filter((task) => task.publisher?.userId === userId && task.status === 'OPEN')
      .map(mapPublishedTaskToOrderRow)

    let orders = (ordersRes.data || []).map(mapOrderToView)
    let list = [...waitingTasks, ...orders].sort(
      (a, b) => parseSortTime(b.createdAt) - parseSortTime(a.createdAt)
    )

    if (params.status === 'WAITING') {
      list = list.filter((item) => item.status === 'WAITING')
    } else if (params.status) {
      list = list.filter((item) => item.status === params.status)
    }

    return { data: { records: list, total: list.length } }
  },
  async getDetail(id) {
    const res = await request.get(`/orders/${id}`)
    return { ...res, data: mapOrderToView(res.data) }
  },
  requestComplete(id) {
    return request.post(`/orders/${id}/complete-request`)
  },
  confirmComplete(id) {
    return request.post(`/orders/${id}/confirm`)
  }
}
