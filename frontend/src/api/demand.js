import request from '../utils/request'
import {
  mapTaskToDemand,
  mapTypeToCategory,
  formatReward,
  paginateList
} from '../utils/apiMapper'

export const demandApi = {
  async publish(data) {
    const payload = {
      title: data.title,
      description: data.description,
      contactInfo: data.contactInfo || undefined,
      category: mapTypeToCategory(data.type),
      reward: formatReward(data.reward),
      expectedTime: data.deadline,
      images: data.images || []
    }
    const res = await request.post('/tasks', payload)
    return { ...res, data: mapTaskToDemand(res.data) }
  },
  async getList(params = {}) {
    const query = {
      keyword: params.keyword || undefined,
      category: params.type ? mapTypeToCategory(params.type) : undefined,
      // 需求广场只展示待接单的需求，已被接取的不显示
      status: 'OPEN'
    }
    const res = await request.get('/tasks', { params: query })
    const list = (res.data || []).map(mapTaskToDemand)
    return { ...res, data: { records: list, total: list.length } }
  },
  async getDetail(id) {
    const res = await request.get(`/tasks/${id}`)
    return { ...res, data: mapTaskToDemand(res.data) }
  },
  async getMyDemands(params = {}) {
    const res = await request.get('/tasks')
    const userId = Number(localStorage.getItem('userId'))
    const list = (res.data || [])
      .filter((item) => item.publisher?.userId === userId)
      .map(mapTaskToDemand)
    const page = params.page || 1
    const size = params.size || 12
    return { ...res, data: paginateList(list, page, size) }
  },
  cancel(id) {
    return request.delete(`/tasks/${id}`)
  }
}
