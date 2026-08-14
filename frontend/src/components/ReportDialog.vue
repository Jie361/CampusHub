<template>
  <el-dialog
    v-model="visible"
    width="560px"
    align-center
    destroy-on-close
    :show-close="false"
    :lock-scroll="false"
    append-to-body
    class="report-dialog"
    modal-class="report-overlay"
    @closed="handleClosed"
  >
    <button type="button" class="close-btn" aria-label="关闭" @click="visible = false">
      <el-icon><Close /></el-icon>
    </button>

    <div class="report-shell">
      <h2 class="report-title">举报订单</h2>

      <div class="report-body">
        <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
          <el-form-item label="举报类型" prop="category">
            <el-select v-model="form.category" placeholder="请选择举报类型" style="width:100%">
              <el-option label="虚假任务" value="虚假任务" />
              <el-option label="态度恶劣" value="态度恶劣" />
              <el-option label="未按约定完成" value="未按约定完成" />
              <el-option label="其他违规行为" value="其他违规行为" />
            </el-select>
          </el-form-item>
          <el-form-item label="详细说明" prop="detail">
            <el-input
              v-model="form.detail"
              type="textarea"
              :rows="4"
              placeholder="请描述具体情况，便于平台核实"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
        </el-form>
        <p class="report-tip">提交后平台将尽快处理，请勿重复举报。</p>
      </div>

      <div class="footer-bar">
        <el-button size="large" round class="action-btn" @click="visible = false">取消</el-button>
        <el-button type="danger" size="large" round class="action-btn" :loading="loading" @click="handleSubmit">
          提交举报
        </el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, watch, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Close } from '@element-plus/icons-vue'
import { reportApi } from '../api/report'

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

const form = reactive({
  category: '',
  detail: ''
})

const rules = {
  category: [{ required: true, message: '请选择举报类型', trigger: 'change' }],
  detail: [{ required: true, message: '请填写详细说明', trigger: 'blur' }]
}

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

function preventBackgroundScroll(event) {
  if (event.target instanceof Element && event.target.closest('.report-dialog')) {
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
  form.category = ''
  form.detail = ''
  formRef.value?.resetFields()
}

function handleClosed() {
  setBackgroundScrollLock(false)
  resetForm()
}

function buildReason() {
  return `【${form.category}】${form.detail.trim()}`
}

async function handleSubmit() {
  if (!props.orderId) return
  await formRef.value.validate()
  loading.value = true
  try {
    await reportApi.submit({
      targetType: 'ORDER',
      targetId: props.orderId,
      reason: buildReason()
    })
    ElMessage.success('举报成功，我们将尽快处理')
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

.report-shell {
  display: flex;
  flex-direction: column;
  background: #fff;
}

.report-title {
  margin: 0;
  padding: 48px 40px 12px;
  font-size: 20px;
  font-weight: 700;
  color: #1a1a1a;
}

.report-body {
  padding: 20px 40px 8px;
}

.report-body :deep(.el-form-item) {
  margin-bottom: 28px;
}

.report-body :deep(.el-form-item:last-child) {
  margin-bottom: 0;
}

.report-tip {
  margin: 16px 0 0;
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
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
.report-overlay {
  background-color: rgba(0, 0, 0, 0.55) !important;
}

.report-dialog {
  border-radius: 16px !important;
  overflow: hidden;
  padding: 0 !important;
  box-shadow: 0 16px 48px rgba(0, 0, 0, 0.22) !important;
}

.report-dialog .el-dialog__header {
  display: none;
}

.report-dialog .el-dialog__body {
  padding: 0;
  position: relative;
}
</style>
