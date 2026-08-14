import request from '../utils/request'
import { mapProfileToView } from '../utils/apiMapper'

export const userApi = {
  register(data) {
    return request.post('/auth/register', {
      studentId: data.studentId,
      phone: data.phone,
      password: data.password,
      nickname: data.nickname || data.username
    })
  },
  login(data) {
    return request.post('/auth/login', {
      account: data.account,
      password: data.password
    })
  },
  async getProfile() {
    const res = await request.get('/users/profile')
    return { ...res, data: mapProfileToView(res.data) }
  },
  updateProfile(data) {
    return request.put('/users/profile', {
      nickname: data.nickname || data.username,
      avatarUrl: data.avatarUrl
    })
  },
  async getCredit() {
    return request.get('/users/credit')
  }
}
