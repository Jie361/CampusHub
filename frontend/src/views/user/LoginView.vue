<template>
  <div class="login-page">
    <div class="login-left">
      <div class="brand">
        <div class="brand-icon">🎓</div>
        <h1 class="brand-name">CampusHub</h1>
        <p class="brand-slogan">校园互助，让每一次帮助都有价值</p>
      </div>
      <ul class="feature-list">
        <li><span class="feature-icon">📦</span>快递代取，省时省力</li>
        <li><span class="feature-icon">📚</span>学习辅导，共同进步</li>
        <li><span class="feature-icon">🔄</span>二手交换，物尽其用</li>
        <li><span class="feature-icon">🤝</span>活动组队，结识伙伴</li>
      </ul>
    </div>

    <div class="login-right">
      <div class="login-box">
        <h2 class="login-title">欢迎回来</h2>
        <p class="login-subtitle">登录你的 CampusHub 账号</p>

        <div class="login-tabs">
          <span :class="['tab-item', { active: loginType === 'studentId' }]" @click="switchType('studentId')">学号登录</span>
          <span :class="['tab-item', { active: loginType === 'phone' }]" @click="switchType('phone')">手机号登录</span>
        </div>

        <el-form ref="formRef" :model="form" :rules="currentRules" size="large">
          <el-form-item prop="account">
            <el-input
              v-model="form.account"
              :placeholder="loginType === 'studentId' ? '请输入学号' : '请输入手机号'"
              :prefix-icon="loginType === 'studentId' ? User : Phone"
              clearable
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              :loading="loading"
              @click="handleLogin"
              class="submit-btn"
            >
              登录
            </el-button>
          </el-form-item>
        </el-form>

        <div class="form-footer">
          还没有账号？
          <el-link type="primary" @click="$router.push('/register')">立即注册</el-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Phone } from '@element-plus/icons-vue'
import { userApi } from '../../api/user'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const loading = ref(false)
const userStore = useUserStore()

const loginType = ref('studentId')
const form = reactive({ account: '', password: '' })

const studentIdRules = {
  account: [
    { required: true, message: '请输入学号', trigger: 'blur' },
    { pattern: /^\d{8,12}$/, message: '学号格式不正确（8-12位数字）', trigger: 'blur' }
  ],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const phoneRules = {
  account: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const currentRules = computed(() => loginType.value === 'studentId' ? studentIdRules : phoneRules)

function switchType(type) {
  loginType.value = type
  form.account = ''
  formRef.value?.clearValidate()
}

async function handleLogin() {
  await formRef.value.validate()
  loading.value = true
  try {
    const res = await userApi.login({
      account: form.account,
      password: form.password
    })
    userStore.setAuth(res.data)
    ElMessage.success('登录成功')
    const redirect = route.query.redirect || '/demand/list'
    router.push(redirect)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  display: flex;
  min-height: 100vh;
}

.login-left {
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

.brand-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.brand-name {
  font-size: 36px;
  font-weight: 700;
  margin: 0 0 12px;
  letter-spacing: 2px;
}

.brand-slogan {
  font-size: 16px;
  opacity: 0.85;
  margin: 0;
}

.feature-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.feature-list li {
  font-size: 15px;
  opacity: 0.9;
  display: flex;
  align-items: center;
  gap: 10px;
}

.feature-icon {
  font-size: 20px;
}

.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  padding: 40px;
}

.login-box {
  width: 100%;
  max-width: 360px;
}

.login-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a2e;
  margin: 0 0 8px;
}

.login-subtitle {
  color: #888;
  font-size: 14px;
  margin: 0 0 24px;
}

.login-tabs {
  display: flex;
  gap: 24px;
  margin-bottom: 24px;
  border-bottom: 1px solid #eee;
  padding-bottom: 12px;
}

.tab-item {
  font-size: 15px;
  color: #999;
  cursor: pointer;
  padding-bottom: 12px;
  margin-bottom: -13px;
  transition: all 0.2s;
}

.tab-item.active {
  color: #1a73e8;
  font-weight: 600;
  border-bottom: 2px solid #1a73e8;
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
  .login-left { display: none; }
  .login-right { width: 100%; }
}
</style>
