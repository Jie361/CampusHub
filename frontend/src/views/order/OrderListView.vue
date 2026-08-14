<template>
  <div class="order-list page-content" v-loading="loading">
    <div class="toolbar">
      <div class="role-tabs">
        <button
          v-for="tab in roleTabs"
          :key="tab.value"
          type="button"
          class="role-tab"
          :class="{ active: role === tab.value }"
          @click="selectRole(tab.value)"
        >
          {{ tab.label }}
        </button>
      </div>
      <el-select v-model="filterStatus" placeholder="订单状态" clearable style="width:140px" @change="fetchList">
        <el-option v-if="role === 'publisher'" label="待接单" value="WAITING" />
        <el-option label="进行中" value="IN_PROGRESS" />
        <el-option label="待确认" value="WAITING_CONFIRM" />
        <el-option label="已完成" value="COMPLETED" />
        <el-option label="已取消" value="CANCELLED" />
      </el-select>
    </div>

    <div v-if="groupedOrders.length > 0" class="order-groups">
      <section
        v-for="group in groupedOrders"
        :key="group.dateKey"
        class="order-date-group"
      >
        <div class="date-label">{{ group.dateLabel }}</div>
        <div class="group-cards">
          <article
            v-for="item in group.items"
            :key="`${item.listType}-${item.id}`"
            class="order-card"
            @click="goDetail(item)"
          >
            <div class="order-cover">
              <img
                v-if="getCoverImage(item)"
                :src="resolveImageUrl(getCoverImage(item))"
                :alt="item.demandTitle"
                loading="lazy"
              />
              <div v-else class="cover-placeholder">
                <span>{{ typeNameMap[item.demandType] || '需求' }}</span>
              </div>
            </div>

            <div class="order-body">
              <div class="order-header">
                <h4 class="order-title">{{ item.demandTitle }}</h4>
                <el-tag
                  class="order-status"
                  :type="statusTagMap[item.status]"
                  size="small"
                  effect="light"
                >
                  {{ statusNameMap[item.status] }}
                </el-tag>
              </div>

              <div class="order-meta" :class="{ 'has-review': canReview(item) }">
                <p>类型：{{ typeNameMap[item.demandType] || '其他' }}</p>
                <p>酬劳：¥{{ item.reward }}</p>
              </div>

              <button
                v-if="canReview(item)"
                type="button"
                class="order-action"
                @click.stop="goReview(item)"
              >
                评价
              </button>
            </div>
          </article>
        </div>
      </section>
    </div>

    <el-empty
      v-if="!loading && list.length === 0"
      :description="role === 'publisher' ? '暂无记录。已发布的需求请在「我发的单」中查看；未接单时会显示为「待接单」' : '暂无订单'"
    />

    <DemandDetailDialog
      v-model="detailVisible"
      :demand-id="selectedDemandId"
      @cancelled="fetchList"
    />

    <OrderDetailDialog
      v-model="orderDetailVisible"
      :order-id="selectedOrderId"
      @updated="fetchList"
      @review="openReview"
    />

    <ReviewDialog
      v-model="reviewVisible"
      :order-id="selectedReviewOrderId"
      @submitted="fetchList"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { orderApi } from '../../api/order'
import { resolveImageUrl, TYPE_NAME_MAP } from '../../utils/apiMapper'
import DemandDetailDialog from '../../components/DemandDetailDialog.vue'
import OrderDetailDialog from '../../components/OrderDetailDialog.vue'
import ReviewDialog from '../../components/ReviewDialog.vue'

const route = useRoute()
const role = ref('publisher')
const filterStatus = ref('')
const loading = ref(false)
const list = ref([])
const detailVisible = ref(false)
const selectedDemandId = ref(null)
const orderDetailVisible = ref(false)
const selectedOrderId = ref(null)
const reviewVisible = ref(false)
const selectedReviewOrderId = ref(null)

const typeNameMap = TYPE_NAME_MAP
const statusNameMap = {
  WAITING: '待接单',
  IN_PROGRESS: '进行中',
  WAITING_CONFIRM: '待确认',
  COMPLETED: '已完成',
  CANCELLED: '已取消'
}
const statusTagMap = {
  WAITING: 'info',
  IN_PROGRESS: 'primary',
  WAITING_CONFIRM: 'warning',
  COMPLETED: 'success',
  CANCELLED: 'danger'
}

const roleTabs = [
  { label: '我接的单', value: 'helper' },
  { label: '我发的单', value: 'publisher' }
]

const groupedOrders = computed(() => {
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
    map.get(dateKey).items.push(item)
  }

  return groups
})

function extractDateKey(createdAt) {
  if (!createdAt || createdAt === '-') return 'unknown'
  return createdAt.split(' ')[0]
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

function getCoverImage(item) {
  return item.images?.[0] || ''
}

function openOrderDetail(id) {
  selectedOrderId.value = id
  orderDetailVisible.value = true
}

function goDetail(row) {
  if (row.listType === 'task') {
    selectedDemandId.value = row.id
    detailVisible.value = true
    return
  }
  openOrderDetail(row.id)
}

function canReview(item) {
  return role.value === 'publisher'
    && item.listType === 'order'
    && item.rawStatus === 'FINISHED'
    && !item.reviewed
}

function openReview(orderId) {
  selectedReviewOrderId.value = orderId
  reviewVisible.value = true
}

function goReview(row) {
  openReview(row.id)
}

function selectRole(value) {
  if (role.value === value) return
  role.value = value
  if (value === 'helper' && filterStatus.value === 'WAITING') {
    filterStatus.value = ''
  }
  fetchList()
}

async function fetchList() {
  loading.value = true
  try {
    const res = await orderApi.getList({ role: role.value, status: filterStatus.value })
    list.value = (res.data.records || []).filter(Boolean)
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await fetchList()
  const queryOrderId = route.query.orderId
  if (queryOrderId) {
    openOrderDetail(queryOrderId)
  }
  const queryReviewOrderId = route.query.reviewOrderId
  if (queryReviewOrderId) {
    openReview(queryReviewOrderId)
  }
})
</script>

<style scoped>
.order-list {
  box-sizing: border-box;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.role-tabs {
  display: flex;
  gap: 28px;
  margin-left: 45px;
}

.role-tab {
  border: none;
  background: transparent;
  padding: 10px 0;
  font-size: 16px;
  color: #666;
  cursor: pointer;
  position: relative;
  transition: color 0.2s;
}

.role-tab:hover {
  color: #1a73e8;
}

.role-tab.active {
  color: #1a1a1a;
  font-weight: 600;
}

.role-tab.active::after {
  content: '';
  position: absolute;
  left: 50%;
  bottom: 0;
  transform: translateX(-50%);
  width: 24px;
  height: 3px;
  border-radius: 2px;
  background: #1a73e8;
}

.order-groups {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-date-group {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}

.date-label {
  width: 80px;
  flex-shrink: 0;
  padding-top: 18px;
  font-size: 14px;
  font-weight: 600;
  color: #666;
  text-align: right;
  line-height: 1.4;
}

.group-cards {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-card {
  display: flex;
  gap: 14px;
  min-height: 124px;
  padding: 14px;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: box-shadow 0.2s;
  box-sizing: border-box;
  align-items: stretch;
}

.order-card:hover {
  box-shadow: 0 4px 14px rgba(0, 0, 0, 0.08);
}

.order-cover {
  width: 96px;
  height: 96px;
  flex-shrink: 0;
  border-radius: 8px;
  overflow: hidden;
  background: #f3f4f6;
}

.order-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 8px;
  box-sizing: border-box;
  background: rgb(250, 244, 227);
  color: #666;
  font-size: 13px;
  text-align: center;
  line-height: 1.4;
}

.order-body {
  position: relative;
  flex: 1;
  min-width: 0;
  min-height: 96px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  box-sizing: border-box;
}

.order-header {
  position: relative;
  padding-right: 72px;
  min-height: 22px;
}

.order-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.order-meta.has-review {
  padding-right: 72px;
}

.order-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #222;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.order-status {
  position: absolute;
  top: 0;
  right: 0;
  white-space: nowrap;
}

.order-meta p {
  margin: 0;
  font-size: 13px;
  color: #999;
  line-height: 1.5;
}

.order-action {
  position: absolute;
  right: 0;
  bottom: 0;
  height: 32px;
  padding: 0 18px;
  border: 1px solid #dcdfe6;
  border-radius: 999px;
  background: #fff;
  color: #333;
  font-size: 14px;
  cursor: pointer;
  transition: border-color 0.2s, color 0.2s;
}

.order-action:hover {
  border-color: #1a73e8;
  color: #1a73e8;
}

@media (max-width: 768px) {
  .order-date-group {
    gap: 10px;
  }

  .date-label {
    width: 56px;
    padding-top: 16px;
    font-size: 12px;
  }

  .order-card {
    min-height: 108px;
  }

  .order-cover {
    width: 80px;
    height: 80px;
  }

  .order-body {
    min-height: 80px;
  }

  .order-title {
    font-size: 15px;
  }

  .order-meta p {
    font-size: 12px;
  }
}
</style>
