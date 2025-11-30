<template>
  <div class="page-container">
    <Sidebar />
    <div class="report-review-view">
      <div class="content-header">
        <h2>事件审核</h2>
      </div>

      <el-tabs v-model="activeTab" class="manage-tabs">
        <el-tab-pane label="待审核" name="pending">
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
            <el-select v-model="eventType" placeholder="事件类型" clearable>
              <el-option label="安全隐患" value="security" />
              <el-option label="矛盾纠纷" value="dispute" />
              <el-option label="意外事故" value="accident" />
              <el-option label="财物失窃" value="theft" />
              <el-option label="其他事件" value="other" />
            </el-select>
          </div>

          <el-table :data="filteredEvents" style="width: 100%" v-loading="loading">
            <el-table-column prop="location" label="事件地点" min-width="200" />
            <el-table-column prop="type" label="事件类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getEventTypeTag(row.type)">{{ getEventTypeText(row.type) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="eventTime" label="事件时间" width="180" />
            <el-table-column prop="contact" label="联系方式" width="120" />
            <el-table-column prop="createdAt" label="上报时间" width="180" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button-group>
                  <el-button type="primary" link @click="handleViewEvent(row)">
                    <el-icon><View /></el-icon>查看
                  </el-button>
                  <el-button type="success" link @click="handleApproveEvent(row)">
                    <el-icon><Check /></el-icon>通过
                  </el-button>
                  <el-button type="danger" link @click="handleRejectEvent(row)">
                    <el-icon><Close /></el-icon>驳回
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

        <el-tab-pane label="已审核" name="reviewed">
          <div class="search-bar">
            <el-input
              v-model="reviewedSearchQuery"
              placeholder="搜索事件地点..."
              class="search-input"
              clearable
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-select v-model="reviewStatus" placeholder="审核状态" clearable>
              <el-option label="处理中" value="processing" />
              <el-option label="已解决" value="resolved" />
              <el-option label="已驳回" value="rejected" />
            </el-select>
            <el-select v-model="reviewedEventType" placeholder="事件类型" clearable>
              <el-option label="安全隐患" value="security" />
              <el-option label="矛盾纠纷" value="dispute" />
              <el-option label="意外事故" value="accident" />
              <el-option label="财物失窃" value="theft" />
              <el-option label="其他事件" value="other" />
            </el-select>
          </div>

          <el-table :data="filteredReviewedEvents" style="width: 100%" v-loading="loading">
            <el-table-column prop="location" label="事件地点" min-width="200" />
            <el-table-column prop="type" label="事件类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getEventTypeTag(row.type)">{{ getEventTypeText(row.type) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="eventTime" label="事件时间" width="180" />
            <el-table-column prop="contact" label="联系方式" width="120" />
            <el-table-column prop="updatedAt" label="审核时间" width="180" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusTag(row.status)">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button-group>
                  <el-button type="primary" link @click="handleViewEvent(row)">
                    <el-icon><View /></el-icon>查看
                  </el-button>
                  <el-button 
                    v-if="row.status === 'processing'"
                    type="success" 
                    link 
                    @click="handleCompleteEvent(row)"
                  >
                    <el-icon><Check /></el-icon>完成
                  </el-button>
                </el-button-group>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination">
            <el-pagination
              v-model:current-page="reviewedCurrentPage"
              v-model:page-size="reviewedPageSize"
              :total="reviewedTotal"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next"
              @size-change="handleReviewedSizeChange"
              @current-change="handleReviewedCurrentChange"
            />
          </div>
        </el-tab-pane>
      </el-tabs>

      <!-- 事件详情对话框 -->
      <el-dialog
        v-model="eventDialogVisible"
        title="事件详情"
        width="600px"
      >
        <div class="event-detail">
          <div class="detail-item">
            <span class="label">事件地点：</span>
            <span class="value">{{ currentEvent.location }}</span>
          </div>
          <div class="detail-item">
            <span class="label">事件类型：</span>
            <span class="value">
              <el-tag :type="getEventTypeTag(currentEvent.type)">
                {{ getEventTypeText(currentEvent.type) }}
              </el-tag>
            </span>
          </div>
          <div class="detail-item">
            <span class="label">事件时间：</span>
            <span class="value">{{ currentEvent.eventTime }}</span>
          </div>
          <div class="detail-item">
            <span class="label">联系方式：</span>
            <span class="value">{{ currentEvent.contact }}</span>
          </div>
          <div class="detail-item">
            <span class="label">上报时间：</span>
            <span class="value">{{ currentEvent.createdAt }}</span>
          </div>
          <div class="detail-item">
            <span class="label">事件描述：</span>
            <div class="value description">{{ currentEvent.description }}</div>
          </div>
          <div class="detail-item" v-if="currentEvent.images">
            <span class="label">相关图片：</span>
            <div class="value images">
              <el-image
                v-for="(img, index) in currentEvent.images.split(',')"
                :key="index"
                :src="img"
                :preview-src-list="currentEvent.images.split(',')"
                fit="cover"
                class="event-image"
              />
            </div>
          </div>
        </div>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="eventDialogVisible = false">关闭</el-button>
            <template v-if="currentEvent.status === 'pending'">
              <el-button type="success" @click="handleApproveEvent(currentEvent)">通过</el-button>
              <el-button type="danger" @click="handleRejectEvent(currentEvent)">驳回</el-button>
            </template>
            <template v-else-if="currentEvent.status === 'processing'">
              <el-button type="success" @click="handleCompleteEvent(currentEvent)">完成</el-button>
            </template>
          </span>
        </template>
      </el-dialog>

      <!-- 驳回原因对话框 -->
      <el-dialog
        v-model="rejectDialogVisible"
        title="驳回原因"
        width="500px"
      >
        <el-form
          ref="rejectFormRef"
          :model="rejectForm"
          :rules="rejectRules"
          label-width="80px"
        >
          <el-form-item label="驳回原因" prop="reason">
            <el-input
              v-model="rejectForm.reason"
              type="textarea"
              :rows="4"
              placeholder="请输入驳回原因"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="rejectDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="submitReject">确定</el-button>
          </span>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  View,
  Check,
  Close
} from '@element-plus/icons-vue'
import Sidebar from '@/components/Sidebar.vue'
import axios from 'axios'

// 状态变量
const activeTab = ref('pending')
const loading = ref(false)
const searchQuery = ref('')
const eventType = ref('')
const reviewedSearchQuery = ref('')
const reviewStatus = ref('')
const reviewedEventType = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const reviewedCurrentPage = ref(1)
const reviewedPageSize = ref(10)
const reviewedTotal = ref(0)

// 对话框状态
const eventDialogVisible = ref(false)
const rejectDialogVisible = ref(false)
const currentEvent = ref({})
const rejectForm = ref({
  reason: ''
})

// 表单验证规则
const rejectRules = {
  reason: [
    { required: true, message: '请输入驳回原因', trigger: 'blur' },
    { min: 5, max: 200, message: '长度在 5 到 200 个字符', trigger: 'blur' }
  ]
}

// 数据列表
const events = ref([])
const reviewedEvents = ref([])

// 获取待审核列表
const fetchPendingReports = async () => {
  try {
    loading.value = true
    const response = await axios.get('/api/reports', {
      params: {
        current: currentPage.value,
        size: pageSize.value,
        status: 'pending',
        type: eventType.value || undefined,
        search: searchQuery.value || undefined
      }
    })
    events.value = response.data.data.records
    total.value = response.data.data.total
  } catch (error) {
    console.error('获取待审核列表失败:', error)
    ElMessage.error('获取待审核列表失败')
  } finally {
    loading.value = false
  }
}

// 获取已审核列表
const fetchReviewedReports = async () => {
  try {
    loading.value = true
    const response = await axios.get('/api/reports', {
      params: {
        current: reviewedCurrentPage.value,
        size: reviewedPageSize.value,
        status: reviewStatus.value || undefined,
        type: reviewedEventType.value || undefined,
        search: reviewedSearchQuery.value || undefined
      }
    })
    reviewedEvents.value = response.data.data.records
    reviewedTotal.value = response.data.data.total
  } catch (error) {
    console.error('获取已审核列表失败:', error)
    ElMessage.error('获取已审核列表失败')
  } finally {
    loading.value = false
  }
}

// 计算属性
const filteredEvents = computed(() => events.value)
const filteredReviewedEvents = computed(() => reviewedEvents.value)

// 方法
const getEventTypeTag = (type) => {
  switch (type) {
    case 'security':
      return 'danger'
    case 'dispute':
      return 'warning'
    case 'accident':
      return 'warning'
    case 'theft':
      return 'danger'
    default:
      return 'info'
  }
}

const getEventTypeText = (type) => {
  switch (type) {
    case 'security':
      return '安全隐患'
    case 'dispute':
      return '矛盾纠纷'
    case 'accident':
      return '意外事故'
    case 'theft':
      return '财物失窃'
    default:
      return '其他事件'
  }
}

const getStatusTag = (status) => {
  switch (status) {
    case 'processing':
      return 'warning'
    case 'resolved':
      return 'success'
    case 'rejected':
      return 'danger'
    default:
      return 'info'
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 'processing':
      return '处理中'
    case 'resolved':
      return '已完成'
    case 'rejected':
      return '已驳回'
    default:
      return '待处理'
  }
}

const handleViewEvent = (event) => {
  currentEvent.value = event
  eventDialogVisible.value = true
}

const handleApproveEvent = async (event) => {
  try {
    await ElMessageBox.confirm('确定要通过该事件吗？', '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    
    loading.value = true
    const response = await axios.patch(`/api/reports/${event.id}/status`, {
      status: 'processing',
      updatedBy: 'admin' // 这里可以根据实际登录用户信息设置
    })

    if (response.data.code === 200) {
      ElMessage.success('事件已通过，状态更新为处理中')
      eventDialogVisible.value = false
      // 刷新列表
      await fetchPendingReports()
      await fetchReviewedReports()
    } else {
      throw new Error(response.data.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审核失败:', error)
      ElMessage.error(error.message || '审核失败，请稍后重试')
    }
  } finally {
    loading.value = false
  }
}

const handleRejectEvent = (event) => {
  currentEvent.value = event
  rejectForm.value = {
    reason: '',
    status: 'rejected',
    updatedBy: 'admin' // 这里可以根据实际登录用户信息设置
  }
  rejectDialogVisible.value = true
}

const submitReject = async () => {
  try {
    loading.value = true
    const response = await axios.patch(`/api/reports/${currentEvent.value.id}/status`, rejectForm.value)

    if (response.data.code === 200) {
      ElMessage.success('事件已驳回')
      rejectDialogVisible.value = false
      eventDialogVisible.value = false
      // 刷新列表
      await fetchPendingReports()
      await fetchReviewedReports()
    } else {
      throw new Error(response.data.message || '操作失败')
    }
  } catch (error) {
    console.error('驳回失败:', error)
    ElMessage.error(error.message || '驳回失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 添加状态更新方法
const updateEventStatus = async (eventId, status, reason = '') => {
  try {
    loading.value = true
    const response = await axios.patch(`/api/reports/${eventId}/status`, {
      status,
      rejectReason: reason,
      updatedBy: 'admin' // 这里可以根据实际登录用户信息设置
    })

    if (response.data.code === 200) {
      ElMessage.success('状态更新成功')
      // 刷新列表
      await fetchPendingReports()
      await fetchReviewedReports()
      return true
    } else {
      throw new Error(response.data.message || '操作失败')
    }
  } catch (error) {
    console.error('状态更新失败:', error)
    ElMessage.error(error.message || '状态更新失败，请稍后重试')
    return false
  } finally {
    loading.value = false
  }
}

// 添加状态变更确认方法
const confirmStatusChange = async (event, newStatus, confirmMessage) => {
  try {
    await ElMessageBox.confirm(confirmMessage, '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    
    const success = await updateEventStatus(event.id, newStatus)
    if (success) {
      eventDialogVisible.value = false
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('状态变更失败:', error)
      ElMessage.error('操作失败，请稍后重试')
    }
  }
}

// 修改状态变更处理方法
const handleStatusChange = async (event, newStatus) => {
  const statusConfig = {
    processing: {
      message: '确定要将该事件状态更新为"处理中"吗？',
      successMessage: '事件状态已更新为处理中'
    },
    resolved: {
      message: '确定要将该事件状态更新为"已完成"吗？',
      successMessage: '事件状态已更新为已完成'
    },
    rejected: {
      message: '确定要将该事件状态更新为"已驳回"吗？',
      successMessage: '事件状态已更新为已驳回'
    }
  }

  const config = statusConfig[newStatus]
  if (!config) {
    ElMessage.error('无效的状态值')
    return
  }

  await confirmStatusChange(event, newStatus, config.message)
}

// 添加完成事件处理方法
const handleCompleteEvent = async (event) => {
  try {
    await ElMessageBox.confirm('确定要将该事件标记为已完成吗？', '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    
    loading.value = true
    const response = await axios.patch(`/api/reports/${event.id}/status`, {
      status: 'resolved',
      updatedBy: 'admin' // 这里可以根据实际登录用户信息设置
    })

    if (response.data.code === 200) {
      ElMessage.success('事件已标记为已完成')
      eventDialogVisible.value = false
      // 刷新列表
      await fetchPendingReports()
      await fetchReviewedReports()
    } else {
      throw new Error(response.data.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('标记完成失败:', error)
      ElMessage.error(error.message || '操作失败，请稍后重试')
    }
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (val) => {
  pageSize.value = val
  fetchPendingReports()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchPendingReports()
}

const handleReviewedSizeChange = (val) => {
  reviewedPageSize.value = val
  fetchReviewedReports()
}

const handleReviewedCurrentChange = (val) => {
  reviewedCurrentPage.value = val
  fetchReviewedReports()
}

// 监听筛选条件变化
watch([searchQuery, eventType], () => {
  currentPage.value = 1
  fetchPendingReports()
})

watch([reviewedSearchQuery, reviewStatus, reviewedEventType], () => {
  reviewedCurrentPage.value = 1
  fetchReviewedReports()
})

// 初始化
onMounted(() => {
  fetchPendingReports()
  fetchReviewedReports()
})
</script>

<style lang="scss" scoped>
.page-container {
  display: flex;
  min-height: 100vh;
  background: #f5f7fa;
}

.report-review-view {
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

.event-detail {
  .detail-item {
    margin-bottom: 16px;
    display: flex;
    align-items: flex-start;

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
}
</style> 