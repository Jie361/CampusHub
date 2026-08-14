<template>
  <el-dialog
    v-model="visible"
    width="980px"
    align-center
    destroy-on-close
    :show-close="false"
    :lock-scroll="false"
    append-to-body
    class="demand-publish-dialog"
    modal-class="demand-publish-overlay"
    @closed="handleClosed"
  >
    <button type="button" class="close-btn" aria-label="关闭" @click="visible = false">
      <el-icon><Close /></el-icon>
    </button>

    <div class="publish-shell">
      <h2 class="publish-title">发布需求</h2>

      <div class="publish-body">
        <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
          <el-form-item label="需求标题" prop="title">
            <el-input v-model="form.title" placeholder="简洁描述你的需求" maxlength="50" show-word-limit />
          </el-form-item>
          <el-form-item label="需求类型" prop="type">
            <el-select v-model="form.type" placeholder="请选择类型" style="width:100%">
              <el-option label="快递代取" value="EXPRESS" />
              <el-option label="学习辅导" value="TUTORING" />
              <el-option label="二手交换" value="SECONDHAND" />
              <el-option label="活动组队" value="TEAM" />
              <el-option label="其他" value="OTHER" />
            </el-select>
          </el-form-item>
          <el-form-item label="详细描述" prop="description">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="4"
              placeholder="详细描述需求内容、时间、地点等"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
          <el-form-item label="联系方式">
            <el-input
              v-model="form.contactInfo"
              placeholder="选填，如微信号、QQ、手机号等"
              maxlength="100"
              show-word-limit
            />
          </el-form-item>
          <el-form-item label="需求图片">
            <div class="upload-block">
              <el-upload
                v-model:file-list="fileList"
                list-type="picture-card"
                accept="image/jpeg,image/png"
                :limit="3"
                :http-request="handleUpload"
                :before-upload="beforeUpload"
                :on-remove="handleRemove"
              >
                <el-icon><Plus /></el-icon>
              </el-upload>
              <p class="upload-tip">最多上传 3 张，支持 JPG/PNG，单张不超过 5MB</p>
            </div>
          </el-form-item>
          <el-form-item label="酬劳" prop="reward">
            <el-input-number v-model="form.reward" :min="0" :precision="2" :step="1" style="width:100%" />
          </el-form-item>
          <el-form-item label="截止时间" prop="deadline">
            <el-date-picker
              v-model="form.deadline"
              type="datetime"
              placeholder="选择截止时间"
              style="width:100%"
              :disabled-date="disabledDate"
            />
          </el-form-item>
        </el-form>
      </div>

      <div class="footer-bar">
        <el-button size="large" round class="action-btn" @click="visible = false">取消</el-button>
        <el-button type="primary" size="large" round class="action-btn" :loading="loading" @click="handleSubmit">
          发布
        </el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, watch, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Close } from '@element-plus/icons-vue'
import { demandApi } from '../api/demand'
import { uploadApi } from '../api/upload'
import { resolveImageUrl } from '../utils/apiMapper'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'published'])

const formRef = ref(null)
const loading = ref(false)
const fileList = ref([])

const form = reactive({
  title: '',
  type: '',
  description: '',
  contactInfo: '',
  reward: 0,
  deadline: null,
  images: []
})

const rules = {
  title: [{ required: true, message: '请输入需求标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择需求类型', trigger: 'change' }],
  description: [{ required: true, message: '请填写详细描述', trigger: 'blur' }],
  deadline: [{ required: true, message: '请选择截止时间', trigger: 'change' }]
}

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

function preventBackgroundScroll(event) {
  if (event.target instanceof Element && event.target.closest('.demand-publish-dialog')) {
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

function disabledDate(time) {
  const todayStart = new Date()
  todayStart.setHours(0, 0, 0, 0)
  return time.getTime() < todayStart.getTime()
}

function beforeUpload(file) {
  const isImage = ['image/jpeg', 'image/png', 'image/jpg'].includes(file.type)
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('仅支持 JPG/PNG 图片')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

async function handleUpload({ file, onSuccess, onError }) {
  try {
    const res = await uploadApi.uploadImage(file)
    const uploadedUrl = res.data.url
    form.images.push(uploadedUrl)
    onSuccess({ url: resolveImageUrl(uploadedUrl) })
  } catch (error) {
    onError(error)
  }
}

function handleRemove(uploadFile) {
  const displayUrl = uploadFile.url || uploadFile.response?.url
  if (!displayUrl) return
  form.images = form.images.filter((item) => resolveImageUrl(item) !== displayUrl)
}

function resetForm() {
  form.title = ''
  form.type = ''
  form.description = ''
  form.contactInfo = ''
  form.reward = 0
  form.deadline = null
  form.images = []
  fileList.value = []
  formRef.value?.resetFields()
}

function handleClosed() {
  setBackgroundScrollLock(false)
  resetForm()
}

async function handleSubmit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await demandApi.publish(form)
    ElMessage.success('需求发布成功')
    visible.value = false
    emit('published')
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

.publish-shell {
  display: flex;
  flex-direction: column;
  height: 85vh;
  max-height: 90vh;
  background: #fff;
}

.publish-title {
  margin: 0;
  padding: 56px 56px 12px;
  font-size: 20px;
  font-weight: 700;
  color: #1a1a1a;
}

.publish-body {
  flex: 1;
  overflow-y: auto;
  padding: 28px 56px 16px;
}

.publish-body :deep(.el-form-item) {
  margin-bottom: 32px;
}

.publish-body :deep(.el-form-item:last-child) {
  margin-bottom: 0;
}

.upload-block {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  width: 100%;
}

.upload-block :deep(.el-upload-list__item-preview) {
  display: none !important;
}

.upload-block :deep(.el-upload-list__item-actions) {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
}

.upload-block :deep(.el-upload-list__item-delete) {
  margin: 0;
}

.upload-tip {
  margin: 10px 0 0;
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
}

.footer-bar {
  padding: 16px 36px 20px;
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
.demand-publish-overlay {
  background-color: rgba(0, 0, 0, 0.55) !important;
}

.demand-publish-dialog {
  border-radius: 16px !important;
  overflow: hidden;
  padding: 0 !important;
  box-shadow: 0 16px 48px rgba(0, 0, 0, 0.22) !important;
}

.demand-publish-dialog .el-dialog__header {
  display: none;
}

.demand-publish-dialog .el-dialog__body {
  padding: 0;
  position: relative;
}
</style>
