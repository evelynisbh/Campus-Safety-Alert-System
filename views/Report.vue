<template>
  <div class="page-container">
    <Sidebar />
    <div class="report-view">
      <div class="report-container">
        <h2 class="page-title">Emergency Reporting</h2>
        <p class="page-desc">及时上报校园安全事件，共同维护校园安全</p>

        <!-- 添加标签页切换 -->
        <el-tabs v-model="activeTab" class="report-tabs">
          <el-tab-pane label="事件上报" name="report">
            <div class="report-form">
              <el-form
                ref="formRef"
                :model="formData"
                :rules="rules"
                label-position="top"
                class="form-content"
              >
                <!-- 事件类型 -->
                <el-form-item label="事件类型" prop="type">
                  <el-select
                    v-model="formData.type"
                    placeholder="请选择事件类型"
                    class="w-full"
                  >
                    <el-option
                      v-for="type in typeOptions"
                      :key="type.value"
                      :label="type.label"
                      :value="type.value"
                    />
                  </el-select>
                </el-form-item>

                <!-- 事件地点 -->
                <el-form-item label="事件地点" prop="location">
                  <el-input
                    v-model="formData.location"
                    placeholder="请输入事件发生的具体地点"
                    class="w-full"
                  >
                    <template #prefix>
                      <el-icon><Location /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>

                <!-- 事件时间 -->
                <el-form-item label="事件时间" prop="time">
                  <el-date-picker
                    v-model="formData.time"
                    type="datetime"
                    placeholder="请选择事件发生时间"
                    format="YYYY-MM-DD HH:mm"
                    value-format="YYYY-MM-DD HH:mm"
                    class="w-full"
                  />
                </el-form-item>

                <!-- 事件描述 -->
                <el-form-item label="事件描述" prop="description">
                  <el-input
                    v-model="formData.description"
                    type="textarea"
                    :rows="4"
                    placeholder="请详细描述事件经过"
                    class="w-full"
                  />
                </el-form-item>

                <!-- 上传图片 -->
                <el-form-item label="现场图片" prop="images">
                  <el-upload
                    v-model:file-list="formData.images"
                    action="#"
                    list-type="picture-card"
                    :auto-upload="false"
                    :on-preview="handlePictureCardPreview"
                    :on-remove="handleRemove"
                    :on-change="handleChange"
                  >
                    <el-icon><Plus /></el-icon>
                  </el-upload>
                </el-form-item>

                <!-- 联系方式 -->
                <el-form-item label="联系方式" prop="contact">
                  <el-input
                    v-model="formData.contact"
                    placeholder="请输入您的联系电话"
                    class="w-full"
                  >
                    <template #prefix>
                      <el-icon><Phone /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>

                <!-- 上报说明 -->
                <div class="report-tips">
                  <el-alert
                    title="上报说明"
                    type="info"
                    :closable="false"
                    show-icon
                  >
                    <template #default>
                      <p>1. 请如实填写事件信息，确保信息准确完整</p>
                      <p>2. 上传的图片将作为事件证据，请确保图片清晰</p>
                      <p>3. 您的个人信息将被严格保密</p>
                    </template>
                  </el-alert>
                </div>

                <!-- 提交按钮 -->
                <div class="form-actions">
                  <el-button type="primary" @click="handleSubmit" :loading="submitting">
                    提交上报
                  </el-button>
                  <el-button @click="handleReset">重置</el-button>
                </div>
              </el-form>
            </div>
          </el-tab-pane>
          
          <!-- 个人上报记录标签页 -->
          <el-tab-pane label="我的上报记录" name="my-reports">
            <div class="my-reports-container">
              <div class="search-bar">
                <el-input
                  v-model="searchQuery"
                  placeholder="搜索事件地点..."
                  class="search-input"
                  clearable
                >
                  <template #prefix>
                    <el-icon><Search /></el-icon>
                  </template>
                </el-input>
                <el-select v-model="statusFilter" placeholder="状态" clearable>
                  <el-option label="待审核" value="pending" />
                  <el-option label="处理中" value="processing" />
                  <el-option label="已解决" value="resolved" />
                  <el-option label="已驳回" value="rejected" />
                </el-select>
                <el-select v-model="typeFilter" placeholder="事件类型" clearable>
                  <el-option
                    v-for="type in typeOptions"
                    :key="type.value"
                    :label="type.label"
                    :value="type.value"
                  />
                </el-select>
              </div>
              
              <el-table :data="filteredMyReports" style="width: 100%" v-loading="myReportsLoading">
                <el-table-column prop="location" label="事件地点" min-width="200" />
                <el-table-column prop="type" label="事件类型" width="120">
                  <template #default="{ row }">
                    <el-tag :type="getEventTypeTag(row.type)">{{ getEventTypeText(row.type) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="eventTime" label="事件时间" width="180" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="getStatusTag(row.status)">
                      {{ getStatusText(row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="createdAt" label="上报时间" width="180" />
                <el-table-column label="操作" width="120" fixed="right">
                  <template #default="{ row }">
                    <el-button type="primary" link @click="viewReportDetail(row)">
                      <el-icon><View /></el-icon>查看
                    </el-button>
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
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>

      <!-- 图片预览 -->
      <el-dialog v-model="dialogVisible" title="预览">
        <img w-full :src="dialogImageUrl" alt="Preview Image" />
      </el-dialog>
      
      <!-- 上报详情对话框 -->
      <el-dialog
        v-model="reportDetailVisible"
        title="上报详情"
        width="600px"
      >
        <div class="event-detail" v-if="currentReport">
          <div class="detail-item">
            <span class="label">事件地点：</span>
            <span class="value">{{ currentReport.location }}</span>
          </div>
          <div class="detail-item">
            <span class="label">事件类型：</span>
            <span class="value">
              <el-tag :type="getEventTypeTag(currentReport.type)">
                {{ getEventTypeText(currentReport.type) }}
              </el-tag>
            </span>
          </div>
          <div class="detail-item">
            <span class="label">事件时间：</span>
            <span class="value">{{ currentReport.eventTime }}</span>
          </div>
          <div class="detail-item">
            <span class="label">联系方式：</span>
            <span class="value">{{ currentReport.contact }}</span>
          </div>
          <div class="detail-item">
            <span class="label">上报时间：</span>
            <span class="value">{{ currentReport.createdAt }}</span>
          </div>
          <div class="detail-item">
            <span class="label">处理状态：</span>
            <span class="value">
              <el-tag :type="getStatusTag(currentReport.status)">
                {{ getStatusText(currentReport.status) }}
              </el-tag>
            </span>
          </div>
          <div class="detail-item">
            <span class="label">事件描述：</span>
            <div class="value description">{{ currentReport.description }}</div>
          </div>
          <div class="detail-item" v-if="currentReport.images">
            <span class="label">相关图片：</span>
            <div class="value images">
              <el-image
                v-for="(img, index) in currentReport.images.split(',')"
                :key="index"
                :src="img"
                :preview-src-list="currentReport.images.split(',')"
                fit="cover"
                class="event-image"
              />
            </div>
          </div>
        </div>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { Location, Phone, Plus, Search, View } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import Sidebar from '@/components/Sidebar.vue'
import axios from 'axios'

const API_BASE_URL = '/api'

const api = axios.create({
  baseURL: API_BASE_URL,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
    'Accept': 'application/json'
  },
  timeout: 10000
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token');
    if (token) {
      // 确保 token 不包含重复的 Bearer
      const cleanToken = token.replace(/^Bearer\s+/i, '');
      config.headers.Authorization = `Bearer ${cleanToken}`;
    }
    console.log('发送请求配置:', config);
    return config;
  },
  error => {
    console.error('请求错误:', error);
    return Promise.reject(error);
  }
);

// 标签页切换
const activeTab = ref('report')

const formRef = ref(null)
const submitting = ref(false)
const dialogImageUrl = ref('')
const dialogVisible = ref(false)

// 表单数据
const formData = reactive({
  type: '',
  location: '',
  time: '',
  description: '',
  images: [],
  contact: ''
})

// 事件类型选项
const typeOptions = [
  { value: 'security', label: '安全隐患' },
  { value: 'dispute', label: '矛盾纠纷' },
  { value: 'accident', label: '意外事故' },
  { value: 'theft', label: '财物失窃' },
  { value: 'other', label: '其他事件' }
]

// 表单验证规则
const rules = {
  type: [
    { required: true, message: '请选择事件类型', trigger: 'change' }
  ],
  location: [
    { required: true, message: '请输入事件地点', trigger: 'blur' }
  ],
  time: [
    { required: true, message: '请选择事件时间', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请描述事件经过', trigger: 'blur' },
    { min: 10, message: '描述不能少于10个字符', trigger: 'blur' }
  ],
  contact: [
    { required: true, message: '请输入联系方式', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ]
}

// 处理图片预览
const handlePictureCardPreview = (file) => {
  dialogImageUrl.value = file.url
  dialogVisible.value = true
}

// 处理图片移除
const handleRemove = (file, fileList) => {
  formData.images = fileList
}

// 处理图片变化
const handleChange = (file, fileList) => {
  formData.images = fileList
}

// 修改提交表单方法
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    console.log('开始表单验证...')
    await formRef.value.validate()
    submitting.value = true
    
    // 从localStorage获取当前用户信息
    const userInfo = JSON.parse(localStorage.getItem('user'))
    
    // 准备提交数据
    const submitData = {
      type: formData.type,
      location: formData.location,
      eventTime: formData.time,
      description: formData.description,
      contact: formData.contact,
      images: formData.images.map(file => file.response?.data || file.url).filter(Boolean).join(','),
      createdBy: userInfo ? String(userInfo.id) : null // 确保ID为字符串格式
    }
    
    console.log('准备提交的数据:', submitData)
    console.log('发送请求到:', `${API_BASE_URL}/reports`)
    
    // 调用API提交事件信息
    const response = await api.post('/reports', submitData)
    console.log('收到响应:', response)
    
    if (response.data.code === 200) {
      ElMessage.success('事件上报成功')
      handleReset()
      // 如果上报成功，刷新我的上报记录
      if (activeTab.value === 'my-reports') {
        fetchMyReports()
      } else {
        activeTab.value = 'my-reports' // 跳转到我的上报记录
      }
    } else {
      console.error('提交失败，响应数据:', response.data)
      ElMessage.error(response.data.message || '事件上报失败')
    }
  } catch (error) {
    console.error('提交失败，错误详情:', {
      message: error.message,
      response: error.response,
      request: error.request,
      config: error.config
    })
    ElMessage.error(error.response?.data?.message || '事件上报失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

// 重置表单
const handleReset = () => {
  if (!formRef.value) return
  formRef.value.resetFields()
  formData.images = []
}

// 我的上报记录相关变量
const myReports = ref([])
const myReportsLoading = ref(false)
const searchQuery = ref('')
const statusFilter = ref('')
const typeFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const reportDetailVisible = ref(false)
const currentReport = ref(null)

// 获取个人上报记录
const fetchMyReports = async () => {
  try {
    myReportsLoading.value = true
    
    // 从localStorage获取当前用户信息
    const userInfo = JSON.parse(localStorage.getItem('user'))
    if (!userInfo || !userInfo.id) {
      ElMessage.warning('请先登录后再查看个人上报记录')
      myReportsLoading.value = false
      return
    }
    
    // 获取用户ID - 转换为字符串格式
    const userId = String(userInfo.id)
    console.log('当前用户ID:', userId)
    
    // 使用/reports接口获取所有记录，后续在前端进行过滤
    const response = await api.get('/reports', {
      params: {
        current: currentPage.value,
        size: pageSize.value,
        status: statusFilter.value || undefined,
        type: typeFilter.value || undefined,
        search: searchQuery.value || undefined
        // 不使用createdBy参数，而是获取所有记录后在前端过滤
      }
    })
    
    console.log('获取到的上报记录:', response.data)
    
    if (response.data.code === 200) {
      // 在前端进行过滤，只保留属于当前用户的记录
      const allRecords = response.data.data.records;
      const myFilteredRecords = allRecords.filter(record => 
        record.createdBy === userId
      );
      
      console.log('过滤后的个人记录数量:', myFilteredRecords.length);
      
      myReports.value = myFilteredRecords;
      // 修正total值为过滤后的数量
      total.value = myFilteredRecords.length;
    } else {
      ElMessage.error(response.data.message || '获取上报记录失败')
    }
  } catch (error) {
    console.error('获取上报记录失败:', error)
    ElMessage.error('获取上报记录失败，请稍后重试')
  } finally {
    myReportsLoading.value = false
  }
}

// 过滤后的个人上报记录
const filteredMyReports = computed(() => myReports.value)

// 查看上报详情
const viewReportDetail = (report) => {
  currentReport.value = report
  reportDetailVisible.value = true
}

// 获取事件类型对应的标签类型
const getEventTypeTag = (type) => {
  const typeMap = {
    'security': 'danger',
    'dispute': 'warning',
    'accident': 'warning',
    'theft': 'danger',
    'other': 'info'
  }
  return typeMap[type] || 'info'
}

// 获取事件类型对应的文本
const getEventTypeText = (type) => {
  const typeMap = {
    'security': '安全隐患',
    'dispute': '矛盾纠纷',
    'accident': '意外事故',
    'theft': '财物失窃',
    'other': '其他事件'
  }
  return typeMap[type] || '其他事件'
}

// 获取状态对应的标签类型
const getStatusTag = (status) => {
  const statusMap = {
    'pending': 'info',
    'processing': 'warning',
    'resolved': 'success',
    'rejected': 'danger'
  }
  return statusMap[status] || 'info'
}

// 获取状态对应的文本
const getStatusText = (status) => {
  const statusMap = {
    'pending': '待审核',
    'processing': '处理中',
    'resolved': '已完成',
    'rejected': '已驳回'
  }
  return statusMap[status] || '未知状态'
}

// 分页相关方法
const handleSizeChange = (val) => {
  pageSize.value = val
  fetchMyReports()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchMyReports()
}

// 监听筛选条件变化
watch([searchQuery, statusFilter, typeFilter], () => {
  currentPage.value = 1
  if (activeTab.value === 'my-reports') {
    fetchMyReports()
  }
})

// 监听标签页切换
watch(activeTab, (newVal) => {
  if (newVal === 'my-reports') {
    fetchMyReports()
  }
})

// 页面加载时，如果是"我的上报记录"标签页，则加载数据
onMounted(() => {
  if (activeTab.value === 'my-reports') {
    fetchMyReports()
  }
})
</script>

<style lang="scss" scoped>
.page-container {
  display: flex;
  height: 100vh;
  width: 100vw;
  overflow: hidden;

  .report-view {
    flex: 1;
    padding: 24px;
    height: 100%;
    background: linear-gradient(135deg, #eaf6ff 0%, #f5faff 100%);
    overflow-y: auto;

    .report-container {
      max-width: 1000px;
      margin: 0 auto;
      padding: 32px;
      background: #fff;
      border-radius: 16px;
      box-shadow: 0 4px 24px 0 #2699fb11, 0 2px 8px 0 #3a4a6b08;

      .page-title {
        font-size: 28px;
        color: #3a4a6b;
        margin: 0 0 8px 0;
        text-align: center;
      }

      .page-desc {
        font-size: 16px;
        color: #3a4a6b99;
        text-align: center;
        margin-bottom: 24px;
      }

      .report-tabs {
        margin-top: 16px;
      }

      .report-form {
        .form-content {
          max-width: 600px;
          margin: 0 auto;
        }

        .w-full {
          width: 100%;
        }

        .report-tips {
          margin: 24px 0;

          :deep(.el-alert__content) {
            p {
              margin: 8px 0;
              font-size: 14px;
              color: #3a4a6b99;
            }
          }
        }

        .form-actions {
          display: flex;
          justify-content: center;
          gap: 16px;
          margin-top: 32px;
        }
      }

      .my-reports-container {
        .search-bar {
          display: flex;
          gap: 12px;
          margin-bottom: 16px;

          .search-input {
            width: 240px;
          }
        }

        .pagination {
          display: flex;
          justify-content: flex-end;
          margin-top: 16px;
        }
      }
    }
  }
}

:deep(.el-upload--picture-card) {
  width: 120px;
  height: 120px;
  line-height: 120px;
}

:deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 120px;
  height: 120px;
}

// 事件详情样式
.event-detail {
  .detail-item {
    margin-bottom: 16px;
    display: flex;

    .label {
      width: 100px;
      color: #606266;
      font-weight: 500;
    }

    .value {
      flex: 1;
      color: #2c3e50;

      &.description {
        white-space: pre-wrap;
        line-height: 1.6;
      }

      &.images {
        display: flex;
        gap: 8px;
        flex-wrap: wrap;
        margin-top: 8px;

        .event-image {
          width: 120px;
          height: 120px;
          border-radius: 4px;
          overflow: hidden;
        }
      }
    }
  }
}
</style> 