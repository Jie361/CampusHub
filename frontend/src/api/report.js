import request from '../utils/request'

export const reportApi = {
  submit(data) {
    return request.post('/reports', {
      targetType: data.targetType || 'ORDER',
      targetId: Number(data.targetId),
      reason: data.reason
    })
  }
}
