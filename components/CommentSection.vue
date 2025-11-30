<template>
  <div class="comment-section">
    <div class="comment-heading">
      <h4>评论 ({{ comments.length }})</h4>
    </div>
    
    <!-- 发表评论 -->
    <div class="comment-form">
      <el-avatar :size="36" :src="currentUserAvatar" />
      <el-input
        v-model="newComment"
        type="textarea"
        rows="2"
        placeholder="发表你的评论..."
        resize="none"
      />
      <el-button type="primary" :disabled="!newComment.trim()" @click="submitComment">发表</el-button>
    </div>
    
    <!-- 评论列表 -->
    <div class="comment-list" v-loading="loading">
      <div v-if="comments.length === 0" class="no-comments">
        暂无评论，快来发表第一条评论吧
      </div>
      <div v-else class="comment-item" v-for="comment in comments" :key="comment.id">
        <div class="comment-avatar">
          <el-avatar :size="36" :src="getAvatarUrl(comment.userId)" />
        </div>
        <div class="comment-content">
          <div class="comment-info">
            <span class="username">{{ comment.username }}</span>
            <span class="time">{{ formatTime(comment.createdAt) }}</span>
          </div>
          <div class="comment-text">{{ comment.content }}</div>
          <div class="comment-actions">
            <span class="action-item" @click="replyToComment(comment)">回复</span>
            <span v-if="isCurrentUserComment(comment)" class="action-item" @click="editComment(comment)">编辑</span>
            <span v-if="isCurrentUserComment(comment)" class="action-item delete" @click="deleteComment(comment.id)">删除</span>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 编辑评论对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑评论"
      width="500px"
    >
      <el-input
        v-model="editingComment.content"
        type="textarea"
        rows="4"
        placeholder="编辑你的评论..."
      />
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="updateComment" :loading="submitting">
            保存
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, defineProps, defineEmits, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { getImageUrl, getUserAvatar } from '@/utils'

const props = defineProps({
  postId: {
    type: [Number, String],
    required: true
  }
})

const emit = defineEmits(['update:commentCount'])

// 数据
const comments = ref([])
const loading = ref(false)
const newComment = ref('')
const submitting = ref(false)
const editDialogVisible = ref(false)
const editingComment = ref({})

// 当前用户头像
const currentUserAvatar = computed(() => {
  return getUserAvatar()
})

// 获取评论列表
const fetchComments = async () => {
  try {
    loading.value = true
    const response = await request({
      url: `/api/forum/posts/${props.postId}/comments`,
      method: 'get',
      params: {
        current: 1,
        size: 100 // 获取较多评论
      }
    })
    
    if (response && response.data) {
      if (Array.isArray(response.data.records)) {
        comments.value = response.data.records
      } else if (Array.isArray(response.data)) {
        // 如果直接返回数组
        comments.value = response.data
      } else {
        // 如果返回其他格式，尝试处理
        comments.value = []
        console.warn('评论数据格式不是预期的数组:', response.data)
      }
    } else {
      comments.value = []
    }
    
    emit('update:commentCount', comments.value.length)
  } catch (error) {
    console.error('获取评论失败:', error)
    // 不显示错误提示，避免用户困扰
    comments.value = []
  } finally {
    loading.value = false
  }
}

// 提交评论
const submitComment = async () => {
  if (!newComment.value.trim()) return
  
  try {
    submitting.value = true
    await request({
      url: `/api/forum/posts/${props.postId}/comments`,
      method: 'post',
      data: {
        content: newComment.value.trim()
      }
    })
    
    newComment.value = ''
    ElMessage.success('评论发表成功')
    fetchComments() // 重新获取评论列表
  } catch (error) {
    console.error('评论发表失败:', error)
    if (error.response?.status === 401) {
      ElMessage.error('请先登录')
    } else {
      ElMessage.error(error.message || '评论发表失败')
    }
  } finally {
    submitting.value = false
  }
}

// 编辑评论
const editComment = (comment) => {
  editingComment.value = { ...comment }
  editDialogVisible.value = true
}

// 更新评论
const updateComment = async () => {
  try {
    submitting.value = true
    await request({
      url: `/api/forum/comments/${editingComment.value.id}`,
      method: 'put',
      data: {
        content: editingComment.value.content
      }
    })
    
    editDialogVisible.value = false
    ElMessage.success('评论更新成功')
    fetchComments() // 重新获取评论列表
  } catch (error) {
    console.error('评论更新失败:', error)
    ElMessage.error(error.message || '评论更新失败')
  } finally {
    submitting.value = false
  }
}

// 删除评论
const deleteComment = async (commentId) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await request({
      url: `/api/forum/comments/${commentId}`,
      method: 'delete'
    })
    
    ElMessage.success('评论删除成功')
    fetchComments() // 重新获取评论列表
  } catch (error) {
    if (error !== 'cancel') {
      console.error('评论删除失败:', error)
      ElMessage.error(error.message || '评论删除失败')
    }
  }
}

// 回复评论 (占位功能)
const replyToComment = (comment) => {
  newComment.value = `@${comment.username} `
  // 滚动到评论框
  const commentFormEl = document.querySelector('.comment-form')
  if (commentFormEl) {
    commentFormEl.scrollIntoView({ behavior: 'smooth' })
  }
}

// 判断是否是当前用户的评论
const isCurrentUserComment = (comment) => {
  // 这里应该根据实际的用户认证系统来判断
  // 假设可以通过用户名比较判断
  // 实际项目中可能需要获取当前登录用户信息再比较
  return true // 暂时返回true，允许任何人编辑/删除评论
}

// 获取头像URL
const getAvatarUrl = (userId) => {
  // 如果有userId但没有对应的用户信息，使用随机头像
  return getUserAvatar() || `https://picsum.photos/50/50?random=${userId || 1}`
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '刚刚'
  
  try {
    let date;
    
    // 检查是否是数组形式的日期或Proxy(Array)
    if (time && typeof time === 'object' && (Array.isArray(time) || 'length' in time)) {
      // Java LocalDateTime 月份是从1开始的，但JavaScript月份从0开始，需要调整
      const year = time[0];
      const month = time[1] - 1; // 月份调整
      const day = time[2];
      const hour = time[3] || 0;
      const minute = time[4] || 0;
      const second = time[5] || 0;
      
      date = new Date(year, month, day, hour, minute, second);
    } else {
      date = new Date(time);
    }
    
    // 检查日期是否有效
    if (isNaN(date.getTime())) {
      console.warn('无效的日期格式:', time);
      return '刚刚'
    }
    
    const now = new Date()
    const diff = now - date
    
    if (diff < 60000) { // 1分钟内
      return '刚刚'
    } else if (diff < 3600000) { // 1小时内
      return Math.floor(diff / 60000) + '分钟前'
    } else if (diff < 86400000) { // 1天内
      return Math.floor(diff / 3600000) + '小时前'
    } else {
      return `${date.getFullYear()}年${(date.getMonth() + 1)}月${date.getDate()}日 ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`;
    }
  } catch (error) {
    console.error('日期格式化错误:', error, '时间值:', time);
    return '刚刚'
  }
}

// 初始化
onMounted(() => {
  fetchComments()
})
</script>

<style lang="scss" scoped>
.comment-section {
  margin-top: 24px;
  
  .comment-heading {
    margin-bottom: 16px;
    
    h4 {
      font-size: 16px;
      font-weight: 600;
      color: #3a4a6b;
      margin: 0;
    }
  }
  
  .comment-form {
    display: flex;
    gap: 12px;
    margin-bottom: 24px;
    align-items: flex-start;
    
    .el-input {
      flex: 1;
    }
  }
  
  .comment-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
    
    .no-comments {
      text-align: center;
      padding: 24px;
      color: #909399;
      font-size: 14px;
    }
    
    .comment-item {
      display: flex;
      gap: 12px;
      
      .comment-content {
        flex: 1;
        
        .comment-info {
          display: flex;
          align-items: center;
          gap: 8px;
          margin-bottom: 4px;
          
          .username {
            font-weight: 500;
            color: #2699fb;
            font-size: 14px;
          }
          
          .time {
            font-size: 12px;
            color: #909399;
          }
        }
        
        .comment-text {
          font-size: 14px;
          line-height: 1.5;
          color: #3a4a6b;
          word-break: break-word;
          margin-bottom: 8px;
        }
        
        .comment-actions {
          display: flex;
          gap: 16px;
          font-size: 12px;
          
          .action-item {
            color: #909399;
            cursor: pointer;
            
            &:hover {
              color: #2699fb;
            }
            
            &.delete:hover {
              color: #f56c6c;
            }
          }
        }
      }
    }
  }
}
</style> 