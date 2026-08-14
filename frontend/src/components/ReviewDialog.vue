<template>
  <el-dialog
    v-model="visible"
    width="560px"
    align-center
    destroy-on-close
    :show-close="false"
    :lock-scroll="false"
    append-to-body
    class="review-dialog"
    modal-class="review-overlay"
    @closed="handleClosed"
  >
    <button type="button" class="close-btn" aria-label="关闭" @click="visible = false">
      <el-icon><Close /></el-icon>
    </button>

    <div class="review-shell">
      <h2 class="review-title">评价订单</h2>

      <div class="review-body">
        <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
          <el-form-item label="综合评分" prop="score">
            <el-rate
              v-model="form.score"
              :max="5"
              show-text
              :texts="['很差', '较差', '一般', '较好', '很好']"
            />
          </el-form-item>
          <el-form-item label="评价内容" prop="content">
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="4"
              placeholder="分享你的服务体验"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
        </el-form>
      </div>

      <div class="footer-bar">
        <el-button size="large" round class="action-btn" @click="visible = false">取消</el-button>
        <el-button type="primary" size="large" round class="action-btn" :loading="loading" @click="handleSubmit">
          提交评价
        </el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, watch, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Close } from '@element-plus/icons-vue'
import { reviewApi } from '../api/review'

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

const emit = defineEmits(['update:modelValue', 'submitted'])

const formRef = ref(null)
const loading = ref(false)

const form = reactive({ score: 5, content: '' })

const scoreTexts = ['很差', '较差', '一般', '较好', '很好']

const rules = {
  score: [{ required: true, message: '请选择评分', trigger: 'change' }],
  content: [{ required: true, message: '请填写评价内容', trigger: 'blur' }]
}

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

function preventBackgroundScroll(event) {
  if (event.target instanceof Element && event.target.closest('.review-dialog')) {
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

function resetForm() {
  form.score = 5
  form.content = ''
  formRef.value?.resetFields()
}

function handleClosed() {
  setBackgroundScrollLock(false)
  resetForm()
}

function getCreditDeltaText(score) {
  if (score >= 4) return '接单人信用分 +1（满分 100 分，超过 100 按 100 计）'
  if (score === 3) return '接单人信用分不变'
  return '接单人信用分 -5'
}

function buildConfirmMessage(score) {
  const scoreLabel = scoreTexts[score - 1] || `${score} 星`
  const creditText = getCreditDeltaText(score)
  return [
    `评价星级：${score} 星（${scoreLabel}）`,
    `信用分影响：${creditText}`,
    '',
    '评价提交后无法更改，请确认无误后再提交。'
  ].join('\n')
}

async function handleSubmit() {
  if (!props.orderId) return
  await formRef.value.validate()

  try {
    await ElMessageBox.confirm(buildConfirmMessage(form.score), '确认提交评价', {
      confirmButtonText: '确认提交',
      cancelButtonText: '再想想',
      type: 'warning',
      customClass: 'review-confirm-box'
    })
  } catch {
    return
  }

  loading.value = true
  try {
    await reviewApi.submit({
      orderId: props.orderId,
      score: form.score,
      content: form.content
    })
    ElMessage.success('评价提交成功')
    visible.value = false
    emit('submitted')
  } finally {
    loading.value = false
  }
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

.review-shell {
  display: flex;
  flex-direction: column;
  background: #fff;
}

.review-title {
  margin: 0;
  padding: 48px 40px 12px;
  font-size: 20px;
  font-weight: 700;
  color: #1a1a1a;
}

.review-body {
  padding: 20px 40px 8px;
}

.review-body :deep(.el-form-item) {
  margin-bottom: 28px;
}

.review-body :deep(.el-form-item:last-child) {
  margin-bottom: 0;
}

.footer-bar {
  padding: 16px 36px 24px;
  border-top: 1px solid #f3f4f6;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.action-btn {
  min-width: 100px;
  font-size: 15px;
  font-weight: 600;
}
</style>

<style>
.review-overlay {
  background-color: rgba(0, 0, 0, 0.55) !important;
}

.review-dialog {
  border-radius: 16px !important;
  overflow: hidden;
  padding: 0 !important;
  box-shadow: 0 16px 48px rgba(0, 0, 0, 0.22) !important;
}

.review-dialog .el-dialog__header {
  display: none;
}

.review-dialog .el-dialog__body {
  padding: 0;
  position: relative;
}

.review-confirm-box .el-message-box__message {
  white-space: pre-line;
  line-height: 1.7;
}
</style>
