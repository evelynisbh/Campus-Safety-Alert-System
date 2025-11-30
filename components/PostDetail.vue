<template>
  <div class="post-detail">
    <div v-if="loading" class="loading-container">
      <el-skeleton animated :rows="10" />
    </div>
    
    <div v-else-if="error" class="error-container">
      <el-empty description="加载帖子失败">
        <el-button @click="fetchPost">重试</el-button>
      </el-empty>
    </div>
    
    <div v-else class="post-content">
      <!-- 帖子头部 -->
      <div class="post-header">
        <h2>{{ post.title }}</h2>
        <div class="post-meta">
          <el-avatar :size="40" :src="getAvatarUrl(post.authorName)" />
          <div class="author-info">
            <span class="author-name">{{ post.authorName }}</span>
            <span class="post-time">{{ formatTime(post.createdAt) }}</span>
          </div>
          <el-tag size="small" effect="plain">{{ getCategoryText(post.category) }}</el-tag>
        </div>
      </div>
      
      <!-- 帖子内容 -->
      <div class="post-body">
        <p>{{ post.content }}</p>
      </div>
      
      <!-- 帖子底部 -->
      <div class="post-footer">
        <div class="post-stats">
          <span><el-icon><View /></el-icon> {{ post.viewCount }} 浏览</span>
          <span><el-icon><ChatDotRound /></el-icon> {{ post.commentCount }} 评论</span>
          <span class="like-btn" @click="likePost">
            <el-icon><Star /></el-icon> {{ post.likeCount }} 点赞
          </span>
        </div>
      </div>
      
      <!-- 分割线 -->
      <el-divider />
      
      <!-- 评论区 -->
      <CommentSection 
        :post-id="post.id" 
        @update:comment-count="handleCommentCountUpdate" 
      />
    </div>
    
    <!-- 回到列表按钮 -->
    <div class="back-button">
      <el-button @click="$emit('back')">返回列表</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, defineProps, defineEmits, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { View, ChatDotRound, Star } from '@element-plus/icons-vue'
import CommentSection from './CommentSection.vue'
import request from '@/utils/request'
import { getImageUrl, getUserAvatar } from '@/utils'

const props = defineProps({
  postId: {
    type: [Number, String],
    required: true
  }
})

const emit = defineEmits(['back', 'update:post'])

// 数据
const post = ref({})
const loading = ref(false)
const error = ref(false)

// 获取帖子详情
const fetchPost = async () => {
  loading.value = true
  error.value = false
  
  try {
    const response = await request({
      url: `/api/forum/posts/${props.postId}`,
      method: 'get'
    })
    
    post.value = response.data
    emit('update:post', post.value)
  } catch (err) {
    console.error('获取帖子详情失败:', err)
    error.value = true
    ElMessage.error('获取帖子详情失败')
  } finally {
    loading.value = false
  }
}

// 点赞帖子
const likePost = async () => {
  try {
    await request({
      url: `/api/forum/posts/${props.postId}/like`,
      method: 'post'
    })
    
    post.value.likeCount++
    ElMessage.success('点赞成功')
  } catch (err) {
    console.error('点赞失败:', err)
    ElMessage.error('点赞失败')
  }
}

// 更新评论数
const handleCommentCountUpdate = (count) => {
  post.value.commentCount = count
}

// 获取头像URL
const getAvatarUrl = (authorName) => {
  let userData = null;
  try {
    userData = JSON.parse(localStorage.getItem('user'));
  } catch (e) {
    console.error('解析用户数据失败', e);
  }
  // 名字匹配则用本地头像
  if (userData && userData.username === authorName && userData.avatar) {
    return getImageUrl(userData.avatar);
  }
  // 否则用随机头像
  return `https://picsum.photos/50/50?random=${authorName}`;
}

// 获取分类文本
const getCategoryText = (category) => {
  switch (category) {
    case 'security':
      return '安全知识'
    case 'case':
      return '案例分析'
    case 'discussion':
      return '安全讨论'
    default:
      return '其他'
  }
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  
  if (diff < 60000) { // 1分钟内
    return '刚刚'
  } else if (diff < 3600000) { // 1小时内
    return Math.floor(diff / 60000) + '分钟前'
  } else if (diff < 86400000) { // 1天内
    return Math.floor(diff / 3600000) + '小时前'
  } else {
    return date.toLocaleDateString()
  }
}

// 初始化
onMounted(() => {
  fetchPost()
})
</script>

<style lang="scss" scoped>
.post-detail {
  position: relative;
  
  .loading-container, .error-container {
    padding: 24px;
  }
  
  .post-content {
    padding: 24px 0;
    
    .post-header {
      margin-bottom: 24px;
      
      h2 {
        margin: 0 0 16px 0;
        font-size: 24px;
        color: #2c3e50;
        line-height: 1.4;
      }
      
      .post-meta {
        display: flex;
        align-items: center;
        gap: 12px;
        
        .author-info {
          display: flex;
          flex-direction: column;
          
          .author-name {
            font-weight: 500;
            color: #2699fb;
          }
          
          .post-time {
            font-size: 12px;
            color: #909399;
          }
        }
      }
    }
    
    .post-body {
      margin-bottom: 24px;
      font-size: 16px;
      line-height: 1.8;
      color: #3a4a6b;
      
      p {
        margin: 0;
        white-space: pre-line;
      }
    }
    
    .post-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .post-stats {
        display: flex;
        gap: 24px;
        color: #3a4a6b99;
        
        span {
          display: flex;
          align-items: center;
          gap: 6px;
        }
        
        .like-btn {
          cursor: pointer;
          transition: all 0.3s ease;
          
          &:hover {
            color: #f56c6c;
          }
        }
      }
    }
  }
  
  .back-button {
    margin-top: 32px;
  }
}
</style> 