<template>
  <div class="page-container">
    <Sidebar />
    <div class="forum-manage-view">
      <div class="content-header">
        <h2>论坛管理</h2>
        <el-button type="primary" @click="handleAddCategory">
          <el-icon><Plus /></el-icon>添加分类
        </el-button>
      </div>

      <el-tabs v-model="activeTab" class="manage-tabs">
        <el-tab-pane label="帖子管理" name="posts">
          <div class="search-bar">
            <el-input
              v-model="searchQuery"
              placeholder="搜索帖子标题..."
              class="search-input"
              clearable
              @input="fetchPosts"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-select v-model="selectedCategory" placeholder="选择分类" clearable @change="fetchPosts">
              <el-option
                v-for="option in categoryOptions"
                :key="option.value"
                :label="option.label"
                :value="option.value"
              />
            </el-select>
          </div>

          <el-table :data="posts" style="width: 100%" v-loading="loading">
            <el-table-column prop="title" label="标题" min-width="200" />
            <el-table-column prop="category" label="分类" width="120" />
            <el-table-column prop="author" label="作者" width="120" />
            <el-table-column prop="createTime" label="发布时间" width="180" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag type="success">已发布</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button-group>
                  <el-button type="primary" link @click="handleViewPost(row)">
                    <el-icon><View /></el-icon>查看
                  </el-button>
                  <el-button type="danger" link @click="handleDeletePost(row)">
                    <el-icon><Delete /></el-icon>删除
                  </el-button>
                </el-button-group>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :total="total"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </el-tab-pane>

        <el-tab-pane label="用户管理" name="users">
          <div class="search-bar">
            <el-input
              v-model="userSearchQuery"
              placeholder="搜索用户名或邮箱..."
              class="search-input"
              clearable
              @input="fetchUsers"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-select v-model="userStatus" placeholder="用户状态" clearable @change="fetchUsers">
              <el-option label="正常" value="normal" />
              <el-option label="已禁用" value="disabled" />
            </el-select>
          </div>

          <el-table :data="filteredUsers" style="width: 100%" v-loading="userLoading">
            <el-table-column prop="username" label="用户名" width="150" />
            <el-table-column prop="email" label="邮箱" min-width="200" />
            <el-table-column prop="role" label="角色" width="120">
              <template #default="{ row }">
                <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'">
                  {{ getRoleText(row.role) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.enabled ? 'success' : 'danger'">
                  {{ row.enabled ? '正常' : '已禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button-group>
                  <el-button type="primary" link @click="handleEditUser(row)">
                    <el-icon><Edit /></el-icon>编辑
                  </el-button>
                  <el-button
                    :type="row.enabled ? 'danger' : 'success'"
                    link
                    @click="handleToggleUserStatus(row)"
                  >
                    <el-icon><Switch /></el-icon>
                    {{ row.enabled ? '禁用' : '启用' }}
                  </el-button>
                </el-button-group>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination">
            <el-pagination
              v-model:current-page="userCurrentPage"
              v-model:page-size="userPageSize"
              :total="userTotal"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next"
              @size-change="handleUserSizeChange"
              @current-change="handleUserCurrentChange"
            />
          </div>
        </el-tab-pane>

        <el-tab-pane label="分类管理" name="categories">
          <div class="category-header">
            <el-button type="primary" @click="handleAddCategory">
              <el-icon><Plus /></el-icon>添加分类
            </el-button>
          </div>

          <el-table :data="categories" style="width: 100%" v-loading="loading">
            <el-table-column prop="name" label="分类名称" min-width="200" />
            <el-table-column prop="value" label="分类标识" width="150" />
            <el-table-column prop="postCount" label="帖子数量" width="120" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button-group>
                  <el-button type="primary" link @click="handleEditCategory(row)">
                    <el-icon><Edit /></el-icon>编辑
                  </el-button>
                  <el-button
                    type="danger"
                    link
                    @click="handleDeleteCategory(row)"
                    :disabled="row.postCount > 0"
                  >
                    <el-icon><Delete /></el-icon>删除
                  </el-button>
                </el-button-group>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>

      <!-- 分类编辑对话框 -->
      <el-dialog
        v-model="categoryDialogVisible"
        :title="editingCategory ? '编辑分类' : '添加分类'"
        width="500px"
      >
        <el-form
          ref="categoryFormRef"
          :model="categoryForm"
          :rules="categoryRules"
          label-width="80px"
        >
          <el-form-item label="分类名称" prop="name">
            <el-input v-model="categoryForm.name" placeholder="请输入分类名称" />
          </el-form-item>
          <el-form-item label="分类标识" prop="value">
            <el-input v-model="categoryForm.value" placeholder="请输入分类标识" />
          </el-form-item>
        </el-form>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="categoryDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="handleSaveCategory">确定</el-button>
          </span>
        </template>
      </el-dialog>

      <!-- 用户编辑对话框 -->
      <el-dialog
        v-model="userDialogVisible"
        title="编辑用户"
        width="500px"
      >
        <el-form
          ref="userFormRef"
          :model="userForm"
          :rules="userRules"
          label-width="80px"
        >
          <el-form-item label="用户名" prop="username">
            <el-input v-model="userForm.username" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="userForm.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item label="角色" prop="role" v-if="isAdmin">
            <el-select v-model="userForm.role" placeholder="请选择角色">
              <el-option label="管理员" value="ADMIN" />
              <el-option label="教师" value="TEACHER" />
              <el-option label="学生" value="USER" />
            </el-select>
          </el-form-item>
          <el-form-item label="角色" v-else>
            <el-tag :type="getRoleTagType(userForm.role)">{{ getRoleText(userForm.role) }}</el-tag>
          </el-form-item>
        </el-form>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="userDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="handleSaveUser">确定</el-button>
          </span>
        </template>
      </el-dialog>

      <!-- 帖子详情对话框 -->
      <el-dialog
        v-model="postDetailVisible"
        title="帖子详情"
        width="800px"
      >
        <div v-if="currentPost" class="post-detail">
          <div class="post-header">
            <h2>{{ currentPost.title }}</h2>
            <div class="post-meta">
              <span class="author">作者：{{ currentPost.authorName }}</span>
              <span class="time">发布时间：{{ formatTime(currentPost.createdAt) }}</span>
              <span class="category">分类：{{ getCategoryText(currentPost.category) }}</span>
            </div>
          </div>
          <div class="post-content">
            {{ currentPost.content }}
          </div>
          <div class="post-stats">
            <span><el-icon><View /></el-icon> {{ currentPost.viewCount || 0 }} 浏览</span>
            <span><el-icon><ChatDotRound /></el-icon> {{ currentPost.commentCount || 0 }} 评论</span>
            <span><el-icon><Star /></el-icon> {{ currentPost.likeCount || 0 }} 点赞</span>
          </div>
        </div>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Search,
  View,
  Delete,
  Hide,
  RefreshRight,
  Edit,
  Switch,
  ChatDotRound,
  Star
} from '@element-plus/icons-vue'
import Sidebar from '@/components/Sidebar.vue'
import request from '@/utils/request'

// 状态变量
const activeTab = ref('posts')
const loading = ref(false)
const searchQuery = ref('')
const selectedCategory = ref('')
const userSearchQuery = ref('')
const userStatus = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const userCurrentPage = ref(1)
const userPageSize = ref(10)
const userTotal = ref(0)
const userLoading = ref(false)

// 对话框状态
const categoryDialogVisible = ref(false)
const userDialogVisible = ref(false)
const postDetailVisible = ref(false)
const editingCategory = ref(null)
const editingUser = ref(null)
const currentPost = ref(null)

// 表单数据
const categoryForm = ref({
  name: '',
  value: ''
})

const userForm = ref({
  username: '',
  email: '',
  role: 'user'
})

// 表单验证规则
const categoryRules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  value: [
    { required: true, message: '请输入分类标识', trigger: 'blur' },
    { pattern: /^[a-z_]+$/, message: '只能包含小写字母和下划线', trigger: 'blur' }
  ]
}

const userRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ]
}

// 分类管理相关
const categories = ref([
  { id: 1, name: '安全知识', value: 'security', postCount: 0 },
  { id: 2, name: '案例分析', value: 'case', postCount: 0 },
  { id: 3, name: '安全讨论', value: 'discussion', postCount: 0 }
])

const posts = ref([])

const users = ref([])

// 计算属性
const filteredPosts = computed(() => {
  return posts.value.filter(post => {
    const matchQuery = post.title.toLowerCase().includes(searchQuery.value.toLowerCase())
    const matchCategory = !selectedCategory.value || post.category === selectedCategory.value
    return matchQuery && matchCategory
  })
})

const filteredUsers = computed(() => {
  return users.value.filter(user => {
    const matchQuery = user.username?.toLowerCase().includes(userSearchQuery.value.toLowerCase()) ||
                      user.email?.toLowerCase().includes(userSearchQuery.value.toLowerCase()) ||
                      user.realName?.toLowerCase().includes(userSearchQuery.value.toLowerCase())
    const matchStatus = !userStatus.value || (userStatus.value === 'normal' ? user.enabled : !user.enabled)
    return matchQuery && matchStatus
  })
})

// 方法
const getStatusType = (status) => {
  return 'success'
}

const getStatusText = (status) => {
  return '已发布'
}

const handleAddCategory = () => {
  editingCategory.value = null
  categoryForm.value = { name: '', value: '' }
  categoryDialogVisible.value = true
}

const handleEditCategory = (category) => {
  editingCategory.value = category
  categoryForm.value = { name: category.name, value: category.value }
  categoryDialogVisible.value = true
}

const handleSaveCategory = () => {
  if (editingCategory.value) {
    // 编辑现有分类
    const index = categories.value.findIndex(c => c.id === editingCategory.value.id)
    if (index !== -1) {
      categories.value[index] = {
        ...categories.value[index],
        name: categoryForm.value.name,
        value: categoryForm.value.value
      }
    }
  } else {
    // 添加新分类
    const newCategory = {
      id: Date.now(), // 使用时间戳作为临时ID
      name: categoryForm.value.name,
      value: categoryForm.value.value,
      postCount: 0
    }
    categories.value.push(newCategory)
  }
  // 保存到本地存储
  saveCategoriesToStorage()
  categoryDialogVisible.value = false
  ElMessage.success(editingCategory.value ? '分类更新成功' : '分类添加成功')
}

const handleDeleteCategory = (category) => {
  if (category.postCount > 0) {
    ElMessage.warning('该分类下还有帖子，无法删除')
    return
  }
  ElMessageBox.confirm('确定要删除该分类吗？', '提示', {
    type: 'warning'
  }).then(() => {
    const index = categories.value.findIndex(c => c.id === category.id)
    if (index !== -1) {
      categories.value.splice(index, 1)
      // 保存到本地存储
      saveCategoriesToStorage()
      ElMessage.success('分类删除成功')
    }
  })
}

const handleViewPost = async (post) => {
  try {
    loading.value = true
    const response = await request({
      url: `/api/forum/posts/${post.id}`,
      method: 'get'
    })
    if (response.code === 200 && response.data) {
      currentPost.value = {
        id: response.data.id,
        title: response.data.title,
        content: response.data.content,
        authorName: response.data.authorName,
        createdAt: response.data.createdAt,
        category: response.data.category,
        viewCount: response.data.viewCount,
        commentCount: response.data.commentCount,
        likeCount: response.data.likeCount
      }
      postDetailVisible.value = true
    } else {
      throw new Error(response.message || '获取帖子详情失败')
    }
  } catch (error) {
    console.error('获取帖子详情失败:', error)
    ElMessage.error(error.message || '获取帖子详情失败')
  } finally {
    loading.value = false
  }
}

const handleDeletePost = (post) => {
  ElMessageBox.confirm('确定要删除该帖子吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await request({
        url: `/api/forum/posts/${post.id}`,
        method: 'delete'
      })
      ElMessage.success('帖子删除成功')
      fetchPosts()
    } catch (error) {
      console.error('删除帖子失败:', error)
      ElMessage.error('删除帖子失败')
    }
  })
}

const handleHidePost = (post) => {
  ElMessageBox.confirm('确定要隐藏该帖子吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await request({
        url: `/api/forum/posts/${post.id}/status`,
        method: 'patch',
        params: { status: 'hidden' }
      })
      ElMessage.success('帖子隐藏成功')
      fetchPosts()
    } catch (error) {
      console.error('隐藏帖子失败:', error)
      ElMessage.error('隐藏帖子失败')
    }
  })
}

const handleRestorePost = (post) => {
  ElMessageBox.confirm('确定要恢复该帖子吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await request({
        url: `/api/forum/posts/${post.id}/status`,
        method: 'patch',
        params: { status: 'normal' }
      })
      ElMessage.success('帖子恢复成功')
      fetchPosts()
    } catch (error) {
      console.error('恢复帖子失败:', error)
      ElMessage.error('恢复帖子失败')
    }
  })
}

const handleEditUser = (user) => {
  editingUser.value = user
  userForm.value = {
    username: user.username,
    email: user.email,
    role: user.role
  }
  userDialogVisible.value = true
}

const handleSaveUser = async () => {
  try {
    const response = await request({
      url: '/api/users',
      method: 'put',
      data: {
        id: editingUser.value.id,
        username: userForm.value.username,
        email: userForm.value.email,
        role: userForm.value.role
      }
    })
    
    if (response && response.code === 200) {
      ElMessage.success('用户信息更新成功')
      fetchUsers() // 重新获取用户列表
      userDialogVisible.value = false
    } else {
      throw new Error(response.message || '更新用户失败')
    }
  } catch (error) {
    console.error('更新用户失败:', error)
    ElMessage.error(error.message || '更新用户失败')
  }
}

const handleToggleUserStatus = (user) => {
  const action = user.enabled ? '禁用' : '启用'
  ElMessageBox.confirm(`确定要${action}该用户吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      const response = await request({
        url: `/api/users/${user.id}/status`,
        method: 'put',
        params: { enabled: !user.enabled }
      })
      
      if (response && response.code === 200) {
        ElMessage.success(`用户${action}成功`)
        fetchUsers() // 重新获取用户列表
      } else {
        throw new Error(response.message || `${action}用户失败`)
      }
    } catch (error) {
      console.error(`${action}用户失败:`, error)
      ElMessage.error(error.message || `${action}用户失败`)
    }
  }).catch(() => {})
}

const handleSizeChange = (val) => {
  pageSize.value = val
  fetchPosts()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchPosts()
}

const handleUserSizeChange = (val) => {
  userPageSize.value = val
  fetchUsers()
}

const handleUserCurrentChange = (val) => {
  userCurrentPage.value = val
  fetchUsers()
}

// 获取帖子列表
const fetchPosts = async () => {
  try {
    loading.value = true
    const response = await request({
      url: '/api/forum/posts',
      method: 'get',
      params: {
        current: currentPage.value,
        size: pageSize.value,
        category: selectedCategory.value || undefined,
        search: searchQuery.value || undefined
      }
    })
    if (response.code === 200 && response.data) {
      posts.value = response.data.records.map(post => ({
        id: post.id,
        title: post.title,
        category: getCategoryText(post.category),
        author: post.authorName,
        createTime: formatTime(post.createdAt),
        status: post.status
      }))
      total.value = response.data.total
      
      // 更新分类帖子数量
      updateCategoryPostCount()
    } else {
      throw new Error(response.message || '获取帖子列表失败')
    }
  } catch (error) {
    console.error('获取帖子列表失败:', error)
    ElMessage.error(error.message || '获取帖子列表失败')
  } finally {
    loading.value = false
  }
}

// 获取用户列表
const fetchUsers = async () => {
  try {
    userLoading.value = true
    const response = await request({
      url: '/api/users/list',
      method: 'get',
      params: {
        current: userCurrentPage.value,
        size: userPageSize.value,
        username: userSearchQuery.value || undefined,
        enabled: userStatus.value === 'normal' ? true : 
                userStatus.value === 'disabled' ? false : undefined
      }
    })
    
    if (response && response.code === 200 && response.data) {
      users.value = response.data.records
      userTotal.value = response.data.total
    } else {
      throw new Error(response.message || '获取用户列表失败')
    }
  } catch (error) {
    console.error('获取用户列表失败:', error)
    ElMessage.error(error.message || '获取用户列表失败')
  } finally {
    userLoading.value = false
  }
}

// 格式化时间
const formatTime = (time) => {
  const date = new Date(time)
  return date.toLocaleString()
}

// 获取分类文本
const getCategoryText = (category) => {
  const found = categories.value.find(c => c.value === category)
  return found ? found.name : '其他'
}

// 获取分类选项
const categoryOptions = computed(() => {
  return categories.value.map(category => ({
    label: category.name,
    value: category.value
  }))
})

// 计算各分类的帖子数量
const updateCategoryPostCount = () => {
  // 重置所有分类的帖子数量
  categories.value.forEach(category => {
    category.postCount = 0
  })
  
  // 统计各分类下的帖子数量
  if (posts.value && posts.value.length > 0) {
    // 创建一个包含所有帖子的数组（包括已删除的和未删除的）
    const allPosts = []
    
    // 发起请求获取所有帖子（不分页）
    request({
      url: '/api/forum/posts',
      method: 'get',
      params: {
        current: 1,
        size: 1000 // 设置一个较大的数值以获取所有帖子
      }
    }).then(response => {
      if (response.code === 200 && response.data && response.data.records) {
        const allPosts = response.data.records
        
        // 统计各分类下的帖子数量
        allPosts.forEach(post => {
          const categoryIndex = categories.value.findIndex(c => c.value === post.category)
          if (categoryIndex !== -1) {
            categories.value[categoryIndex].postCount++
          }
        })
      }
    }).catch(error => {
      console.error('获取所有帖子失败:', error)
    })
  }
}

// 初始化分类数据，从localStorage中读取
const initCategories = () => {
  const storedCategories = localStorage.getItem('forumCategories')
  if (storedCategories) {
    try {
      categories.value = JSON.parse(storedCategories)
      console.log('从本地存储加载分类数据:', categories.value)
    } catch (error) {
      console.error('解析本地存储分类数据失败:', error)
      // 如果解析失败，使用默认分类并保存到localStorage
      saveCategoriesToStorage()
    }
  } else {
    // 如果本地存储中没有分类数据，使用默认分类并保存到localStorage
    saveCategoriesToStorage()
  }
}

// 保存分类数据到localStorage
const saveCategoriesToStorage = () => {
  localStorage.setItem('forumCategories', JSON.stringify(categories.value))
}

// 获取用户角色文本
const getRoleText = (role) => {
  const roleMap = {
    'ADMIN': '管理员',
    'TEACHER': '教师',
    'STUDENT': '学生',
    'USER': '学生'
  }
  return roleMap[role] || role
}

// 用户相关
const currentUser = ref(null)
const isAdmin = computed(() => {
  return currentUser.value && currentUser.value.role === 'ADMIN'
})

// 获取用户角色标签类型
const getRoleTagType = (role) => {
  const typeMap = {
    'ADMIN': 'danger',
    'TEACHER': 'warning',
    'STUDENT': 'info',
    'USER': 'info'
  }
  return typeMap[role] || 'info'
}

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

// 初始化
onMounted(() => {
  fetchCurrentUser() // 获取当前用户信息
  initCategories() // 初始化分类数据
  fetchPosts()
  fetchUsers() // 获取用户列表
  updateCategoryPostCount()
})
</script>

<style lang="scss" scoped>
.page-container {
  display: flex;
  min-height: 100vh;
  background: #f5f7fa;
}

.forum-manage-view {
  flex: 1;
  padding: 16px;
  margin-left: 200px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7eb 100%);
  min-height: 100vh;
  overflow-x: hidden;

  .content-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    padding: 0 4px;

    h2 {
      margin: 0;
      font-size: 20px;
      color: #2c3e50;
      font-weight: 600;
    }

    .el-button {
      padding: 8px 16px;
      font-size: 14px;
    }
  }

  .manage-tabs {
    background: #fff;
    border-radius: 8px;
    padding: 16px;
    box-shadow: 0 2px 8px 0 rgba(0, 0, 0, 0.05);

    :deep(.el-tabs__header) {
      margin-bottom: 16px;
    }

    :deep(.el-tabs__nav-wrap::after) {
      height: 1px;
    }

    :deep(.el-tabs__item) {
      font-size: 14px;
      height: 36px;
      line-height: 36px;
      padding: 0 16px;

      &.is-active {
        font-weight: 600;
      }
    }

    .search-bar {
      display: flex;
      gap: 12px;
      margin-bottom: 16px;
      padding: 0 4px;

      .search-input {
        width: 260px;
      }

      .el-input, .el-select {
        .el-input__wrapper {
          box-shadow: 0 0 0 1px #dcdfe6 inset;
          
          &:hover {
            box-shadow: 0 0 0 1px #c0c4cc inset;
          }
          
          &.is-focus {
            box-shadow: 0 0 0 1px #409eff inset;
          }
        }
      }
    }

    .el-table {
      margin-bottom: 16px;
      border-radius: 6px;
      overflow: hidden;

      :deep(.el-table__header) {
        background: #f5f7fa;
        th {
          background: #f5f7fa;
          font-weight: 600;
          color: #2c3e50;
          height: 40px;
          padding: 8px 0;
        }
      }

      :deep(.el-table__row) {
        transition: background-color 0.2s;

        td {
          padding: 8px 0;
        }

        &:hover {
          background-color: #f5f7fa;
        }
      }

      :deep(.el-button-group) {
        .el-button {
          padding: 4px 8px;
          font-size: 13px;
        }
      }
    }

    .pagination {
      display: flex;
      justify-content: flex-end;
      margin-top: 16px;
      padding: 0 4px;
    }
  }
}

:deep(.el-dialog) {
  border-radius: 8px;
  overflow: hidden;

  .el-dialog__header {
    margin: 0;
    padding: 16px 20px;
    border-bottom: 1px solid #e4e7ed;
    background: #f5f7fa;
  }

  .el-dialog__body {
    padding: 20px;
  }

  .el-dialog__footer {
    padding: 12px 20px;
    border-top: 1px solid #e4e7ed;
    background: #f5f7fa;
  }

  .el-form-item {
    margin-bottom: 20px;

    &:last-child {
      margin-bottom: 0;
    }
  }
}

.post-detail {
  .post-header {
    margin-bottom: 24px;
    padding-bottom: 16px;
    border-bottom: 1px solid #e4e7ed;

    h2 {
      margin: 0 0 16px 0;
      font-size: 24px;
      color: #2c3e50;
      font-weight: 600;
    }

    .post-meta {
      display: flex;
      gap: 16px;
      color: #606266;
      font-size: 14px;

      .author {
        font-weight: 500;
      }
    }
  }

  .post-content {
    font-size: 16px;
    line-height: 1.8;
    color: #2c3e50;
    margin-bottom: 24px;
    white-space: pre-wrap;
  }

  .post-stats {
    display: flex;
    gap: 24px;
    color: #909399;
    font-size: 14px;

    span {
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }
}
</style> 