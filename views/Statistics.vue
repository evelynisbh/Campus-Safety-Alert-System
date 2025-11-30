<template>
  <div class="page-container">
    <Sidebar />
    <div class="forum-view">
      <div class="forum-container">
        <!-- 左侧分类列表 -->
        <div class="forum-sidebar">
          <div class="category-list">
            <div 
              class="category-item" 
              :class="{ active: currentCategory === 'all' }"
              @click="changeCategory('all')"
            >
              <el-icon><ChatDotRound /></el-icon>
              <span>全部话题</span>
            </div>
            <!-- 动态渲染分类列表 -->
            <div 
              v-for="category in categories"
              :key="category.value"
              class="category-item"
              :class="{ active: currentCategory === category.value }"
              @click="changeCategory(category.value)"
            >
              <el-icon>
                <component :is="getCategoryIcon(category.value)" />
              </el-icon>
              <span>{{ category.name }}</span>
            </div>
          </div>
        </div>

        <!-- 右侧内容区域 -->
        <div class="forum-content">
          <!-- 帖子列表视图 -->
          <div v-if="!selectedPostId" class="post-list-view">
            <div class="content-header">
              <div class="search-box">
                <el-input
                  v-model="searchQuery"
                  placeholder="搜索帖子..."
                  prefix-icon="Search"
                  clearable
                  @input="fetchPosts"
                />
              </div>
              <el-button type="primary" @click="showNewPostDialog">
                <el-icon><Plus /></el-icon>
                发布新帖
              </el-button>
            </div>

            <div class="post-list" v-loading="loading">
              <div v-for="post in posts" :key="post.id" class="post-item" @click="showPostDetail(post.id)">
                <div class="post-avatar">
                  <el-avatar :size="40" :src="getImageUrl(post.author.avatar)" />
                </div>
                <div class="post-content">
                  <div class="post-header">
                    <h3>{{ post.title }}</h3>
                    <div class="post-meta">
                      <span class="author">{{ post.author.name }}</span>
                      <span class="time">{{ post.time }}</span>
                      <span class="category">{{ post.category }}</span>
                    </div>
                  </div>
                  <p class="post-text">{{ post.content }}</p>
                  <div class="post-footer">
                    <div class="post-stats">
                      <span><el-icon><View /></el-icon> {{ post.views }}</span>
                      <span><el-icon><ChatDotRound /></el-icon> {{ post.comments }}</span>
                      <span class="like-btn" @click.stop="likePost(post.id)">
                        <el-icon><Star /></el-icon> {{ post.likes }}
                      </span>
                      <span v-if="isOwnPost(post)" class="delete-btn" @click.stop="deletePost(post.id)">
                        <el-icon><Delete /></el-icon> 删除
                      </span>
                    </div>
                    <div class="post-tags">
                      <el-tag v-for="tag in post.tags" :key="tag" size="small" effect="plain">
                        {{ tag }}
                      </el-tag>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 帖子详情视图 -->
          <div v-else class="post-detail-view">
            <PostDetail 
              :post-id="selectedPostId" 
              @back="backToList"
              @update:post="handlePostUpdate"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- 发布新帖对话框 -->
    <NewPostDialog
      v-model:visible="newPostDialogVisible"
      @success="handlePostSuccess"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ChatDotRound,
  School,
  Calendar,
  Star,
  Plus,
  View,
  Search,
  Document,
  Delete
} from '@element-plus/icons-vue'
import Sidebar from '@/components/Sidebar.vue'
import NewPostDialog from '@/components/NewPostDialog.vue'
import PostDetail from '@/components/PostDetail.vue'
import request from '@/utils/request'
import { getImageUrl } from '@/utils'

const searchQuery = ref('')
const posts = ref([])
const loading = ref(false)
const currentCategory = ref('all')
const selectedPostId = ref(null)

// 发布新帖相关
const newPostDialogVisible = ref(false)

// 分类数据
const categories = ref([
  { id: 1, name: '安全知识', value: 'security' },
  { id: 2, name: '案例分析', value: 'case' },
  { id: 3, name: '安全讨论', value: 'discussion' }
])

// 在script部分添加currentUser相关逻辑
const currentUser = ref(null)

// 获取当前用户信息
const fetchCurrentUser = async () => {
  try {
    const response = await request({
      url: '/api/users/current',
      method: 'get'
    })
    
    if (response && response.code === 200 && response.data) {
      currentUser.value = response.data
      console.log('当前用户信息:', currentUser.value)
    }
  } catch (error) {
    console.error('获取当前用户信息失败:', error)
  }
}

// 从localStorage加载分类数据
const loadCategories = () => {
  const storedCategories = localStorage.getItem('forumCategories')
  if (storedCategories) {
    try {
      categories.value = JSON.parse(storedCategories)
      console.log('从本地存储加载分类数据:', categories.value)
    } catch (error) {
      console.error('解析本地存储分类数据失败:', error)
    }
  }
}

// 为分类获取适当的图标
const getCategoryIcon = (category) => {
  const iconMap = {
    'security': School,
    'case': Calendar,
    'discussion': Star
  }
  return iconMap[category] || Document
}

// 获取帖子列表
const fetchPosts = async () => {
  try {
    loading.value = true
    const response = await request({
      url: '/api/forum/posts',
      method: 'get',
      params: {
        current: 1,
        size: 20,
        category: currentCategory.value === 'all' ? undefined : currentCategory.value,
        search: searchQuery.value || undefined
      }
    })
    
    // 从localStorage中获取当前用户数据
    let userData = null;
    try {
      userData = JSON.parse(localStorage.getItem('user'));
    } catch (e) {
      console.error('解析用户数据失败', e);
    }
    
    posts.value = response.data.records.map(post => {
      // 处理头像URL
      let avatarUrl;
      
      // 如果帖子作者名称与当前登录用户名称匹配，使用localStorage中的头像
      if (userData && userData.username === post.authorName && userData.avatar) {
        avatarUrl = getImageUrl(userData.avatar);
      } else {
        // 否则使用随机头像
        avatarUrl = `https://picsum.photos/50/50?random=${post.authorId || post.id}`;
      }
      
      return {
        id: post.id,
        title: post.title,
        content: post.content,
        author: {
          name: post.authorName,
          avatar: avatarUrl
        },
        time: formatTime(post.createdAt),
        category: getCategoryText(post.category),
        views: post.viewCount,
        comments: post.commentCount,
        likes: post.likeCount,
        tags: [getCategoryText(post.category)],
        authorId: post.authorId
      }
    })
  } catch (error) {
    console.error('获取帖子列表失败:', error)
    ElMessage.error('获取帖子列表失败')
  } finally {
    loading.value = false
  }
}

// 格式化时间
const formatTime = (time) => {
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

// 获取分类文本
const getCategoryText = (category) => {
  const foundCategory = categories.value.find(c => c.value === category)
  return foundCategory ? foundCategory.name : '其他'
}

// 切换分类
const changeCategory = (category) => {
  currentCategory.value = category
  fetchPosts()
}

// 发布新帖
const showNewPostDialog = () => {
  newPostDialogVisible.value = true
}

const handlePostSuccess = () => {
  fetchPosts()
}

// 点赞帖子
const likePost = async (postId) => {
  try {
    await request({
      url: `/api/forum/posts/${postId}/like`,
      method: 'post'
    })
    const post = posts.value.find(p => p.id === postId)
    if (post) {
      post.likes++
    }
    ElMessage.success('点赞成功')
  } catch (error) {
    console.error('点赞失败:', error)
    ElMessage.error('点赞失败')
  }
}

// 显示帖子详情
const showPostDetail = (postId) => {
  selectedPostId.value = postId
  // 滚动到顶部
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

// 返回帖子列表
const backToList = () => {
  selectedPostId.value = null
}

// 处理帖子更新
const handlePostUpdate = (updatedPost) => {
  // 更新列表中的帖子数据
  const postIndex = posts.value.findIndex(p => p.id === updatedPost.id)
  if (postIndex !== -1) {
    posts.value[postIndex] = {
      ...posts.value[postIndex],
      title: updatedPost.title,
      content: updatedPost.content,
      comments: updatedPost.commentCount,
      likes: updatedPost.likeCount,
      views: updatedPost.viewCount
    }
  }
}

// 删除帖子
const deletePost = async (postId) => {
  try {
    ElMessageBox.confirm('确定要删除这篇帖子吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(async () => {
      const response = await request({
        url: `/api/forum/posts/${postId}`,
        method: 'delete'
      })
      
      if (response && response.code === 200) {
        ElMessage.success('删除成功')
        // 删除成功后重新获取帖子列表
        fetchPosts()
      } else {
        throw new Error(response.message || '删除失败')
      }
    }).catch(() => {
      // 用户取消删除操作
    })
  } catch (error) {
    console.error('删除帖子失败:', error)
    ElMessage.error(error.message || '删除帖子失败')
  }
}

// 判断是否是自己发的帖子
const isOwnPost = (post) => {
  return currentUser.value && post.author.name === currentUser.value.username
}

// 初始化
onMounted(() => {
  fetchCurrentUser()
  loadCategories()
  fetchPosts()
})
</script>

<style lang="scss" scoped>
.page-container {
  display: flex;
  height: 100vh;
  width: 100vw;
  overflow: hidden;

  .forum-view {
    flex: 1;
    padding: 24px;
    height: 100%;
    background: linear-gradient(135deg, #eaf6ff 0%, #f5faff 100%);
    overflow-y: auto;

    .forum-container {
      height: 100%;
      display: flex;
      gap: 24px;
      background: #fff;
      border-radius: 16px;
      box-shadow: 0 4px 24px 0 #2699fb11, 0 2px 8px 0 #3a4a6b08;
      overflow: hidden;

      .forum-sidebar {
        width: 200px;
        border-right: 1px solid #e3f1ff;
        padding: 20px 0;
        background: linear-gradient(90deg, #fafdff 0%, #fff 100%);

        .category-list {
          .category-item {
            display: flex;
            align-items: center;
            gap: 12px;
            padding: 12px 20px;
            cursor: pointer;
            transition: all 0.3s ease;
            color: #3a4a6b;

            &:hover {
              background: #eaf6ff;
              color: #2699fb;
            }

            &.active {
              background: #eaf6ff;
              color: #2699fb;
              font-weight: 600;
            }

            .el-icon {
              font-size: 20px;
            }
          }
        }
      }

      .forum-content {
        flex: 1;
        padding: 24px;
        display: flex;
        flex-direction: column;
        overflow-y: auto;

        .content-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          gap: 16px;
          margin-bottom: 24px;

          .search-box {
            flex: 1;
            max-width: 400px;
          }
        }

        .post-list {
          display: flex;
          flex-direction: column;
          gap: 16px;

          .post-item {
            display: flex;
            gap: 16px;
            padding: 20px;
            border-radius: 12px;
            background: #fff;
            border: 1px solid #e3f1ff;
            transition: all 0.3s ease;
            cursor: pointer;

            &:hover {
              transform: translateY(-2px);
              box-shadow: 0 4px 16px 0 #2699fb11;
            }

            .post-content {
              flex: 1;
              min-width: 0;

              .post-header {
                margin-bottom: 12px;

                h3 {
                  margin: 0 0 8px 0;
                  font-size: 18px;
                  color: #3a4a6b;
                  font-weight: 600;
                }

                .post-meta {
                  display: flex;
                  align-items: center;
                  gap: 12px;
                  font-size: 14px;
                  color: #3a4a6b99;

                  .author {
                    font-weight: 500;
                  }

                  .category {
                    color: #2699fb;
                  }
                }
              }

              .post-text {
                margin: 0 0 16px 0;
                font-size: 15px;
                color: #3a4a6b;
                line-height: 1.6;
                display: -webkit-box;
                -webkit-line-clamp: 3;
                -webkit-box-orient: vertical;
                overflow: hidden;
                text-overflow: ellipsis;
              }

              .post-footer {
                display: flex;
                justify-content: space-between;
                align-items: center;

                .post-stats {
                  display: flex;
                  gap: 16px;
                  color: #3a4a6b99;
                  font-size: 14px;

                  span {
                    display: flex;
                    align-items: center;
                    gap: 4px;
                  }
                }

                .post-tags {
                  display: flex;
                  gap: 8px;
                }
              }
            }
          }
        }
        
        .post-detail-view {
          flex: 1;
        }
      }
    }
  }
}

.like-btn {
  cursor: pointer;
  transition: color 0.3s ease;
  
  &:hover {
    color: #f56c6c;
  }
}

.delete-btn {
  cursor: pointer;
  color: #f56c6c;
  transition: opacity 0.3s ease;
  
  &:hover {
    opacity: 0.8;
  }
}
</style> 