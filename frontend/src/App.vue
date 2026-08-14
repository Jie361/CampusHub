<template>
  <div id="app">
    <el-container v-if="userStore.isLoggedIn" class="app-shell">
      <el-header class="app-header">
        <div class="header-inner">
          <div class="header-brand" @click="$router.push('/demand/list')">
            <span class="brand-logo">🎓</span>
            <span class="brand-text">CampusHub</span>
          </div>

          <el-menu
            mode="horizontal"
            :router="true"
            :default-active="$route.path"
            class="header-nav"
            :ellipsis="false"
          >
            <el-menu-item index="/demand/list">
              <el-icon><Grid /></el-icon>需求广场
            </el-menu-item>
            <el-menu-item index="/order/list">
              <el-icon><List /></el-icon>我的订单
            </el-menu-item>
            <el-menu-item index="/notification">
              <el-icon><Bell /></el-icon>
              <span class="nav-notification-label">
                消息通知
                <span
                  v-if="notificationStore.unreadCount > 0"
                  class="nav-unread-badge"
                >{{ unreadBadgeText }}</span>
              </span>
            </el-menu-item>
          </el-menu>

          <div class="header-user">
            <el-dropdown trigger="click" @command="handleCommand">
              <div class="user-trigger">
                <el-avatar :size="32" class="user-avatar">
                  {{ userStore.username?.charAt(0)?.toUpperCase() }}
                </el-avatar>
                <span class="user-name">{{ userStore.username }}</span>
                <el-icon class="arrow-icon"><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>个人资料
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </el-header>

      <el-main class="app-main">
        <router-view />
      </el-main>
    </el-container>
    <router-view v-else />
  </div>
</template>

<script setup>
import { computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { Grid, List, Bell, User, ArrowDown, SwitchButton } from '@element-plus/icons-vue'
import { useUserStore } from './stores/user'
import { useNotificationStore } from './stores/notification'

const router = useRouter()
const userStore = useUserStore()
const notificationStore = useNotificationStore()

const unreadBadgeText = computed(() => {
  const count = notificationStore.unreadCount
  return count > 99 ? '99+' : String(count)
})

onMounted(() => {
  if (userStore.isLoggedIn) {
    notificationStore.fetchUnreadCount()
  }
})

watch(
  () => userStore.isLoggedIn,
  (loggedIn) => {
    if (loggedIn) notificationStore.fetchUnreadCount()
    else notificationStore.reset()
  }
)

function handleCommand(cmd) {
  if (cmd === 'profile') router.push('/profile')
  else if (cmd === 'logout') {
    userStore.clearAuth()
    router.push('/login')
  }
}
</script>

<style scoped>
.app-shell {
  width: 100%;
  min-height: 100vh;
  flex-direction: column;
}

.app-header {
  background: #fff;
  border-bottom: 1px solid #e8eaed;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  padding: 0;
  height: 60px;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
}

.header-inner {
  width: 100%;
  height: 100%;
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  align-items: center;
  padding: 0 72px;
  gap: 24px;
  box-sizing: border-box;
}

.header-brand {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  flex-shrink: 0;
  justify-self: start;
}

.brand-logo { font-size: 28px; }

.brand-text {
  font-size: 22px;
  font-weight: 700;
  color: #1a73e8;
  letter-spacing: 1px;
}

.header-nav {
  justify-self: center;
  border-bottom: none !important;
  height: 60px;
  width: auto;
}

.header-nav :deep(.el-menu-item) {
  height: 60px;
  line-height: 60px;
  font-size: 16px;
  display: flex;
  align-items: center;
  gap: 0;
}

.header-nav :deep(.el-menu-item .el-icon) {
  font-size: 18px;
  margin-right: 2px;
}

.nav-notification-label {
  position: relative;
  display: inline-block;
}

.nav-unread-badge {
  position: absolute;
  top: 10px;
  right: -15px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 14px;
  height: 14px;
  padding: 0 3px;
  border-radius: 7px;
  background: #1a73e8;
  color: #fff;
  font-size: 9px;
  font-weight: 600;
  line-height: 1;
  white-space: nowrap;
  pointer-events: none;
  box-sizing: border-box;
}

.header-user {
  justify-self: end;
  flex-shrink: 0;
}

.user-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: background 0.2s;
}

.user-trigger:hover { background: #f5f7fa; }

.user-avatar {
  background: #1a73e8;
  color: #fff;
  font-weight: 600;
  font-size: 14px;
}

.user-name {
  font-size: 14px;
  color: #333;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.arrow-icon { color: #999; font-size: 12px; }

.app-main {
  width: 100%;
  flex: 1;
  margin-top: 60px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
  padding: 24px;
  box-sizing: border-box;
}
</style>
