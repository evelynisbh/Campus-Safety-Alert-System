<template>
  <div class="page-container">
    <Sidebar />
    <div class="blog-view">
      <div class="blog-container">
        <!-- 左侧文章列表 -->
        <div class="blog-list">
          <div class="list-header">
            <div class="header-top">
              <h2></h2>
              <el-button
                v-if="userRole === 'ADMIN'"
                type="primary"
                plain
                @click="showCreateDialog"
              >
                <el-icon><Plus /></el-icon>发布博客
              </el-button>
            </div>
            <div class="search-box">
              <el-input
                v-model="searchQuery"
                placeholder="Search..."
                prefix-icon="Search"
                clearable
                class="search-input"
              />
            </div>
          </div>
          <div class="article-list" v-loading="loading">
            <div
              v-for="article in filteredArticles"
              :key="article.id"
              class="article-item"
              :class="{ active: currentArticle?.id === article.id }"
              @click="selectArticle(article)"
            >
              <div class="article-cover" :style="{ backgroundImage: `url(${getImageUrl(article.cover)})` }" />
              <div class="article-info">
                <h3>{{ article.title }}</h3>
                <p class="article-desc">{{ article.description }}</p>
                <div class="article-meta">
                  <span class="author">
                    <el-avatar :size="20" :src="getImageUrl(article.authorAvatar)" />
                    {{ article.authorName }}
                  </span>
                  <span class="date">{{ article.date }}</span>
                  <span class="views">
                    <el-icon><View /></el-icon>
                    {{ article.viewCount || 0 }}
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 右侧文章内容 -->
        <div class="blog-content" v-loading="loading">
          <template v-if="currentArticle">
            <div class="article-header">
              <div class="header-main">
                <h1>{{ currentArticle.title }}</h1>
                <div class="article-meta">
                  <span class="author">
                    <el-avatar :size="24" :src="getImageUrl(currentArticle.authorAvatar)" />
                    {{ currentArticle.authorName }}
                  </span>
                  <span class="date">{{ currentArticle.date }}</span>
                  <span class="views">
                    <el-icon><View /></el-icon>
                    {{ currentArticle.views }}
                  </span>
                </div>
              </div>
              <div class="article-actions" v-if="userRole === 'ADMIN'">
                <el-button type="primary" plain @click="showEditDialog(currentArticle)">
                  <el-icon><Edit /></el-icon>编辑
                </el-button>
                <el-button type="danger" plain @click="handleDelete(currentArticle)">
                  <el-icon><Delete /></el-icon>删除
                </el-button>
              </div>
            </div>
            <div class="article-cover-image">
              <img :src="getImageUrl(currentArticle.cover)" alt="文章封面" />
            </div>
            <div class="article-content" v-html="currentArticle.content"></div>
            <div class="article-footer" v-if="showArticleTags">
              <div class="tags">
                <el-tag v-for="tag in currentArticle.tags" :key="tag.id" size="small" effect="plain">
                  {{ tag.name }}
                </el-tag>
              </div>
            </div>
          </template>
          <div v-else class="empty-content">
            <el-empty description="请选择一篇文章" />
          </div>
        </div>
      </div>
    </div>

    <!-- 新建/编辑文章对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑文章' : '发布博客'"
      width="60%"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <el-form
        :model="articleForm"
        :rules="rules"
        ref="articleFormRef"
        label-width="100px"
        class="article-form"
      >
        <el-form-item label="标题" prop="title">
          <el-input v-model="articleForm.title" placeholder="请输入文章标题" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            type="textarea"
            v-model="articleForm.description"
            placeholder="请输入文章描述"
            :rows="3"
          />
        </el-form-item>
        <el-form-item label="封面图片" prop="cover">
          <el-upload
            class="image-uploader"
            :action="`${API_BASE_URL}/api/upload`"
            :show-file-list="false"
            :on-success="handleCoverSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeImageUpload"
            name="file"
            :headers="{
              'Authorization': `Bearer ${getAuthToken.value}`,
              'X-Requested-With': 'XMLHttpRequest'
            }"
            :http-request="customUpload"
          >
            <img v-if="articleForm.cover" :src="getImageUrl(articleForm.cover)" class="uploaded-image" />
            <el-icon v-else class="image-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">支持 jpg、png 格式，大小不超过 20MB</div>
        </el-form-item>
        <el-form-item label="作者名称" prop="authorName">
          <el-input v-model="articleForm.authorName" placeholder="请输入作者名称" />
        </el-form-item>
        <el-form-item label="作者头像" prop="authorAvatar">
          <el-upload
            class="avatar-uploader"
            :action="`${API_BASE_URL}/api/upload`"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeImageUpload"
            name="file"
            :headers="{
              'Authorization': `Bearer ${getAuthToken.value}`,
              'X-Requested-With': 'XMLHttpRequest'
            }"
            :http-request="customUpload"
          >
            <img v-if="articleForm.authorAvatar" :src="getImageUrl(articleForm.authorAvatar)" class="uploaded-avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">支持 jpg、png 格式，大小不超过 20MB</div>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            type="textarea"
            v-model="articleForm.content"
            placeholder="请输入文章内容"
            :rows="10"
          />
        </el-form-item>
        <el-form-item label="标签" prop="tagIds">
          <el-select
            v-model="articleForm.tagIds"
            multiple
            placeholder="请选择标签"
            style="width: 100%"
          >
            <el-option
              v-for="tag in availableTags"
              :key="tag.id"
              :label="tag.name"
              :value="tag.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleCancel">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            {{ isEdit ? '保存修改' : '创建文章' }}
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 图片预览对话框 -->
    <el-dialog
      v-model="previewVisible"
      title="图片预览"
      width="400px"
      align-center
    >
      <div class="preview-container">
        <img :src="previewUrl" alt="预览图片" class="preview-image" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { View, Plus, Edit, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'
import Sidebar from '@/components/Sidebar.vue'
import { getImageUrl } from '@/utils'

const API_BASE_URL = 'http://localhost:8080'

// 获取用户角色
const userRole = ref('') // 默认为空

// 配置axios
const axiosInstance = axios.create({
  baseURL: API_BASE_URL,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
    'Accept': 'application/json',
    'X-Requested-With': 'XMLHttpRequest'
  },
  timeout: 10000
})

// 添加请求拦截器
axiosInstance.interceptors.request.use(
  config => {
    // 如果是文件上传，不设置 Content-Type，让浏览器自动设置
    if (config.url === '/api/upload') {
      delete config.headers['Content-Type']
      delete config.headers['Accept']
    }
    // 从 localStorage 获取 token
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = token
    }
    console.log('发送请求:', {
      url: config.url,
      method: config.method,
      headers: config.headers
    })
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 添加响应拦截器
axiosInstance.interceptors.response.use(
  response => {
    console.log('收到响应:', {
      status: response.status,
      headers: response.headers,
      data: response.data
    })
    return response
  },
  error => {
    console.error('响应错误:', {
      message: error.message,
      response: error.response?.data,
      status: error.response?.status
    })
    return Promise.reject(error)
  }
)

// 状态变量
const articles = ref([])
const currentArticle = ref(null)
const searchQuery = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const articleFormRef = ref(null)
const availableTags = ref([])
const submitting = ref(false)
const previewVisible = ref(false)
const previewUrl = ref('')
const loading = ref(false)

// 表单数据
const articleForm = ref({
  title: '',
  description: '',
  cover: '',
  content: '',
  authorName: '',
  authorAvatar: '',
  tagIds: []
})

// 表单验证规则
const rules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入描述', trigger: 'blur' },
    { min: 10, max: 500, message: '描述长度在 10 到 500 个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入内容', trigger: 'blur' },
    { min: 50, message: '内容不能少于 50 个字符', trigger: 'blur' }
  ],
  authorName: [
    { required: true, message: '请输入作者名称', trigger: 'blur' },
    { min: 2, max: 50, message: '作者名称长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  cover: [
    { required: true, message: '请上传封面图片', trigger: 'change' }
  ],
  authorAvatar: [
    { required: true, message: '请上传作者头像', trigger: 'change' }
  ],
  tagIds: [
    { type: 'array', required: false, message: '请选择标签', trigger: 'change' }
  ]
}

// 格式化日期函数，将后端返回的数组格式转为正常日期格式
const formatDate = (dateArray) => {
  if (!dateArray || !Array.isArray(dateArray) || dateArray.length < 6) {
    return '';
  }

  try {
    const [year, month, day, hour, minute, second] = dateArray;
    // 创建Date对象 (月份需要减1，因为JavaScript中月份是0-11)
    const date = new Date(year, month - 1, day, hour, minute, second);

    if (isNaN(date.getTime())) {
      return '';
    }

    // 格式化为 YYYY-MM-DD HH:MM
    const formattedYear = date.getFullYear();
    const formattedMonth = String(date.getMonth() + 1).padStart(2, '0');
    const formattedDay = String(date.getDate()).padStart(2, '0');
    const formattedHour = String(date.getHours()).padStart(2, '0');
    const formattedMinute = String(date.getMinutes()).padStart(2, '0');

    return `${formattedYear}-${formattedMonth}-${formattedDay} ${formattedHour}:${formattedMinute}`;
  } catch (error) {
    console.error('日期格式化错误:', error);
    return '';
  }
}

// 获取所有文章
const fetchArticles = async () => {
  loading.value = true
  try {
    const response = await axiosInstance.get('/api/articles')
    // 处理文章列表中的日期格式
    articles.value = response.data.map(article => ({
      ...article,
      date: Array.isArray(article.date) ? formatDate(article.date) : article.date
    }))
  } catch (error) {
    ElMessage.error('获取文章列表失败')
  } finally {
    loading.value = false
  }
}

// 获取所有标签
const fetchTags = async () => {
  try {
    console.log('开始获取标签列表...')
    const response = await axiosInstance.get('/api/tags')
    console.log('标签列表响应:', response)
    if (response.data && Array.isArray(response.data)) {
      availableTags.value = response.data
      console.log('标签列表数据:', availableTags.value)
    } else {
      console.warn('标签数据格式不正确:', response.data)
      availableTags.value = []
    }
  } catch (error) {
    console.error('获取标签列表失败:', error)
    availableTags.value = []
  }
}

// 根据搜索条件过滤文章
const filteredArticles = computed(() => {
  if (!searchQuery.value) return articles.value
  const query = searchQuery.value.toLowerCase()
  return articles.value.filter(article =>
    article.title.toLowerCase().includes(query) ||
    article.description.toLowerCase().includes(query)
  )
})

// 选择文章
const selectArticle = (article) => {
  // 确保选中的文章日期格式正确
  currentArticle.value = {
    ...article,
    date: Array.isArray(article.date) ? formatDate(article.date) : article.date
  }
}

// 显示新建对话框
const showCreateDialog = () => {
  isEdit.value = false
  articleForm.value = {
    title: '',
    description: '',
    cover: '',
    content: '',
    authorName: '',
    authorAvatar: '',
    tagIds: [],
    date: new Date().toISOString(),
    views: 0
  }
  dialogVisible.value = true
}

// 显示编辑对话框
const showEditDialog = (article) => {
  isEdit.value = true
  articleForm.value = {
    id: article.id,
    title: article.title,
    description: article.description,
    cover: article.cover,
    content: article.content,
    authorName: article.authorName,
    authorAvatar: article.authorAvatar,
    tagIds: article.tags?.map(tag => tag.id) || [],
    date: Array.isArray(article.date) ? formatDate(article.date) : article.date,
    views: article.views
  }
  dialogVisible.value = true
}

// 预览图片
const previewImage = (url) => {
  if (!url) {
    ElMessage.warning('请先输入图片URL')
    return
  }
  previewUrl.value = url
  previewVisible.value = true
}

// 取消编辑
const handleCancel = () => {
  ElMessageBox.confirm('确定要取消编辑吗？未保存的内容将会丢失', '提示', {
    type: 'warning'
  }).then(() => {
    dialogVisible.value = false
  }).catch(() => {})
}

// 提交表单
const handleSubmit = async () => {
  if (!articleFormRef.value) return

  await articleFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        // 构建文章数据
        const articleData = {
          title: articleForm.value.title,
          description: articleForm.value.description,
          content: articleForm.value.content,
          authorName: articleForm.value.authorName,
          cover: articleForm.value.cover,
          authorAvatar: articleForm.value.authorAvatar,
          tagIds: articleForm.value.tagIds,
          date: isEdit.value ? articleForm.value.date : new Date().toISOString(),
          views: isEdit.value ? articleForm.value.views : 0
        }

        console.log('提交文章数据:', articleData)

        if (isEdit.value) {
          // 更新文章
          const response = await axiosInstance.put(`/api/articles/${articleForm.value.id}`, articleData)
          console.log('更新文章响应:', response)
          ElMessage.success('更新文章成功')
          // 如果更新的是当前选中的文章，更新当前文章数据
          if (currentArticle.value?.id === articleForm.value.id) {
            currentArticle.value = {
              ...currentArticle.value,
              ...articleData,
              date: Array.isArray(response.data.date) ? formatDate(response.data.date) : articleData.date
            }
          }
        } else {
          // 创建文章
          const response = await axiosInstance.post('/api/articles', articleData)
          console.log('创建文章响应:', response)
          ElMessage.success('创建文章成功')
        }

        dialogVisible.value = false
        await fetchArticles() // 刷新文章列表
      } catch (error) {
        console.error('保存文章失败:', error)
        ElMessage.error(isEdit.value ? '更新文章失败' : '创建文章失败')
      } finally {
        submitting.value = false
      }
    } else {
      console.log('表单验证失败')
      return false
    }
  })
}

// 删除文章
const handleDelete = async (article) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这篇文章吗？此操作不可恢复',
      '警告',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }
    )

    const response = await axiosInstance.delete(`/api/articles/${article.id}`)
    console.log('删除文章响应:', response)

    ElMessage.success('删除文章成功')

    // 如果删除的是当前选中的文章，清空选中状态
    if (currentArticle.value?.id === article.id) {
      currentArticle.value = null
    }

    await fetchArticles() // 刷新文章列表
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除文章失败:', error)
      ElMessage.error('删除文章失败')
    }
  }
}

// 处理封面图片上传成功
const handleCoverSuccess = (response) => {
  console.log('封面图片上传响应:', response)
  if (response.code === 200) {
    articleForm.value.cover = response.data
    ElMessage.success('封面图片上传成功')
  } else {
    ElMessage.error(response.message || '封面图片上传失败')
  }
}

// 处理头像上传成功
const handleAvatarSuccess = (response) => {
  console.log('头像上传响应:', response)
  if (response.code === 200) {
    articleForm.value.authorAvatar = response.data
    ElMessage.success('头像上传成功')
  } else {
    ElMessage.error(response.message || '头像上传失败')
  }
}

// 处理上传错误
const handleUploadError = (error) => {
  console.error('上传错误:', error)
  ElMessage.error(error.message || '图片上传失败')
}

// 图片上传前的验证
const beforeImageUpload = (file) => {
  console.log('准备上传文件:', file)
  const isJPG = file.type === 'image/jpeg'
  const isPNG = file.type === 'image/png'
  const isLt20M = file.size / 1024 / 1024 < 20

  if (!isJPG && !isPNG) {
    ElMessage.error('上传图片只能是 JPG 或 PNG 格式!')
    return false
  }
  if (!isLt20M) {
    ElMessage.error('上传图片大小不能超过 20MB!')
    return false
  }
  return true
}

// 修改文章详情页面的标签显示
const showArticleTags = computed(() => {
  return currentArticle.value?.tags && currentArticle.value.tags.length > 0
})

// 页面加载时获取数据
onMounted(() => {
  fetchArticles()
  fetchTags()

  // 获取用户信息和角色
  try {
    const userInfo = JSON.parse(localStorage.getItem('user'))
    if (userInfo && userInfo.role) {
      userRole.value = userInfo.role
      console.log('当前用户角色:', userRole.value)
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
})

// 在script setup部分添加customUpload方法
const customUpload = async (options) => {
  const { file, onSuccess, onError } = options
  const formData = new FormData()
  formData.append('file', file)

  try {
    console.log('开始上传文件:', file.name)
    console.log('认证token:', localStorage.getItem('token'))

    const response = await axiosInstance.post('/api/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      }
    })

    console.log('上传响应:', response)
    onSuccess(response.data)
  } catch (error) {
    console.error('上传失败:', error)
    onError(error)
  }
}

const getAuthToken = computed(() => {
  try {
    return localStorage.getItem('token') || ''
  } catch (e) {
    console.warn('无法访问 localStorage:', e)
    return ''
  }
})
</script>

<style lang="scss" scoped>
.page-container {
  display: flex;
  height: 100vh;
  width: 100vw;
  overflow: hidden;

  .blog-view {
    flex: 1;
    padding: 24px;
    height: 100%;
    background: linear-gradient(135deg, #eaf6ff 0%, #f5faff 100%);
    overflow-y: auto;

    .blog-container {
      display: flex;
      gap: 24px;
      height: 100%;
      background: #fff;
      border-radius: 16px;
      box-shadow: 0 4px 24px 0 #2699fb11, 0 2px 8px 0 #3a4a6b08;
      overflow: hidden;

      .blog-list {
        width: 400px;
        border-right: 1px solid #e3f1ff;
        display: flex;
        flex-direction: column;

        .list-header {
          padding: 20px;
          border-bottom: 1px solid #e3f1ff;
          background: linear-gradient(90deg, #fafdff 0%, #fff 100%);

          .header-top {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 16px;

            h2 {
              margin: 0;
              color: #2699fb;
              font-size: 20px;
              font-weight: 700;
            }
          }

          .search-box {
            .search-input {
              width: 100%;
            }
          }
        }

        .article-list {
          flex: 1;
          overflow-y: auto;
          padding: 16px;
          position: relative;
          min-height: 200px;

          .article-item {
            display: flex;
            gap: 16px;
            padding: 16px;
            border-radius: 12px;
            cursor: pointer;
            transition: all 0.3s ease;
            margin-bottom: 16px;
            background: #fff;
            border: 1px solid #e3f1ff;

            &:hover {
              transform: translateY(-2px);
              box-shadow: 0 4px 16px 0 #2699fb11;
            }

            &.active {
              background: #eaf6ff;
              border-color: #2699fb;
            }

            .article-cover {
              width: 120px;
              height: 80px;
              border-radius: 8px;
              background-size: cover;
              background-position: center;
              background-repeat: no-repeat;
              flex-shrink: 0;
            }

            .article-info {
              flex: 1;
              min-width: 0;

              h3 {
                margin: 0 0 8px 0;
                font-size: 16px;
                color: #3a4a6b;
                font-weight: 600;
                line-height: 1.4;
                display: -webkit-box;
                -webkit-line-clamp: 2;
                -webkit-box-orient: vertical;
                overflow: hidden;
              }

              .article-desc {
                margin: 0 0 8px 0;
                font-size: 14px;
                color: #3a4a6b99;
                line-height: 1.4;
                display: -webkit-box;
                -webkit-line-clamp: 2;
                -webkit-box-orient: vertical;
                overflow: hidden;
              }

              .article-meta {
                display: flex;
                align-items: center;
                gap: 12px;
                font-size: 12px;
                color: #3a4a6b99;

                .author {
                  display: flex;
                  align-items: center;
                  gap: 4px;
                }

                .views {
                  display: flex;
                  align-items: center;
                  gap: 4px;
                }
              }
            }
          }
        }
      }

      .blog-content {
        flex: 1;
        padding: 32px;
        overflow-y: auto;
        position: relative;
        min-height: 200px;

        .article-header {
          margin-bottom: 32px;
          padding-bottom: 24px;
          border-bottom: 1px solid #e3f1ff;

          .header-main {
            margin-bottom: 16px;

            h1 {
              margin: 0 0 16px 0;
              font-size: 28px;
              color: #3a4a6b;
              font-weight: 700;
              line-height: 1.4;
            }

            .article-meta {
              display: flex;
              align-items: center;
              gap: 16px;
              color: #3a4a6b99;

              .author {
                display: flex;
                align-items: center;
                gap: 8px;
                font-weight: 500;
              }

              .views {
                display: flex;
                align-items: center;
                gap: 4px;
              }
            }
          }

          .article-actions {
            display: flex;
            gap: 12px;
          }
        }

        .article-cover-image {
          margin-bottom: 32px;
          text-align: center;

          img {
            max-width: 100%;
            height: auto;
            border-radius: 8px;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
          }
        }

        .article-content {
          font-size: 16px;
          line-height: 1.8;
          color: #3a4a6b;

          h2 {
            margin: 32px 0 16px;
            font-size: 24px;
            color: #2699fb;
            font-weight: 600;
          }

          p {
            margin: 0 0 16px;
          }
        }

        .article-footer {
          margin-top: 48px;
          padding-top: 24px;
          border-top: 1px solid #e3f1ff;

          .tags {
            display: flex;
            gap: 8px;
          }
        }

        .empty-content {
          height: 100%;
          display: flex;
          align-items: center;
          justify-content: center;
        }
      }
    }
  }
}

.article-form {
  .cover-input,
  .avatar-input {
    .el-input-group__append {
      padding: 0;
      .el-button {
        margin: 0;
        border: none;
        height: 100%;
        padding: 0 15px;
      }
    }
  }
}

.preview-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 200px;

  .preview-image {
    max-width: 100%;
    max-height: 400px;
    object-fit: contain;
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.image-uploader,
.avatar-uploader {
  :deep(.el-upload) {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: all 0.3s;

    &:hover {
      border-color: #409EFF;
    }
  }
}

.image-uploader {
  :deep(.el-upload) {
    width: 300px;
    height: 200px;
  }

  .uploaded-image {
    width: 300px;
    height: 200px;
    object-fit: cover;
  }

  .image-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 300px;
    height: 200px;
    text-align: center;
    line-height: 200px;
  }
}

.avatar-uploader {
  :deep(.el-upload) {
    width: 100px;
    height: 100px;
  }

  .uploaded-avatar {
    width: 100px;
    height: 100px;
    object-fit: cover;
    border-radius: 50%;
  }

  .avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 100px;
    height: 100px;
    text-align: center;
    line-height: 100px;
  }
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}
</style> 