<template>
  <div class="profile-container page-content">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <div class="avatar-section">
            <el-avatar :size="64" class="profile-avatar">
              {{ form.username?.charAt(0)?.toUpperCase() }}
            </el-avatar>
            <div>
              <h3 class="profile-name">{{ form.username || '用户' }}</h3>
              <el-tag type="warning" size="small">信用分 {{ form.creditScore ?? '-' }}</el-tag>
            </div>
          </div>
        </div>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" size="large">
        <el-form-item label="昵称" prop="username">
          <el-input v-model="form.username" :prefix-icon="UserFilled" />
        </el-form-item>
        <el-form-item label="学号">
          <el-input v-model="form.studentId" :prefix-icon="Postcard" disabled>
            <template #suffix>
              <el-icon color="#999"><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" :prefix-icon="Phone" disabled>
            <template #suffix>
              <el-icon color="#999"><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSave" class="save-btn">
            保存修改
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { UserFilled, Lock, Phone, Postcard } from '@element-plus/icons-vue'
import { userApi } from '../../api/user'

const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: '', studentId: '', phone: '', creditScore: null })

const rules = {
  username: [{ required: true, message: '请输入昵称', trigger: 'blur' }]
}

onMounted(async () => {
  const res = await userApi.getProfile()
  Object.assign(form, res.data)
})

async function handleSave() {
  await formRef.value.validate()
  loading.value = true
  try {
    await userApi.updateProfile({ username: form.username })
    localStorage.setItem('username', form.username)
    ElMessage.success('保存成功')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.profile-container {
  width: 100%;
  padding: 0;
  box-sizing: border-box;
}

.profile-card :deep(.el-card__header) {
  background: linear-gradient(135deg, #1a73e8 0%, #0d47a1 100%);
  border-radius: 8px 8px 0 0;
  padding: 24px;
}

.card-header { color: #fff; }

.avatar-section {
  display: flex;
  align-items: center;
  gap: 16px;
}

.profile-avatar {
  background: rgba(255,255,255,0.25);
  color: #fff;
  font-size: 24px;
  font-weight: 700;
  flex-shrink: 0;
}

.profile-name {
  margin: 0 0 8px;
  font-size: 20px;
  font-weight: 600;
}

.save-btn { width: 120px; }
</style>
