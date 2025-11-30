<template>
  <div class="header">
    <div class="header-left">
      <div class="logo">
        <img src="@/assets/logo.png" alt="Logo">
        <span class="title">Campus Safety Alert System</span>
      </div>
    </div>
    <div class="header-right">
      <div class="notification">
        <el-badge :value="notificationCount" :max="99" class="notification-badge">
          <el-button :icon="Bell" circle class="noti-btn" />
        </el-badge>
      </div>
      <div class="user-info">
        <el-dropdown trigger="click">
          <div class="user-avatar">
            <el-avatar :size="36" :src="userAvatar" />
            <span class="username">{{ realName }}</span>
            <el-icon><CaretBottom /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="navigateToProfile">个人主页</el-dropdown-item>
              <el-dropdown-item>系统设置</el-dropdown-item>
              <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { Bell, CaretBottom } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { formatDate, getUserAvatar } from '@/utils'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const currentDateTime = ref('')
const notificationCount = ref(5)
const realName = ref(userStore.userInfo?.realName || '未登录')
const userAvatar = ref(getUserAvatar())

let timer = null

// 监听用户信息变化
watch(() => userStore.userInfo, (newUserInfo) => {
  if (newUserInfo) {
    realName.value = newUserInfo.realName || newUserInfo.username
    userAvatar.value = getUserAvatar(newUserInfo)
  } else {
    realName.value = '未登录'
    userAvatar.value = getUserAvatar()
  }
}, { immediate: true })

const updateDateTime = () => {
  currentDateTime.value = formatDate(new Date(), 'YYYY-MM-DD HH:mm:ss')
}

onMounted(async () => {
  updateDateTime()
  timer = setInterval(updateDateTime, 1000)
  
  // 获取用户信息
  try {
    const userInfo = JSON.parse(localStorage.getItem('user'))
    if (userInfo) {
      realName.value = userInfo.realName || userInfo.username
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})

const handleLogout = async () => {
  // 清除本地存储的用户信息和token
  localStorage.removeItem('user')
  localStorage.removeItem('token')
  
  // 重置userStore状态
  userStore.token = ''
  userStore.userInfo = null
  
  // 提示用户已退出
  ElMessage.success('退出登录成功')
  
  // 重定向到登录页
  router.push('/login')
}

const navigateToProfile = () => {
  router.push('/profile')
}
</script>

<style lang="scss" scoped>
.header {
  height: 72px;
  background: linear-gradient(90deg, #1e2a78 0%, #2699fb 100%);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 36px;
  color: #fff;
  box-shadow: 0 4px 24px 0 rgba(38,153,251,0.10), 0 2px 8px 0 rgba(30,42,120,0.08);
  border-radius: 0 0 18px 18px;
  position: relative;
  z-index: 20;
  filter: drop-shadow(0 2px 12px #2699fb33);

  .header-left {
    display: flex;
    align-items: center;
    .logo {
      display: flex;
      align-items: center;
      gap: 12px;
      img {
        height: 48px;
        filter: drop-shadow(0 2px 8px #fff8);
      }
      .title {
        font-size: 28px;
        font-weight: 800;
        letter-spacing: 2px;
        background: linear-gradient(45deg, #fff, #aeefff 60%, #2699fb 100%);
        -webkit-background-clip: text;
        -webkit-text-fill-color: transparent;
        text-shadow: 0 2px 8px #2699fb33;
        margin-left: 5px;
      }
    }
  }
  
  .header-right {
    display: flex;
    align-items: center;
    gap: 22px;
    
    .notification {
      .notification-badge {
        :deep(.el-badge__content) {
          background: #f56c6c;
          font-size: 14px;
          box-shadow: 0 2px 8px #f56c6c44;
        }
        .noti-btn {
          font-size: 22px;
          background: rgba(255,255,255,0.12);
          color: #fff;
          box-shadow: 0 2px 8px #f56c6c22;
          transition: background 0.3s;
          &:hover {
            background: rgba(255,255,255,0.22);
          }
        }
      }
    }
    .user-info {
      .user-avatar {
        display: flex;
        align-items: center;
        gap: 10px;
        cursor: pointer;
        padding: 7px 14px;
        border-radius: 28px;
        background: rgba(255,255,255,0.12);
        box-shadow: 0 2px 8px #2699fb22;
        transition: all 0.3s;
        &:hover {
          background: rgba(255,255,255,0.22);
          transform: translateY(-2px);
        }
        .username {
          font-size: 16px;
          font-weight: 600;
          margin: 0 4px;
        }
      }
    }
  }
}
</style> 