<template>
  <div class="register-page">
    <div class="register-left">
      <div class="brand">
        <div class="brand-icon">🎓</div>
        <h1 class="brand-name">CampusHub</h1>
        <p class="brand-slogan">校园互助，让每一次帮助都有价值</p>
      </div>
      <div class="steps-hint">
        <h3>注册只需三步</h3>
        <div class="step"><span class="step-num">1</span>填写学号与手机号</div>
        <div class="step"><span class="step-num">2</span>设置登录密码</div>
        <div class="step"><span class="step-num">3</span>开始互助之旅</div>
      </div>
    </div>

    <div class="register-right">
      <div class="register-box">
        <h2 class="register-title">创建账号</h2>
        <p class="register-subtitle">加入 CampusHub，开始校园互助</p>

        <el-form ref="formRef" :model="form" :rules="rules" size="large">
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入昵称"
              :prefix-icon="UserFilled"
              clearable
            />
          </el-form-item>
          <el-form-item prop="studentId">
            <el-input
              v-model="form.studentId"
              placeholder="请输入学号（8-12位数字）"
              :prefix-icon="Postcard"
              clearable
            />
          </el-form-item>
          <el-form-item prop="phone">
            <el-input
              v-model="form.phone"
              placeholder="请输入手机号"
              :prefix-icon="Phone"
              clearable
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请设置密码（至少6位）"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              :loading="loading"
              @click="handleRegister"
              class="submit-btn"
            >
              注册
            </el-button>
          </el-form-item>
        </el-form>

        <div class="form-footer">
          已有账号？
          <el-link type="primary" @click="$router.push('/login')">立即登录</el-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { UserFilled, Lock, Phone, Postcard } from '@element-plus/icons-vue'
import { userApi } from '../../api/user'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({ username: '', studentId: '', phone: '', password: '', confirmPassword: '' })

const rules = {
  username: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  studentId: [
    { required: true, message: '请输入学号', trigger: 'blur' },
    { pattern: /^\d{8,12}$/, message: '学号格式不正确（8-12位数字）', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请设置密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.password) callback(new Error('两次密码不一致'))
        else callback()
      },
      trigger: 'blur'
    }
  ]
}

async function handleRegister() {
  await formRef.value.validate()
  loading.value = true
  try {
    await userApi.register({
      nickname: form.username,
      studentId: form.studentId,
      phone: form.phone,
      password: form.password
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  display: flex;
  min-height: 100vh;
}

.register-left {
  flex: 1;
  background: linear-gradient(135deg, #1a73e8 0%, #0d47a1 100%);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 60px 40px;
  color: #fff;
}

.brand {
  text-align: center;
  margin-bottom: 48px;
}

.brand-icon { font-size: 64px; margin-bottom: 16px; }
.brand-name { font-size: 36px; font-weight: 700; margin: 0 0 12px; letter-spacing: 2px; }
.brand-slogan { font-size: 16px; opacity: 0.85; margin: 0; }

.steps-hint h3 { font-size: 18px; margin: 0 0 20px; opacity: 0.9; }

.step {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 15px;
  opacity: 0.9;
  margin-bottom: 16px;
}

.step-num {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: rgba(255,255,255,0.25);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 14px;
  flex-shrink: 0;
}

.register-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  padding: 40px;
}

.register-box {
  width: 100%;
  max-width: 380px;
}

.register-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a2e;
  margin: 0 0 8px;
}

.register-subtitle {
  color: #888;
  font-size: 14px;
  margin: 0 0 28px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  border-radius: 8px;
}

.form-footer {
  text-align: center;
  color: #888;
  font-size: 14px;
  margin-top: 16px;
}

@media (max-width: 768px) {
  .register-left { display: none; }
  .register-right { width: 100%; }
}
</style>
