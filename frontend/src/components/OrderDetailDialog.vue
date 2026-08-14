<template>
  <el-dialog
    v-model="visible"
    width="68vw"
    top="10vh"
    destroy-on-close
    :show-close="false"
    :lock-scroll="false"
    append-to-body
    class="order-detail-dialog"
    modal-class="order-detail-overlay"
    @closed="handleClosed"
  >
    <button type="button" class="close-btn" aria-label="关闭" @click="visible = false">
      <el-icon><Close /></el-icon>
    </button>

    <div v-loading="loading" class="detail-shell">
      <template v-if="order">
        <div class="media-pane">
          <template v-if="order.images?.length">
            <el-image
              :src="resolveImageUrl(order.images[currentImageIndex])"
              :preview-src-list="order.images.map(resolveImageUrl)"
              fit="contain"
              class="media-image"
            />
            <button
              v-if="order.images.length > 1"
              type="button"
              class="media-nav prev"
              aria-label="上一张"
              @click="prevImage"
            >
              <el-icon><ArrowLeft /></el-icon>
            </button>
            <button
              v-if="order.images.length > 1"
              type="button"
              class="media-nav next"
              aria-label="下一张"
              @click="nextImage"
            >
              <el-icon><ArrowRight /></el-icon>
            </button>
            <div v-if="order.images.length > 1" class="media-dots">
              <span
                v-for="(_, index) in order.images"
                :key="index"
                class="dot"
                :class="{ active: index === currentImageIndex }"
              />
            </div>
          </template>
          <div v-else class="media-placeholder">
            <span class="placeholder-title">{{ order.demandTitle }}</span>
          </div>
        </div>

        <div class="content-pane">
          <div class="publisher-row">
            <div class="publisher-info">
              <span class="publisher-avatar">{{ order.publisherName?.charAt(0)?.toUpperCase() || '?' }}</span>
              <span class="publisher-name">{{ order.publisherName }}</span>
            </div>
          </div>

          <div class="scroll-body">
            <h2 class="detail-title">{{ order.demandTitle }}</h2>
            <p v-if="order.demandDescription" class="detail-desc">{{ order.demandDescription }}</p>

            <div class="meta-list">
              <div class="meta-item reward-item">
                <span class="meta-label">酬劳</span>
                <span class="meta-value reward">¥{{ order.reward }}</span>
              </div>
              <div v-if="order.contactInfo" class="meta-item">
                <span class="meta-label">联系方式</span>
                <span class="meta-value">{{ order.contactInfo }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">发布人</span>
                <span class="meta-value">{{ order.publisherName }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">接单人</span>
                <span class="meta-value">{{ order.helperName }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">创建时间</span>
                <span class="meta-value">{{ order.createdAt }}</span>
              </div>
            </div>

            <div v-if="order.publisherReview" class="review-section">
              <div class="review-header">
                <span class="review-label">我的评价</span>
                <span class="review-time">{{ order.publisherReview.createdAt }}</span>
              </div>
              <el-rate
                :model-value="order.publisherReview.rating"
                disabled
                show-score
                score-template="{value} 分"
                class="review-rate"
              />
              <p v-if="order.publisherReview.content" class="review-content">
                {{ order.publisherReview.content }}
              </p>
              <p v-else class="review-content empty">未填写评价内容</p>
            </div>
          </div>

          <div class="footer-bar">
            <div class="footer-tags">
              <el-tag :type="typeTagMap[order.demandType]" size="small" effect="light">
                {{ typeNameMap[order.demandType] || '其他' }}
              </el-tag>
              <el-tag :type="statusTagMap[order.status]" size="small" effect="light">
                {{ statusNameMap[order.status] }}
              </el-tag>
            </div>
            <div v-if="showFooterActions" class="footer-actions">
              <el-button
                v-if="canReport"
                type="danger"
                plain
                size="large"
                round
                class="action-btn report-btn"
                @click="reportVisible = true"
              >
                举报
              </el-button>
              <el-button
                v-if="isHelper && canRequestComplete"
                type="success"
                size="large"
                round
                class="action-btn"
                :loading="operating"
                @click="handleRequestComplete"
              >
                申请完成
              </el-button>
              <el-button
                v-if="isPublisher && order.rawStatus === 'WAITING_CONFIRM'"
                type="primary"
                size="large"
                round
                class="action-btn"
                :loading="operating"
                @click="handleConfirmComplete"
              >
                确认完成
              </el-button>
              <el-button
                v-if="canReview"
                type="primary"
                size="large"
                round
                class="action-btn"
                @click="goReview"
              >
                去评价
              </el-button>
            </div>
          </div>
        </div>
      </template>
    </div>

    <ReportDialog
      v-model="reportVisible"
      :order-id="order?.id"
    />
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, ArrowRight, Close } from '@element-plus/icons-vue'
import { orderApi } from '../api/order'
import { resolveImageUrl, TYPE_NAME_MAP } from '../utils/apiMapper'
import ReportDialog from './ReportDialog.vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  orderId: {
    type: [String, Number],
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'updated', 'review'])
const loading = ref(false)
const operating = ref(false)
const order = ref(null)
const currentImageIndex = ref(0)
const reportVisible = ref(false)

const typeNameMap = TYPE_NAME_MAP
const typeTagMap = { EXPRESS: '', TUTORING: 'success', SECONDHAND: 'warning', TEAM: 'danger', OTHER: 'info' }
const statusNameMap = {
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

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const currentUserId = computed(() => localStorage.getItem('userId'))
const isHelper = computed(() => order.value?.helperId == currentUserId.value)
const isPublisher = computed(() => order.value?.publisherId == currentUserId.value)
const canRequestComplete = computed(() => ['ACCEPTED', 'IN_PROGRESS'].includes(order.value?.rawStatus))
const canReview = computed(() =>
  order.value?.rawStatus === 'FINISHED'
  && isPublisher.value
  && !order.value?.reviewed
)
const canReport = computed(() => order.value?.status && order.value.status !== 'WAITING')
const hasActions = computed(() => {
  if (!order.value) return false
  return (isHelper.value && canRequestComplete.value)
    || (isPublisher.value && order.value.rawStatus === 'WAITING_CONFIRM')
    || canReview.value
})
const showFooterActions = computed(() => hasActions.value || canReport.value)

function preventBackgroundScroll(event) {
  if (event.target instanceof Element && event.target.closest('.order-detail-dialog')) {
    return
  }
  event.preventDefault()
}

function setBackgroundScrollLock(locked) {
  if (locked) {
    document.addEventListener('wheel', preventBackgroundScroll, { passive: false })
    document.addEventListener('touchmove', preventBackgroundScroll, { passive: false })
    return
  }
  document.removeEventListener('wheel', preventBackgroundScroll)
  document.removeEventListener('touchmove', preventBackgroundScroll)
}

watch(
  () => props.modelValue,
  (open) => {
    setBackgroundScrollLock(open)
  }
)

onUnmounted(() => {
  setBackgroundScrollLock(false)
})

async function fetchDetail() {
  if (!props.orderId) return
  loading.value = true
  currentImageIndex.value = 0
  try {
    const res = await orderApi.getDetail(props.orderId)
    order.value = res.data
  } finally {
    loading.value = false
  }
}

watch(
  () => [props.modelValue, props.orderId],
  ([open, id]) => {
    if (open && id) {
      fetchDetail()
    }
  }
)

function handleClosed() {
  setBackgroundScrollLock(false)
  order.value = null
  currentImageIndex.value = 0
  reportVisible.value = false
}

function prevImage() {
  const total = order.value?.images?.length || 0
  if (total <= 1) return
  currentImageIndex.value = (currentImageIndex.value - 1 + total) % total
}

function nextImage() {
  const total = order.value?.images?.length || 0
  if (total <= 1) return
  currentImageIndex.value = (currentImageIndex.value + 1) % total
}

async function handleRequestComplete() {
  await ElMessageBox.confirm('确认申请完成该订单？', '提示', { type: 'warning' })
  operating.value = true
  try {
    await orderApi.requestComplete(order.value.id)
    ElMessage.success('已申请完成，等待发布人确认')
    await fetchDetail()
    emit('updated')
  } finally {
    operating.value = false
  }
}

async function handleConfirmComplete() {
  await ElMessageBox.confirm('确认该订单已完成？', '提示', { type: 'warning' })
  operating.value = true
  try {
    await orderApi.confirmComplete(order.value.id)
    ElMessage.success('订单已确认完成')
    await fetchDetail()
    emit('updated')
  } finally {
    operating.value = false
  }
}

function goReview() {
  emit('review', order.value.id)
  visible.value = false
}
</script>

<style scoped>
.close-btn {
  position: absolute;
  top: 16px;
  right: 16px;
  z-index: 10;
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.92);
  color: #333;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.12);
  transition: background 0.2s;
}

.close-btn:hover {
  background: #fff;
}

.detail-shell {
  display: flex;
  height: 80vh;
  min-height: 480px;
  background: #fff;
}

.media-pane {
  position: relative;
  flex: 0 0 55%;
  background: #111;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.media-image {
  width: 100%;
  height: 100%;
}

.media-image :deep(img) {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.media-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32px;
  box-sizing: border-box;
  background: rgb(250, 244, 227);
}

.placeholder-title {
  color: #333;
  font-size: 28px;
  font-weight: 600;
  text-align: center;
  line-height: 1.45;
  word-break: break-word;
}

.media-nav {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 40px;
  height: 40px;
  border: none;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.85);
  color: #333;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.2s;
}

.media-nav:hover {
  background: #fff;
}

.media-nav.prev {
  left: 16px;
}

.media-nav.next {
  right: 16px;
}

.media-dots {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 8px;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.45);
  transition: background 0.2s, transform 0.2s;
}

.dot.active {
  background: #fff;
  transform: scale(1.15);
}

.content-pane {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  background: #fff;
}

.publisher-row {
  display: flex;
  align-items: center;
  padding: 20px 24px 16px;
  border-bottom: 1px solid #f3f4f6;
}

.publisher-info {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.publisher-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #1a73e8;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.publisher-name {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a1a;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.footer-tags {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

.footer-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  justify-content: flex-end;
  margin-left: auto;
}

.scroll-body {
  flex: 1;
  overflow-y: auto;
  padding: 20px 24px;
}

.detail-title {
  margin: 0 0 16px;
  font-size: 20px;
  font-weight: 700;
  line-height: 1.45;
  color: #1a1a1a;
}

.detail-desc {
  margin: 0 0 16px;
  font-size: 15px;
  line-height: 1.75;
  color: #444;
  white-space: pre-wrap;
  word-break: break-word;
}

.meta-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding-top: 8px;
  border-top: 1px solid #f3f4f6;
}

.meta-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.meta-label {
  font-size: 14px;
  color: #888;
}

.meta-value {
  font-size: 14px;
  color: #333;
  text-align: right;
}

.reward-item .meta-value.reward {
  font-size: 22px;
  font-weight: 700;
  color: #f56c6c;
}

.review-section {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f3f4f6;
}

.review-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
}

.review-label {
  font-size: 14px;
  font-weight: 600;
  color: #1a1a1a;
}

.review-time {
  font-size: 12px;
  color: #999;
}

.review-rate {
  margin-bottom: 10px;
}

.review-content {
  margin: 0;
  font-size: 14px;
  line-height: 1.75;
  color: #444;
  white-space: pre-wrap;
  word-break: break-word;
}

.review-content.empty {
  color: #999;
}

.footer-bar {
  padding: 16px 24px 20px;
  border-top: 1px solid #f3f4f6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.action-btn {
  min-width: 120px;
  font-size: 15px;
  font-weight: 600;
}

.report-btn {
  min-width: 88px;
}

@media (max-width: 900px) {
  .detail-shell {
    flex-direction: column;
    height: 85vh;
  }

  .media-pane {
    flex: 0 0 42%;
    min-height: 220px;
  }

  .content-pane {
    flex: 1;
    min-height: 0;
  }
}
</style>

<style>
.order-detail-overlay {
  background-color: rgba(0, 0, 0, 0.55) !important;
}

.order-detail-dialog {
  border-radius: 16px !important;
  overflow: hidden;
  padding: 0 !important;
  box-shadow: 0 16px 48px rgba(0, 0, 0, 0.22) !important;
}

.order-detail-dialog .el-dialog__header {
  display: none;
}

.order-detail-dialog .el-dialog__body {
  padding: 0;
  position: relative;
}
</style>
