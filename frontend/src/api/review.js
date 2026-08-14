import request from '../utils/request'

export const reviewApi = {
  submit(data) {
    return request.post('/reviews', {
      orderId: Number(data.orderId),
      rating: data.rating ?? data.score,
      comment: data.comment ?? data.content
    })
  },
  getUserReviews(userId) {
    return request.get(`/reviews/user/${userId}`)
  }
}
