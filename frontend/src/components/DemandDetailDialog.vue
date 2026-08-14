<template>
  <el-dialog
    v-model="visible"
    width="68vw"
    top="10vh"
    destroy-on-close
    :show-close="false"
    :lock-scroll="false"
    append-to-body
    class="demand-detail-dialog"
    modal-class="demand-detail-overlay"
    @closed="handleClosed"
  >
    <button type="button" class="close-btn" aria-label="关闭" @click="visible = false">
      <el-icon><Close /></el-icon>
    </button>

    <div v-loading="loading" class="detail-shell">
      <template v-if="demand">
        <!-- 左侧：图片区 -->
        <div class="media-pane">
          <template v-if="demand.images?.length">
            <el-image
              :src="resolveImageUrl(demand.images[currentImageIndex])"
              :preview-src-list="demand.images.map(resolveImageUrl)"
              fit="contain"
              class="media-image"
            />
            <button
              v-if="demand.images.length > 1"
              type="button"
              class="media-nav prev"
              aria-label="上一张"
              @click="prevImage"
            >
              <el-icon><ArrowLeft /></el-icon>
            </button>
            <button
              v-if="demand.images.length > 1"
              type="button"
              class="media-nav next"
              aria-label="下一张"
              @click="nextImage"
            >
              <el-icon><ArrowRight /></el-icon>
            </button>
            <div v-if="demand.images.length > 1" class="media-dots">
              <span
                v-for="(_, index) in demand.images"
                :key="index"
                class="dot"
                :class="{ active: index === currentImageIndex }"
              />
            </div>
          </template>
          <div v-else class="media-placeholder">
            <span class="placeholder-title">{{ demand.title }}</span>
          </div>
        </div>

        <!-- 右侧：内容区 -->
        <div class="content-pane">
          <div class="publisher-row">
            <div class="publisher-info">
              <span class="publisher-avatar">{{ demand.publisherName?.charAt(0)?.toUpperCase() || '?' }}</span>
              <span class="publisher-name">{{ demand.publisherName }}</span>
            </div>
          </div>

          <div class="scroll-body">
            <h2 class="detail-title">{{ demand.title }}</h2>
            <p class="detail-desc">{{ demand.description }}</p>

            <div class="meta-list">
              <div class="meta-item reward-item">
                <span class="meta-label">酬劳</span>
                <span class="meta-value reward">¥{{ demand.reward }}</span>
              </div>
              <div v-if="demand.contactInfo" class="meta-item">
                <span class="meta-label">联系方式</span>
                <span class="meta-value">{{ demand.contactInfo }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">截止时间</span>
                <span class="meta-value">{{ demand.deadline }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">发布时间</span>
                <span class="meta-value">{{ demand.createdAt }}</span>
              </div>
            </div>
          </div>

          <div class="footer-bar">
            <div class="footer-tags">
              <el-tag :type="typeTagMap[demand.type]" size="small" effect="light">
                {{ typeNameMap[demand.type] }}
              </el-tag>
              <el-tag :type="statusTagMap[demand.status]" size="small" effect="light">
                {{ statusNameMap[demand.status] }}
              </el-tag>
            </div>
            <div class="footer-actions">
              <el-button
                v-if="demand.status === 'OPEN' && !isOwner"
                type="primary"
                size="large"
                round
                class="action-btn"
                :loading="accepting"
                @click="handleAccept"
              >
                接单
              </el-button>
              <el-button
                v-if="isOwner && demand.status === 'OPEN'"
                type="danger"
                size="large"
                round
                class="action-btn"
                @click="handleCancel"
              >
                取消需求
              </el-button>
            </div>
          </div>
        </div>
      </template>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, ArrowRight, Close } from '@element-plus/icons-vue'
import { demandApi } from '../api/demand'
import { orderApi } from '../api/order'
import { resolveImageUrl } from '../utils/apiMapper'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  demandId: {
    type: [String, Number],
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'accepted', 'cancelled'])

const router = useRouter()
const loading = ref(false)
const accepting = ref(false)
const demand = ref(null)
const currentImageIndex = ref(0)

const typeNameMap = { EXPRESS: '快递代取', TUTORING: '学习辅导', SECONDHAND: '二手交换', TEAM: '活动组队', OTHER: '其他' }
const typeTagMap = { EXPRESS: '', TUTORING: 'success', SECONDHAND: 'warning', TEAM: 'danger', OTHER: 'info' }
const statusNameMap = { OPEN: '待接单', IN_PROGRESS: '进行中', COMPLETED: '已完成', CANCELLED: '已取消' }
const statusTagMap = { OPEN: 'info', IN_PROGRESS: 'primary', COMPLETED: 'info', CANCELLED: 'danger' }

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const currentUserId = computed(() => localStorage.getItem('userId'))
const isOwner = computed(() => demand.value?.publisherId == currentUserId.value)

function preventBackgroundScroll(event) {
  if (event.target instanceof Element && event.target.closest('.demand-detail-dialog')) {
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
  if (!props.demandId) return
  loading.value = true
  currentImageIndex.value = 0
  try {
    const res = await demandApi.getDetail(props.demandId)
    demand.value = res.data
  } finally {
    loading.value = false
  }
}

watch(
  () => [props.modelValue, props.demandId],
  ([open, id]) => {
    if (open && id) {
      fetchDetail()
    }
  }
)

function handleClosed() {
  setBackgroundScrollLock(false)
  demand.value = null
  currentImageIndex.value = 0
}

function prevImage() {
  const total = demand.value?.images?.length || 0
  if (total <= 1) return
  currentImageIndex.value = (currentImageIndex.value - 1 + total) % total
}

function nextImage() {
  const total = demand.value?.images?.length || 0
  if (total <= 1) return
  currentImageIndex.value = (currentImageIndex.value + 1) % total
}

async function handleAccept() {
  await ElMessageBox.confirm('确认接单？', '提示', { type: 'warning' })
  accepting.value = true
  try {
    await orderApi.accept(demand.value.id)
    ElMessage.success('接单成功')
    visible.value = false
    emit('accepted')
    router.push('/order/list')
  } finally {
    accepting.value = false
  }
}

async function handleCancel() {
  await ElMessageBox.confirm('确认取消该需求？', '提示', { type: 'warning' })
  await demandApi.cancel(demand.value.id)
  ElMessage.success('需求已取消')
  visible.value = false
  emit('cancelled')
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

.footer-bar {
  padding: 16px 24px 20px;
  border-top: 1px solid #f3f4f6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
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
  align-items: center;
  flex-shrink: 0;
  margin-left: auto;
  min-width: 120px;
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
  margin: 0 0 24px;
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

.action-btn {
  min-width: 120px;
  font-size: 15px;
  font-weight: 600;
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
.demand-detail-overlay {
  background-color: rgba(0, 0, 0, 0.55) !important;
}

.demand-detail-dialog {
  border-radius: 16px !important;
  overflow: hidden;
  padding: 0 !important;
  box-shadow: 0 16px 48px rgba(0, 0, 0, 0.22) !important;
}

.demand-detail-dialog .el-dialog__header {
  display: none;
}

.demand-detail-dialog .el-dialog__body {
  padding: 0;
  position: relative;
}
</style>
