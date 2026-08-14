<template>

  <div class="notification-container page-content" v-loading="loading">

    <div class="toolbar">

      <h3 class="page-title">消息通知</h3>

      <el-button class="mark-all-btn" @click="markAllRead" :disabled="notificationStore.unreadCount === 0">全部已读</el-button>

    </div>



    <div v-if="groupedNotifications.length > 0" class="notification-groups">

      <section

        v-for="group in groupedNotifications"

        :key="group.dateKey"

        class="notification-date-group"

      >

        <div class="date-label">{{ group.dateLabel }}</div>

        <div class="group-items">

          <div class="notification-panel">

            <div

              v-for="item in group.items"

              :key="item.id"

              class="notification-item"

              :class="{ unread: !item.read }"

              @click="handleRead(item)"

            >

              <div class="notification-dot" v-if="!item.read" />

              <div class="notification-body">

                <p class="notification-content">{{ item.content }}</p>

                <span v-if="item.notifyTime" class="notification-time">{{ item.notifyTime }}</span>

              </div>

            </div>

          </div>

        </div>

      </section>

    </div>



    <el-empty v-if="!loading && list.length === 0" description="暂无通知" />

    <OrderDetailDialog
      v-model="orderDetailVisible"
      :order-id="selectedOrderId"
      @review="openReview"
    />

    <ReviewDialog
      v-model="reviewVisible"
      :order-id="selectedReviewOrderId"
    />
  </div>
</template>



<script setup>

import { ref, computed, onMounted } from 'vue'

import { notificationApi } from '../../api/notification'

import { useNotificationStore } from '../../stores/notification'

import OrderDetailDialog from '../../components/OrderDetailDialog.vue'

import ReviewDialog from '../../components/ReviewDialog.vue'



const notificationStore = useNotificationStore()



const loading = ref(false)

const list = ref([])

const orderDetailVisible = ref(false)

const selectedOrderId = ref(null)

const reviewVisible = ref(false)

const selectedReviewOrderId = ref(null)



const ORDER_RELATED_TYPES = ['TASK_ACCEPTED', 'STATUS_CHANGED', 'REVIEW_RECEIVED']



const groupedNotifications = computed(() => {

  const groups = []

  const map = new Map()



  for (const item of list.value) {

    const dateKey = extractDateKey(item.createdAt)

    if (!map.has(dateKey)) {

      const group = {

        dateKey,

        dateLabel: formatGroupDate(dateKey),

        items: []

      }

      map.set(dateKey, group)

      groups.push(group)

    }

    map.get(dateKey).items.push({

      ...item,

      notifyTime: extractTime(item.createdAt)

    })

  }



  return groups

})



function extractDateKey(createdAt) {

  if (!createdAt || createdAt === '-') return 'unknown'

  return createdAt.split(' ')[0]

}



function extractTime(createdAt) {

  if (!createdAt || createdAt === '-') return ''

  return createdAt.split(' ')[1] || ''

}



function formatGroupDate(dateKey) {

  if (dateKey === 'unknown') return '未知日期'

  const [y, m, d] = dateKey.split('-').map(Number)

  if (!y || !m || !d) return dateKey



  const now = new Date()

  const todayKey = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`

  const yesterday = new Date(now)

  yesterday.setDate(now.getDate() - 1)

  const yesterdayKey = `${yesterday.getFullYear()}-${String(yesterday.getMonth() + 1).padStart(2, '0')}-${String(yesterday.getDate()).padStart(2, '0')}`



  if (dateKey === todayKey) return '今天'

  if (dateKey === yesterdayKey) return '昨天'

  if (y === now.getFullYear()) return `${m}月${d}日`

  return `${y}年${m}月${d}日`

}



async function fetchList() {

  loading.value = true

  try {

    const res = await notificationApi.getList()

    list.value = res.data.records || []

  } finally {

    loading.value = false

  }

}



async function handleRead(item) {

  if (!item.read) {

    await notificationApi.markRead(item.id)

    item.read = true

    notificationStore.decrement()

  }

  openRelatedDetail(item)

}



function openRelatedDetail(item) {

  if (!ORDER_RELATED_TYPES.includes(item.type) || !item.relatedId) return

  selectedOrderId.value = item.relatedId

  orderDetailVisible.value = true

}



function openReview(orderId) {

  selectedReviewOrderId.value = orderId

  reviewVisible.value = true

}



async function markAllRead() {

  await notificationApi.markAllRead()

  list.value.forEach(item => { item.read = true })

  notificationStore.reset()

}



onMounted(async () => {

  await fetchList()

  await notificationStore.fetchUnreadCount()

})

</script>



<style scoped>

.notification-container { box-sizing: border-box; }

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.page-title {
  margin: 0 0 0 45px;
  padding: 10px 0;
  font-size: 22px;
  line-height: 1.2;
  font-weight: 600;
  color: #1a1a1a;
}

.mark-all-btn {
  font-size: 14px;
  height: 32px;
  padding: 0 16px;
}



.notification-groups {

  display: flex;

  flex-direction: column;

  gap: 20px;

}



.notification-date-group {

  display: flex;

  gap: 16px;

  align-items: flex-start;

}



.date-label {

  width: 80px;

  flex-shrink: 0;

  padding-top: 14px;

  font-size: 14px;

  font-weight: 600;

  color: #666;

  text-align: right;

  line-height: 1.4;

}



.group-items {

  flex: 1;

  min-width: 0;

}



.notification-panel {

  background: #fff;

  border-radius: 8px;

  overflow: hidden;

  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);

}

.notification-item {

  display: flex;

  align-items: flex-start;

  padding: 12px 16px;

  border-bottom: 1px solid #f0f0f0;

  cursor: pointer;

  gap: 10px;

}

.notification-item:last-child { border-bottom: none; }

.notification-item:hover { background: #f9f9f9; }

.notification-item.unread { background: #ecf5ff; }

.notification-dot {

  width: 8px;

  height: 8px;

  border-radius: 50%;

  background: #409eff;

  margin-top: 6px;

  flex-shrink: 0;

}

.notification-body { flex: 1; }

.notification-content { margin: 0 0 4px; font-size: 14px; }

.notification-time { font-size: 12px; color: #999; }

@media (max-width: 768px) {
  .notification-date-group {
    gap: 10px;
  }

  .date-label {
    width: 56px;
    padding-top: 12px;
    font-size: 12px;
  }
}

</style>

