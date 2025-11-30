<template>
  <div class="sidebar">
    <el-menu
      :default-active="activeMenu"
      class="sidebar-menu"
      :collapse="isCollapse"
      background-color="transparent"
      text-color="#3a4a6b"
      active-text-color="#2699fb"
    >
      <el-menu-item index="/" @click="handleMenuClick('/')">
        <el-icon><HomeFilled /></el-icon>
        <template #title>Home</template>
      </el-menu-item>

      <el-menu-item index="/visualization" @click="handleMenuClick('/visualization')">
        <el-icon><DataAnalysis /></el-icon>
        <template #title>Visualization</template>
      </el-menu-item>

      <el-menu-item index="/events" @click="handleMenuClick('/events')">
        <el-icon><Document /></el-icon>
        <template #title>Blogs</template>
      </el-menu-item>

      <el-menu-item index="/statistics" @click="handleMenuClick('/statistics')">
        <el-icon><ChatLineRound /></el-icon>
        <template #title>Online Forum</template>
      </el-menu-item>

      <el-menu-item index="/personnel" @click="handleMenuClick('/personnel')">
        <el-icon><Share /></el-icon>
        <template #title>Social Media</template>
      </el-menu-item>

      <el-menu-item index="/settings" @click="handleMenuClick('/settings')">
        <el-icon><Bell /></el-icon>
        <template #title>Alert Subscription</template>
      </el-menu-item>

      <el-menu-item index="/report" @click="handleMenuClick('/report')">
        <el-icon><Warning /></el-icon>
        <template #title>Emergency Reporting</template>
      </el-menu-item>

      <el-menu-item 
        v-if="userRole === 'ADMIN' || userRole === 'TEACHER'"
        index="/report-review" 
        @click="handleMenuClick('/report-review')"
      >
        <el-icon><Check /></el-icon>
        <template #title>事件审核</template>
      </el-menu-item>

      <el-menu-item index="/guide" @click="handleMenuClick('/guide')">
        <el-icon><Reading /></el-icon>
        <template #title>Safety Guidelines</template>
      </el-menu-item>

      <el-menu-item 
        v-if="userRole === 'ADMIN' || userRole === 'TEACHER'"
        index="/forum-manage" 
        @click="handleMenuClick('/forum-manage')"
      >
        <el-icon><Setting /></el-icon>
        <template #title>论坛管理</template>
      </el-menu-item>
    </el-menu>

    <div class="sidebar-footer">
      <div class="online-service">
        <el-avatar size="small" src="https://img.yzcdn.cn/vant/cat.jpeg" />
        <div class="service-info">
          <div class="service-title">Contact Us</div>
          <div class="service-desc">8:00-22:00</div>
        </div>
        <el-button type="primary" size="small" icon="el-icon-service" circle class="service-btn" />
      </div>
      <el-button
        link
        :icon="isCollapse ? 'Expand' : 'Fold'"
        @click="toggleCollapse"
        class="collapse-btn"
      >
        {{ isCollapse ? 'Open' : 'Close' }}
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  HomeFilled,
  DataAnalysis,
  Warning,
  ChatLineRound,
  Share,
  Bell,
  Service,
  Fold,
  Expand,
  Document,
  Reading,
  Setting,
  Check
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const isCollapse = ref(false)
const userRole = ref('')

const activeMenu = computed(() => route.path)

const handleMenuClick = (path) => {
  router.push(path)
}

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

// 获取用户角色
onMounted(() => {
  try {
    const userInfo = JSON.parse(localStorage.getItem('user'))
    if (userInfo && userInfo.role) {
      userRole.value = userInfo.role
      console.log('侧边栏 - 当前用户角色:', userRole.value)
    }
  } catch (error) {
    console.error('获取用户角色失败:', error)
  }
})
</script>

<style lang="scss" scoped>
.sidebar {
  height: 100%;
  background: linear-gradient(180deg, #fafdff 0%, #eaf6ff 100%);
  border-radius: 18px;
  box-shadow: 2px 0 16px 0 #2699fb11, 0 2px 8px 0 #3a4a6b08;
  display: flex;
  flex-direction: column;
  position: relative;
  transition: width 0.3s;
  padding: 18px 0 0 0;

  .sidebar-menu {
    flex: 1;
    border: none;
    background: transparent;

    :deep(.el-menu-item) {
      height: 54px;
      line-height: 54px;
      margin: 6px 0;
      border-radius: 12px 0 0 12px;
      margin: 6px 12px;
      font-size: 17px;
      font-weight: 500;
      display: flex;
      align-items: center;
      gap: 16px;
      transition: background 0.2s, color 0.2s;

      .el-icon {
        font-size: 24px;
        color: #3a4a6b;
        transition: color 0.2s;
      }

      &:hover {
        background: linear-gradient(90deg, #e3f1ff 0%, #c6e6ff 100%);
        color: #2699fb;

        .el-icon {
          color: #2699fb;
        }
      }

      &.is-active {
        background: linear-gradient(90deg, #2699fb22 0%, #eaf6ff 100%);
        color: #2699fb;

        .el-icon {
          color: #2699fb;
        }

        font-weight: 700;
      }
    }
  }

  .sidebar-footer {
    padding: 18px 12px 12px 12px;
    border-top: 1px solid #e3f1ff;

    .online-service {
      display: flex;
      align-items: center;
      background: linear-gradient(90deg, #eaf6ff 0%, #fff 100%);
      border-radius: 12px;
      box-shadow: 0 2px 8px #2699fb11;
      padding: 10px 12px;
      margin-bottom: 12px;

      .service-info {
        flex: 1;
        margin-left: 10px;

        .service-title {
          font-size: 15px;
          font-weight: 600;
          color: #2699fb;
        }

        .service-desc {
          font-size: 12px;
          color: #3a4a6b99;
        }
      }

      .service-btn {
        background: #2699fb;
        color: #fff;
        box-shadow: 0 2px 8px #2699fb22;
        margin-left: 8px;
      }
    }

    .collapse-btn {
      width: 100%;
      color: #2699fb;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 5px;
      font-weight: 600;
      font-size: 15px;
      border-radius: 8px;

      &:hover {
        background: #eaf6ff;
      }
    }
  }
}
</style> 