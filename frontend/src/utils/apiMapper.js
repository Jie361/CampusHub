// 前后端字段映射工具

const TYPE_TO_CATEGORY = {
  EXPRESS: 'EXPRESS',
  TUTORING: 'TUTORING',
  SECONDHAND: 'SECOND_HAND',
  TEAM: 'CARPOOL',
  OTHER: 'LOST_FOUND'
}

const CATEGORY_TO_TYPE = {
  EXPRESS: 'EXPRESS',
  TUTORING: 'TUTORING',
  SECOND_HAND: 'SECONDHAND',
  LOST_FOUND: 'OTHER',
  CARPOOL: 'TEAM',
  DINING: 'OTHER'
}

const TYPE_NAME_MAP = {
  EXPRESS: '快递代取',
  TUTORING: '学习辅导',
  SECONDHAND: '二手交换',
  TEAM: '活动组队',
  OTHER: '其他'
}

export function mapTypeToCategory(type) {
  return TYPE_TO_CATEGORY[type] || 'EXPRESS'
}

export function mapCategoryToType(category) {
  return CATEGORY_TO_TYPE[category] || 'OTHER'
}

export function parseReward(reward) {
  if (reward == null || reward === '') return 0
  const num = parseFloat(String(reward).replace(/[^\d.]/g, ''))
  return Number.isNaN(num) ? 0 : num
}

export function formatReward(reward) {
  if (reward == null || reward === '') return '0元'
  return String(reward).includes('元') ? String(reward) : `${reward}元`
}

export function formatDateTime(value) {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return String(value)
  const pad = (n) => String(n).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

export function resolveImageUrl(url) {
  if (!url) return ''
  if (url.startsWith('http://') || url.startsWith('https://')) return url
  const base = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/$/, '')
  return `${base}${url.startsWith('/') ? url : `/${url}`}`
}

function mapTaskStatus(status) {
  if (status === 'COMPLETED') return 'COMPLETED'
  if (status === 'FAILED') return 'CANCELLED'
  if (status === 'OPEN') return 'OPEN'
  return 'IN_PROGRESS'
}

function mapOrderStatus(status) {
  if (status === 'FINISHED') return 'COMPLETED'
  if (status === 'CANCELLED') return 'CANCELLED'
  if (status === 'WAITING_CONFIRM') return 'WAITING_CONFIRM'
  return 'IN_PROGRESS'
}

export function mapTaskToDemand(task) {
  if (!task) return null
  return {
    id: task.taskId,
    title: task.title,
    description: task.description,
    contactInfo: task.contactInfo || '',
    type: mapCategoryToType(task.category),
    status: mapTaskStatus(task.status),
    reward: parseReward(task.reward),
    deadline: formatDateTime(task.expectedTime),
    createdAt: formatDateTime(task.createTime),
    publisherId: task.publisher?.userId,
    publisherName: task.publisher?.nickname || '未知用户',
    rawStatus: task.status,
    images: Array.isArray(task.images)
      ? task.images
      : (task.images ? [task.images] : [])
  }
}

function mapReviewToView(review) {
  if (!review) return null
  return {
    rating: review.rating,
    content: review.comment || '',
    createdAt: formatDateTime(review.createTime)
  }
}

export function mapOrderToView(order) {
  if (!order) return null
  const task = order.task || {}
  const images = Array.isArray(task.images)
    ? task.images
    : (task.images ? [task.images] : [])
  const publisherReview = mapReviewToView(order.requesterReview)
  return {
    id: order.orderId,
    demandTitle: task.title || '-',
    demandDescription: task.description || '',
    contactInfo: task.contactInfo || '',
    demandType: mapCategoryToType(task.category),
    status: mapOrderStatus(order.status),
    reward: parseReward(task.reward),
    createdAt: formatDateTime(order.acceptedAt),
    publisherName: order.requester?.nickname || '-',
    publisherId: order.requester?.userId,
    helperName: order.provider?.nickname || '-',
    helperId: order.provider?.userId,
    reviewed: Boolean(publisherReview),
    publisherReview,
    rawStatus: order.status,
    listType: 'order',
    images
  }
}

// 我发的单：尚未接单的需求，按订单列表格式展示
export function mapPublishedTaskToOrderRow(task) {
  const demand = mapTaskToDemand(task)
  return {
    id: demand.id,
    demandTitle: demand.title,
    demandType: demand.type,
    status: 'WAITING',
    reward: demand.reward,
    createdAt: demand.createdAt,
    publisherName: demand.publisherName,
    publisherId: demand.publisherId,
    helperName: '-',
    listType: 'task',
    rawStatus: demand.rawStatus,
    images: demand.images || []
  }
}

export function mapNotificationToView(item) {
  return {
    id: item.notificationId,
    type: item.type,
    relatedId: item.relatedId,
    title: item.title,
    content: item.content || item.title,
    read: Boolean(item.isRead),
    createdAt: formatDateTime(item.createTime)
  }
}

export function mapProfileToView(profile) {
  return {
    username: profile.nickname,
    nickname: profile.nickname,
    studentId: profile.studentId,
    phone: profile.phone,
    creditScore: profile.creditScore == null ? null : Math.min(100, profile.creditScore),
    creditLevel: profile.creditLevel,
    avatarUrl: profile.avatarUrl
  }
}

export function paginateList(list, page = 1, size = 10) {
  const start = (page - 1) * size
  return {
    records: list.slice(start, start + size),
    total: list.length
  }
}

export { TYPE_NAME_MAP }
