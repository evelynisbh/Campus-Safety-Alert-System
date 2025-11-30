<template>
  <div class="page-container">
    <Sidebar />
    <div class="subscription-view">
      <div class="subscription-container">
        <h2 class="page-title">Alert Subscription</h2>
        <p class="page-desc">订阅您关注的区域和类型的警情信息，及时接收预警通知</p>

        <div class="subscription-form">
          <el-form
            ref="formRef"
            :model="formData"
            :rules="rules"
            label-position="top"
            class="form-content"
          >
            <!-- 订阅区域 -->
            <el-form-item label="订阅区域" prop="areas">
              <el-select
                v-model="formData.areas"
                multiple
                collapse-tags
                collapse-tags-tooltip
                placeholder="请选择需要订阅的区域"
                class="w-full"
              >
                <el-option
                  v-for="area in areaOptions"
                  :key="area.value"
                  :label="area.label"
                  :value="area.value"
                />
              </el-select>
            </el-form-item>

            <!-- 警情类型 -->
            <el-form-item label="警情类型" prop="types">
              <el-select
                v-model="formData.types"
                multiple
                collapse-tags
                collapse-tags-tooltip
                placeholder="请选择需要订阅的警情类型"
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

            <!-- 订阅时间 -->
            <el-form-item label="订阅时间" prop="timeRange">
              <div class="time-range-container">
                <el-time-select
                  v-model="formData.startTime"
                  placeholder="开始时间"
                  start="00:00"
                  step="01:00"
                  end="23:00"
                  format="HH:mm"
                  class="time-select"
                  clearable
                />
                <span class="time-separator">至</span>
                <el-time-select
                  v-model="formData.endTime"
                  placeholder="结束时间"
                  start="00:00"
                  step="01:00"
                  end="23:00"
                  format="HH:mm" 
                  class="time-select"
                  clearable
                  :min-time="formData.startTime"
                />
              </div>
            </el-form-item>

            <!-- 接收邮箱 -->
            <el-form-item label="接收邮箱" prop="email">
              <el-input
                v-model="formData.email"
                placeholder="请输入接收预警通知的邮箱地址"
                class="w-full"
              >
                <template #prefix>
                  <el-icon><Message /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <!-- 订阅说明 -->
            <div class="subscription-tips">
              <el-alert
                title="订阅说明"
                type="info"
                :closable="false"
                show-icon
              >
                <template #default>
                  <p>1. 系统将在您订阅的时间范围内，实时推送选定区域的警情信息</p>
                  <p>2. 预警通知将通过邮件发送，请确保邮箱地址正确</p>
                  <p>3. 您可以随时修改订阅设置或取消订阅</p>
                </template>
              </el-alert>
            </div>

            <!-- 提交按钮 -->
            <div class="form-actions">
              <el-button type="primary" @click="handleSubmit" :loading="submitting">
                保存订阅
              </el-button>
              <el-button @click="handleReset">重置</el-button>
              <el-button type="info" @click="showSubscriptionHistory">
                <el-icon><Document /></el-icon>订阅历史
              </el-button>
            </div>
          </el-form>
        </div>

        <!-- 当前订阅信息 -->
        <div class="current-subscription" v-if="currentSubscription">
          <h3>当前订阅</h3>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="订阅区域">
              {{ formatAreas(currentSubscription.areas) }}
            </el-descriptions-item>
            <el-descriptions-item label="警情类型">
              {{ formatTypes(currentSubscription.types) }}
            </el-descriptions-item>
            <el-descriptions-item label="订阅时间">
              {{ formatTimeRange(currentSubscription.startTime, currentSubscription.endTime) }}
            </el-descriptions-item>
            <el-descriptions-item label="接收邮箱">
              {{ currentSubscription.email }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
        
        <!-- 管理员查看所有订阅列表 -->
        <div class="admin-subscriptions" v-if="isAdmin && subscriptionList.length > 0">
          <h3>所有用户订阅列表</h3>
          <el-table :data="subscriptionList" stripe style="width: 100%" v-loading="loading">
            <el-table-column prop="userId" label="用户ID" width="100" />
            <el-table-column label="订阅区域" min-width="180">
              <template #default="scope">
                {{ formatAreas(scope.row.areas) }}
              </template>
            </el-table-column>
            <el-table-column label="警情类型" min-width="180">
              <template #default="scope">
                {{ formatTypes(scope.row.types) }}
              </template>
            </el-table-column>
            <el-table-column label="订阅时间" min-width="180">
              <template #default="scope">
                {{ formatTimeRange(scope.row.startTime, scope.row.endTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="email" label="接收邮箱" min-width="180" />
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="scope">
                <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">删除</el-button>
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
      </div>
    </div>

    <!-- 在页面底部添加订阅历史对话框 -->
    <el-dialog
      v-model="historyDialogVisible"
      title="订阅历史记录"
      width="800px"
      destroy-on-close
    >
      <div v-loading="historyLoading">
        <el-empty v-if="!userSubscriptionHistory || userSubscriptionHistory.length === 0" description="暂无订阅历史">
          <template #image>
            <el-icon style="font-size: 60px; color: #909399;"><Document /></el-icon>
          </template>
          <template #description>
            <p>您还没有订阅历史记录</p>
            <p class="empty-tip">保存订阅后会自动创建历史记录</p>
          </template>
        </el-empty>
        <el-timeline v-else>
          <el-timeline-item
            v-for="(sub, index) in userSubscriptionHistory"
            :key="sub.id || index"
            :timestamp="formatCreateTime(sub.createTime) || sub.savedAt || '未知时间'"
            :type="index === 0 ? 'primary' : ''"
          >
            <el-card class="history-card">
              <template #header>
                <div class="history-card-header">
                  <span>{{ index === 0 ? '当前订阅' : `历史订阅 #${userSubscriptionHistory.length - index}` }}</span>
                  <div>
                    <el-tag v-if="index === 0" type="success" size="small">最新</el-tag>
                    <el-tag v-if="sub.isLocalOnly" type="info" size="small">本地</el-tag>
                  </div>
                </div>
              </template>
              <div class="history-content">
                <el-descriptions :column="1" border size="small">
                  <el-descriptions-item label="订阅区域">
                    {{ formatAreas(sub.areas) }}
                  </el-descriptions-item>
                  <el-descriptions-item label="警情类型">
                    {{ formatTypes(sub.types) }}
                  </el-descriptions-item>
                  <el-descriptions-item label="订阅时间">
                    {{ formatTimeRange(sub.startTime, sub.endTime) }}
                  </el-descriptions-item>
                  <el-descriptions-item label="接收邮箱">
                    {{ sub.email }}
                  </el-descriptions-item>
                  <el-descriptions-item label="创建时间">
                    {{ formatCreateTime(sub.createTime) || sub.savedAt || '未知时间' }}
                  </el-descriptions-item>
                  <el-descriptions-item v-if="sub.savedAt && sub.savedAt !== formatCreateTime(sub.createTime)" label="本地保存时间">
                    {{ sub.savedAt }}
                  </el-descriptions-item>
                </el-descriptions>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, onUnmounted } from 'vue'
import { Message, Document } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Sidebar from '@/components/Sidebar.vue'
import axios from 'axios'

const API_BASE_URL = ''

// 创建axios实例
const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 添加请求拦截器，自动添加token
api.interceptors.request.use(
  config => {
    // 记录请求URL
    console.log('请求URL:', config.baseURL + config.url);
    
    const token = localStorage.getItem('token')
    if (token) {
      // 检查token是否已经包含Bearer前缀
      if (token.startsWith('Bearer ')) {
        console.log('拦截器添加已格式化的token')
        config.headers['Authorization'] = token
      } else {
        console.log('拦截器添加Bearer前缀')
        config.headers['Authorization'] = `Bearer ${token}`
      }
    } else {
      console.warn('拦截器未找到token')
    }
    return config
  },
  error => {
    console.error('请求拦截器错误:', error)
    return Promise.reject(error)
  }
)

// 添加响应拦截器，处理常见错误
api.interceptors.response.use(
  response => {
    return response
  },
  error => {
    console.error('API响应错误:', error)
    if (error.response) {
      if (error.response.status === 401) {
        console.warn('接收到401未授权响应')
        // 可以在这里添加重定向到登录页的逻辑
      }
    }
    return Promise.reject(error)
  }
)

const formRef = ref(null)
const submitting = ref(false)
const loading = ref(false)

// 当前用户信息
const userInfo = ref(null)
const isAdmin = computed(() => userInfo.value?.role === 'ADMIN')

// 表单数据
const formData = reactive({
  areas: [],
  types: [],
  startTime: '',
  endTime: '',
  email: ''
})

// 当前订阅信息
const currentSubscription = ref(null)

// 订阅列表（仅管理员可见）
const subscriptionList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 区域选项
const areaOptions = [
  { value: 'center_city', label: '中心城区' },
  { value: 'north_philly', label: '北费城' },
  { value: 'south_philly', label: '南费城' },
  { value: 'west_philly', label: '西费城' },
  { value: 'east_philly', label: '东费城' }
]

// 警情类型选项
const typeOptions = [
  { value: 'violent_crime', label: '暴力犯罪' },
  { value: 'property_crime', label: '财产犯罪' },
  { value: 'drug_crime', label: '毒品犯罪' },
  { value: 'traffic_crime', label: '交通违法' },
  { value: 'other_crime', label: '其他犯罪' }
]

// 表单验证规则
const rules = {
  areas: [
    { required: true, message: '请选择至少一个订阅区域', trigger: 'change' }
  ],
  types: [
    { required: true, message: '请选择至少一个警情类型', trigger: 'change' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' }
  ],
  email: [
    { required: true, message: '请输入接收邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

// 格式化区域显示
const formatAreas = (areas) => {
  if (!areas) return '';
  
  // 如果是字符串，先转换成数组
  const areaArray = typeof areas === 'string' ? areas.split(',') : areas;
  
  return areaArray.map(area => areaOptions.find(opt => opt.value === area)?.label || area).join('、')
}

// 格式化类型显示
const formatTypes = (types) => {
  if (!types) return '';
  
  // 如果是字符串，先转换成数组
  const typeArray = typeof types === 'string' ? types.split(',') : types;
  
  return typeArray.map(type => typeOptions.find(opt => opt.value === type)?.label || type).join('、')
}

// 格式化时间范围显示
const formatTimeRange = (startTime, endTime) => {
  if (!startTime || !endTime) return '';
  
  // 处理数组格式
  if (Array.isArray(startTime) && startTime.length >= 2) {
    const startHours = startTime[0].toString().padStart(2, '0');
    const startMinutes = startTime[1].toString().padStart(2, '0');
    startTime = `${startHours}:${startMinutes}`;
  }
  
  if (Array.isArray(endTime) && endTime.length >= 2) {
    const endHours = endTime[0].toString().padStart(2, '0');
    const endMinutes = endTime[1].toString().padStart(2, '0');
    endTime = `${endHours}:${endMinutes}`;
  }
  
  // 简单地连接两个时间字符串
  return `${startTime} - ${endTime}`;
}

// 获取用户信息
const getUserInfo = () => {
  try {
    const userDataStr = localStorage.getItem('user');
    console.log('从localStorage获取用户信息字符串:', userDataStr ? '存在' : '不存在');
    
    if (userDataStr) {
      try {
        userInfo.value = JSON.parse(userDataStr);
        console.log('解析后的用户信息:', {
          id: userInfo.value.id,
          username: userInfo.value.username,
          role: userInfo.value.role,
          realName: userInfo.value.realName
        });
        
        if (!userInfo.value.id) {
          console.warn('警告: 解析的用户信息中没有ID');
        }
        if (!userInfo.value.role) {
          console.warn('警告: 解析的用户信息中没有role');
        }
      } catch (parseError) {
        console.error('解析用户信息JSON失败:', parseError);
      }
    } else {
      console.warn('用户未登录或登录信息已过期');
      ElMessage.warning('请先登录');
    }
  } catch (error) {
    console.error('获取用户信息失败:', error);
  }
}

// 获取当前用户的订阅
const fetchCurrentUserSubscription = async () => {
  try {
    loading.value = true;
    
    // 先检查token是否存在
    const token = localStorage.getItem('token');
    if (!token) {
      console.error('Token不存在，请重新登录');
      ElMessage.error('未登录或登录已过期，请重新登录');
      loading.value = false;
      return;
    }
    
    console.log('使用token:', token.substring(0, 10) + '...');
    
    // 显式添加认证头（确保不重复添加Bearer前缀）
    let authHeader;
    if (token.startsWith('Bearer ')) {
      authHeader = token;
    } else {
      authHeader = `Bearer ${token}`;
    }
    
    // 记录当前用户信息
    console.log('当前用户ID:', userInfo.value?.id);
    console.log('当前用户角色:', userInfo.value?.role);
    
    // 注意: 直接访问/api路径，因为application.yml中已经设置了context-path: /api
    const url = '/api/alert-subscriptions/current';
    console.log('获取当前订阅 - 请求URL:', url);
    
    const response = await axios.get(url, {
      headers: {
        'Authorization': authHeader,
        'Content-Type': 'application/json'
      },
      timeout: 10000
    });
    
    console.log('获取订阅响应:', response.data);
    
    if (response.data.code === 200 && response.data.data) {
      currentSubscription.value = response.data.data;
      console.log('当前订阅信息:', currentSubscription.value);
      
      // 填充表单数据，便于编辑 - 修改为使用单独的开始和结束时间
      if (currentSubscription.value) {
        formData.areas = Array.isArray(currentSubscription.value.areas) 
          ? currentSubscription.value.areas 
          : currentSubscription.value.areas.split(',');
          
        formData.types = Array.isArray(currentSubscription.value.types)
          ? currentSubscription.value.types
          : currentSubscription.value.types.split(',');
          
        // 处理后端返回的时间格式，确保转换为字符串
        // 统一函数处理时间格式转换
        const convertTimeFormat = (timeValue) => {
          if (Array.isArray(timeValue) && timeValue.length >= 2) {
            // 转换[hours, minutes]格式为"HH:mm"格式
            const hours = timeValue[0].toString().padStart(2, '0');
            const minutes = timeValue[1].toString().padStart(2, '0');
            return `${hours}:${minutes}`;
          } else if (typeof timeValue === 'string') {
            return timeValue;
          }
          return '';
        };
        
        formData.startTime = convertTimeFormat(currentSubscription.value.startTime);
        formData.endTime = convertTimeFormat(currentSubscription.value.endTime);
        
        formData.email = currentSubscription.value.email || '';
        
        console.log('表单数据已填充', {
          areas: formData.areas,
          types: formData.types,
          startTime: formData.startTime,
          endTime: formData.endTime,
          email: formData.email
        });
      }
    } else {
      console.log('未找到当前用户的订阅信息');
    }
  } catch (error) {
    console.error('获取订阅失败:', error);
    
    // 检查是否是404错误
    if (error.response && error.response.status === 404) {
      console.log('API路径不存在，请检查后端路径配置');
      ElMessage.error('API路径不存在，请联系管理员');
    } else if (error.response && error.response.status === 401) {
      console.log('认证失败，可能是token已过期');
      ElMessage.error('登录已过期，请重新登录');
    } else {
      ElMessage.error('获取订阅信息失败');
    }
    
    if (error.response) {
      console.error('错误响应状态:', error.response.status);
      console.error('错误响应数据:', error.response.data);
    }
  } finally {
    loading.value = false;
  }
}

// 获取所有订阅（仅管理员）
const fetchAllSubscriptions = async () => {
  if (!isAdmin.value) return;
  
  try {
    loading.value = true;
    
    // 先检查token是否存在
    const token = localStorage.getItem('token');
    if (!token) {
      console.error('Token不存在，请重新登录');
      ElMessage.error('未登录或登录已过期，请重新登录');
      loading.value = false;
      return;
    }
    
    // 处理认证头
    let authHeader;
    if (token.startsWith('Bearer ')) {
      authHeader = token;
    } else {
      authHeader = `Bearer ${token}`;
    }
    
    const response = await axios.get('/api/alert-subscriptions', {
      params: {
        current: currentPage.value,
        size: pageSize.value
      },
      headers: {
        'Authorization': authHeader,
        'Content-Type': 'application/json'
      },
      timeout: 10000
    });
    
    if (response.data.code === 200) {
      subscriptionList.value = response.data.data.records;
      total.value = response.data.data.total;
    }
  } catch (error) {
    console.error('获取订阅列表失败:', error);
    
    // 检查是否是404错误
    if (error.response && error.response.status === 404) {
      console.log('API路径不存在，请检查后端路径配置');
      ElMessage.error('API路径不存在，请联系管理员');
    } else if (error.response && error.response.status === 401) {
      console.log('认证失败，可能是token已过期');
      ElMessage.error('登录已过期，请重新登录');
    } else {
      ElMessage.error('获取订阅列表失败');
    }
  } finally {
    loading.value = false;
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return;
  
  try {
    await formRef.value.validate();
    submitting.value = true;
    
    // 先检查token是否存在
    const token = localStorage.getItem('token');
    if (!token) {
      console.error('Token不存在，请重新登录');
      ElMessage.error('未登录或登录已过期，请重新登录');
      submitting.value = false;
      return;
    }
    
    console.log('提交订阅 - 使用token:', token.substring(0, 10) + '...');
    
    // 处理认证头
    let authHeader;
    if (token.startsWith('Bearer ')) {
      authHeader = token;
    } else {
      authHeader = `Bearer ${token}`;
    }
    
    // 准备数据 - 修改为使用单独的开始和结束时间
    const submitData = {
      areas: Array.isArray(formData.areas) ? formData.areas.join(',') : formData.areas,
      types: Array.isArray(formData.types) ? formData.types.join(',') : formData.types,
      startTime: formData.startTime,
      endTime: formData.endTime,
      email: formData.email
    };
    
    console.log('提交的订阅数据:', submitData);
    
    let response;
    
    // 添加认证头
    const requestConfig = {
      headers: {
        'Authorization': authHeader,
        'Content-Type': 'application/json'
      },
      timeout: 10000
    };
    
    console.log('请求配置:', requestConfig.headers);
    
    try {
      if (currentSubscription.value) {
        // 更新订阅
        console.log(`正在更新订阅 ID: ${currentSubscription.value.id}`);
        const url = `/api/alert-subscriptions/${currentSubscription.value.id}`;
        console.log('PUT 请求URL:', url);
        response = await axios.put(url, submitData, requestConfig);
      } else {
        // 创建订阅
        console.log('正在创建新订阅');
        const url = '/api/alert-subscriptions';
        console.log('POST 请求URL:', url);
        response = await axios.post(url, submitData, requestConfig);
      }
      
      console.log('服务器响应:', response.data);
      
      if (response.data.code === 200) {
        ElMessage.success('订阅设置已保存');
        
        // 保存到本地存储
        // 创建一个包含更多上下文信息的订阅记录对象
        const subscriptionRecord = {
          ...submitData,
          id: currentSubscription.value?.id || Date.now(), // 使用后端ID或者时间戳作为唯一标识
          userId: userInfo.value?.id,
          createTime: new Date().toISOString(), // 使用ISO格式的当前时间
          isLocalOnly: false // 标记这不是仅本地存储的记录
        };
        
        // 添加到本地存储
        saveSubscriptionToLocalStorage(subscriptionRecord);
        
        // 重新获取订阅信息
        await fetchCurrentUserSubscription();
        
        // 如果是管理员，刷新列表
        if (isAdmin.value) {
          await fetchAllSubscriptions();
        }
      } else {
        console.error('服务器返回非成功状态码:', response.data);
        ElMessage.error(response.data.message || '保存失败');
      }
    } catch (requestError) {
      console.error('API请求失败:', requestError);
      if (requestError.response) {
        console.error('错误响应状态:', requestError.response.status);
        console.error('错误响应数据:', requestError.response.data);
      }
      throw requestError; // 重新抛出以便外层catch捕获
    }
  } catch (error) {
    console.error('保存订阅失败:', error);
    
    // 检查是否是404错误
    if (error.response && error.response.status === 404) {
      console.log('API路径不存在，请检查后端路径配置');
      ElMessage.error('API路径不存在，请联系管理员');
    } else if (error.response && error.response.status === 401) {
      console.log('认证失败，可能是token已过期');
      ElMessage.error('登录已过期，请重新登录');
    } else if (error.response && error.response.status === 400) {
      console.log('请求参数错误:', error.response.data);
      ElMessage.error(error.response.data.message || '请求参数错误');
    } else {
      ElMessage.error(error.response?.data?.message || '保存订阅失败');
    }
  } finally {
    submitting.value = false;
  }
}

// 重置表单
const handleReset = () => {
  if (!formRef.value) return;
  formRef.value.resetFields();
}

// 删除订阅
const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该订阅吗？删除后将无法恢复。', '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    });
    
    // 先检查token是否存在
    const token = localStorage.getItem('token');
    if (!token) {
      console.error('Token不存在，请重新登录');
      ElMessage.error('未登录或登录已过期，请重新登录');
      return;
    }
    
    // 处理认证头
    let authHeader;
    if (token.startsWith('Bearer ')) {
      authHeader = token;
    } else {
      authHeader = `Bearer ${token}`;
    }
    
    loading.value = true;
    const response = await axios.delete(`/api/alert-subscriptions/${id}`, {
      headers: {
        'Authorization': authHeader,
        'Content-Type': 'application/json'
      },
      timeout: 10000
    });
    
    if (response.data.code === 200) {
      ElMessage.success('删除成功');
      
      // 如果删除的是当前用户的订阅，需要刷新当前订阅
      if (currentSubscription.value && currentSubscription.value.id === id) {
        currentSubscription.value = null;
        handleReset();
      }
      
      // 更新列表
      if (isAdmin.value) {
        await fetchAllSubscriptions();
      }
    } else {
      ElMessage.error(response.data.message || '删除失败');
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除订阅失败:', error);
      
      // 检查是否是404错误
      if (error.response && error.response.status === 404) {
        console.log('API路径不存在，请检查后端路径配置');
        ElMessage.error('API路径不存在，请联系管理员');
      } else if (error.response && error.response.status === 401) {
        console.log('认证失败，可能是token已过期');
        ElMessage.error('登录已过期，请重新登录');
      } else {
        ElMessage.error(error.response?.data?.message || '删除订阅失败');
      }
    }
  } finally {
    loading.value = false;
  }
}

// 分页相关
const handleSizeChange = (val) => {
  pageSize.value = val;
  fetchAllSubscriptions();
}

const handleCurrentChange = (val) => {
  currentPage.value = val;
  fetchAllSubscriptions();
}

// 添加新的变量
const historyDialogVisible = ref(false)
const historyLoading = ref(false)
const userSubscriptionHistory = ref([])

// 格式化创建时间
const formatCreateTime = (dateValue) => {
  // 处理数组格式
  if (Array.isArray(dateValue) && dateValue.length >= 6) {
    try {
      const [year, month, day, hour, minute, second] = dateValue;
      // 创建Date对象 (月份需要减1，因为JavaScript中月份是0-11)
      const date = new Date(year, month - 1, day, hour, minute, second);
      
      if (isNaN(date.getTime())) {
        return '';
      }
      
      // 格式化为 YYYY-MM-DD HH:MM:SS
      const formattedYear = date.getFullYear();
      const formattedMonth = String(date.getMonth() + 1).padStart(2, '0');
      const formattedDay = String(date.getDate()).padStart(2, '0');
      const formattedHour = String(date.getHours()).padStart(2, '0');
      const formattedMinute = String(date.getMinutes()).padStart(2, '0');
      const formattedSecond = String(date.getSeconds()).padStart(2, '0');
      
      return `${formattedYear}-${formattedMonth}-${formattedDay} ${formattedHour}:${formattedMinute}:${formattedSecond}`;
    } catch (error) {
      console.error('日期格式化错误:', error);
      return '';
    }
  }
  
  // 处理字符串格式 (如果后端直接返回格式化好的字符串)
  if (typeof dateValue === 'string' && dateValue) {
    return dateValue;
  }
  
  // 处理时间戳格式
  if (typeof dateValue === 'number') {
    try {
      const date = new Date(dateValue);
      if (!isNaN(date.getTime())) {
        return date.toLocaleString();
      }
    } catch (e) {}
  }
  
  return '';
}

// 添加本地存储相关函数
// 保存订阅记录到localStorage
const saveSubscriptionToLocalStorage = (subscription) => {
  try {
    // 获取已有的历史记录
    const historyKey = `subscription_history_${userInfo.value?.id}`;
    let history = [];
    
    try {
      const existingHistory = localStorage.getItem(historyKey);
      if (existingHistory) {
        history = JSON.parse(existingHistory);
        if (!Array.isArray(history)) {
          history = [];
        }
      }
    } catch (e) {
      console.warn('读取本地历史记录失败，将创建新的历史记录', e);
      history = [];
    }
    
    // 将当前订阅添加到历史记录的开头
    history.unshift({
      ...subscription,
      savedAt: new Date().toISOString() // 添加本地保存时间
    });
    
    // 保留最近的20条记录
    if (history.length > 20) {
      history = history.slice(0, 20);
    }
    
    // 保存回localStorage
    localStorage.setItem(historyKey, JSON.stringify(history));
    console.log('订阅历史已保存到本地存储，共', history.length, '条记录');
    
  } catch (error) {
    console.error('保存订阅历史到本地存储失败:', error);
  }
}

// 从localStorage获取订阅历史
const getSubscriptionHistoryFromLocalStorage = () => {
  try {
    const historyKey = `subscription_history_${userInfo.value?.id}`;
    const historyStr = localStorage.getItem(historyKey);
    
    if (historyStr) {
      const history = JSON.parse(historyStr);
      if (Array.isArray(history)) {
        console.log('从本地存储获取到', history.length, '条订阅历史记录');
        return history;
      }
    }
  } catch (error) {
    console.error('从本地存储获取订阅历史失败:', error);
  }
  
  return [];
}

// 修改fetchUserSubscriptionHistory函数，优先使用本地存储的历史记录
const fetchUserSubscriptionHistory = async () => {
  if (!userInfo.value?.id) {
    console.warn('用户未登录，无法获取订阅历史');
    ElMessage.warning('请先登录');
    return;
  }
  
  try {
    historyLoading.value = true;
    
    // 首先从本地存储获取历史记录
    const localHistory = getSubscriptionHistoryFromLocalStorage();
    
    if (localHistory.length > 0) {
      console.log('使用本地存储的订阅历史');
      userSubscriptionHistory.value = localHistory;
      
      // 如果当前有订阅但不在本地历史中，添加到历史
      if (currentSubscription.value) {
        const currentId = currentSubscription.value.id;
        const existsInHistory = localHistory.some(item => item.id === currentId);
        
        if (!existsInHistory) {
          console.log('当前订阅不在本地历史中，将其添加到历史');
          // 格式化当前订阅以适应本地存储格式
          const formattedSubscription = {
            ...currentSubscription.value,
            savedAt: new Date().toISOString()
          };
          
          // 添加到历史并保存
          userSubscriptionHistory.value.unshift(formattedSubscription);
          saveSubscriptionToLocalStorage(formattedSubscription);
        }
      }
      
      historyLoading.value = false;
      return;
    }
    
    // 如果本地没有历史记录，尝试从API获取
    console.log('本地无历史记录，尝试从API获取...');
    
    // 获取token
    const token = localStorage.getItem('token');
    if (!token) {
      console.error('Token不存在，请重新登录');
      ElMessage.error('未登录或登录已过期，请重新登录');
      historyLoading.value = false;
      return;
    }
    
    // 处理认证头
    let authHeader;
    if (token.startsWith('Bearer ')) {
      authHeader = token;
    } else {
      authHeader = `Bearer ${token}`;
    }
    
    console.log('获取用户订阅历史...');
    
    try {
      // 使用用户ID构建订阅历史API路径
      const userId = userInfo.value.id;
      const url = `/api/alert-subscriptions/user/${userId}`;
      console.log('获取用户订阅历史URL:', url);
      
      const response = await axios.get(url, {
        headers: {
          'Authorization': authHeader,
          'Content-Type': 'application/json'
        },
        timeout: 10000
      });
      
      console.log('订阅历史响应:', response.data);
      
      if (response.data.code === 200 && Array.isArray(response.data.data)) {
        // 将订阅历史按创建时间从新到旧排序
        const apiHistory = response.data.data.sort((a, b) => {
          // 如果是数组形式的日期，需要先转换为Date对象再比较
          if (Array.isArray(a.createTime) && Array.isArray(b.createTime)) {
            const dateA = new Date(
              a.createTime[0], a.createTime[1] - 1, a.createTime[2], 
              a.createTime[3], a.createTime[4], a.createTime[5]
            );
            const dateB = new Date(
              b.createTime[0], b.createTime[1] - 1, b.createTime[2], 
              b.createTime[3], b.createTime[4], b.createTime[5]
            );
            return dateB - dateA; // 从新到旧排序
          }
          // 如果不是数组，可能是字符串或其他格式
          return 0;
        });
        
        // 为每条记录添加isLocalOnly标志，表示这不是仅本地存储的记录
        const enhancedApiHistory = apiHistory.map(item => ({
          ...item,
          isLocalOnly: false
        }));
        
        userSubscriptionHistory.value = enhancedApiHistory;
        console.log('从API获取了', enhancedApiHistory.length, '条历史记录');
        
        // 将API历史保存到本地存储
        enhancedApiHistory.forEach(subscription => {
          saveSubscriptionToLocalStorage(subscription);
        });
      } else {
        // 后备方案：如果API返回错误或格式不匹配，使用当前订阅作为唯一的历史记录
        console.warn('获取订阅历史失败或数据格式错误，使用当前订阅作为历史');
        if (currentSubscription.value) {
          const subscription = {
            ...currentSubscription.value,
            savedAt: new Date().toISOString(),
            isLocalOnly: true
          };
          userSubscriptionHistory.value = [subscription];
          saveSubscriptionToLocalStorage(subscription);
        } else {
          userSubscriptionHistory.value = [];
        }
      }
    } catch (apiError) {
      console.error('API请求失败:', apiError);
      
      // 后备方案：如果API不存在，使用当前订阅
      if (currentSubscription.value) {
        console.log('API不可用，使用当前订阅作为历史');
        const subscription = {
          ...currentSubscription.value,
          savedAt: new Date().toISOString(),
          isLocalOnly: true
        };
        userSubscriptionHistory.value = [subscription];
        saveSubscriptionToLocalStorage(subscription);
      } else {
        userSubscriptionHistory.value = [];
        ElMessage.warning('暂无订阅记录');
      }
    }
  } catch (error) {
    console.error('获取订阅历史失败:', error);
    userSubscriptionHistory.value = [];
    ElMessage.error('获取订阅历史失败');
  } finally {
    historyLoading.value = false;
  }
}

// 显示订阅历史对话框
const showSubscriptionHistory = async () => {
  historyDialogVisible.value = true;
  await fetchUserSubscriptionHistory();
}

onMounted(() => {
  console.log('Settings组件已挂载');
  // 检查token
  const token = localStorage.getItem('token');
  if (token) {
    console.log('当前token存在，长度:', token.length);
    console.log('token前缀:', token.substring(0, 15) + '...');
    
    // 检查是否有重复的Bearer前缀
    if (token.startsWith('Bearer ')) {
      console.log('token已包含Bearer前缀');
      // 检查是否有两个Bearer
      if (token.indexOf('Bearer', 7) !== -1) {
        console.warn('警告: token包含多个Bearer前缀，这可能导致认证问题');
        // 修复token
        const fixedToken = token.replace(/Bearer\s+Bearer\s+/, 'Bearer ');
        console.log('修复后token前缀:', fixedToken.substring(0, 15) + '...');
        localStorage.setItem('token', fixedToken);
        console.log('已自动修复token格式');
      }
    } else {
      console.log('token不包含Bearer前缀');
    }
  } else {
    console.warn('警告: token不存在，API请求可能会失败');
    ElMessage.warning('未检测到登录凭证，请重新登录');
    // 可以考虑跳转到登录页
    // router.push('/login');
    return;
  }
  
  console.log('获取用户信息...');
  getUserInfo();
  
  // 检查是否成功获取用户信息
  if (!userInfo.value || !userInfo.value.id) {
    console.warn('警告: 无法获取有效的用户信息');
    ElMessage.warning('用户信息无效，请重新登录');
    return;
  }
  
  console.log('开始获取订阅信息...');
  fetchCurrentUserSubscription();
  
  // 如果是管理员，获取所有订阅记录
  if (isAdmin.value) {
    console.log('当前用户是管理员，获取所有订阅记录...');
    fetchAllSubscriptions();
  }
  
  // 打印API请求路径信息
  console.log('后端API请求路径: /api/alert-subscriptions/current');
  
  // 添加全局事件监听，用于修复时间选择器可能的弹窗问题
  const handleDocumentClick = (e) => {
    // 检查点击是否在时间选择器弹窗外部
    const poppers = document.querySelectorAll('.el-picker__popper');
    if (poppers.length > 0) {
      let clickedInPopper = false;
      poppers.forEach(popper => {
        if (popper.contains(e.target)) {
          clickedInPopper = true;
        }
      });
      
      // 如果点击在所有弹窗外部，手动关闭所有弹窗
      if (!clickedInPopper && !e.target.classList.contains('el-input__inner')) {
        const timePickerInputs = document.querySelectorAll('.el-time-picker .el-input__inner');
        timePickerInputs.forEach(input => {
          // 通过编程方式触发blur事件来关闭弹窗
          input.blur();
        });
      }
    }
  };
  
  // 添加事件监听器并存储引用以便后续清理
  document.addEventListener('click', handleDocumentClick);
  
  // 将事件处理函数保存到ref中，以便在onUnmounted中引用
  window.timePickerClickHandler = handleDocumentClick;
});

// 使用Vue的onUnmounted钩子正确清理事件监听
onUnmounted(() => {
  // 清理全局事件监听
  if (window.timePickerClickHandler) {
    document.removeEventListener('click', window.timePickerClickHandler);
    delete window.timePickerClickHandler;
  }
});
</script>

<style lang="scss" scoped>
.page-container {
  display: flex;
  height: 100vh;
  width: 100vw;
  overflow: hidden;

  .subscription-view {
    flex: 1;
    padding: 24px;
    height: 100%;
    background: linear-gradient(135deg, #eaf6ff 0%, #f5faff 100%);
    overflow-y: auto;

    .subscription-container {
      max-width: 900px;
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
        margin-bottom: 40px;
      }

      .subscription-form {
        .form-content {
          max-width: 600px;
          margin: 0 auto;
        }

        .w-full {
          width: 100%;
        }

        .subscription-tips {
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

      .current-subscription {
        margin-top: 48px;
        padding-top: 32px;
        border-top: 1px solid #e3f1ff;

        h3 {
          font-size: 20px;
          color: #3a4a6b;
          margin: 0 0 16px 0;
          text-align: center;
        }

        :deep(.el-descriptions) {
          padding: 16px;
          background: #fafdff;
          border-radius: 8px;

          .el-descriptions__label {
            width: 120px;
            color: #3a4a6b;
          }

          .el-descriptions__content {
            color: #3a4a6b;
          }
        }
      }
      
      .admin-subscriptions {
        margin-top: 48px;
        padding-top: 32px;
        border-top: 1px solid #e3f1ff;
        
        h3 {
          font-size: 20px;
          color: #3a4a6b;
          margin: 0 0 16px 0;
          text-align: center;
        }
        
        .pagination {
          margin-top: 20px;
          display: flex;
          justify-content: flex-end;
        }
      }
    }
  }
}

// 添加新的样式
.history-card {
  margin-bottom: 10px;
  
  .history-card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .history-content {
    font-size: 14px;
  }
}

:deep(.el-timeline-item__node--primary) {
  background-color: #2699fb;
  border-color: #2699fb;
}

:deep(.el-timeline-item__tail) {
  border-left-color: #e3f1ff;
}

:deep(.el-timeline-item__wrapper) {
  padding-left: 20px;
}

:deep(.el-timeline-item__timestamp) {
  color: #3a4a6b99;
  font-size: 12px;
  margin-top: 6px;
}

// 添加空数据提示样式
.empty-tip {
  color: #909399;
  font-size: 12px;
  margin-top: 8px;
}

// 添加时间选择器相关样式
.time-range-container {
  display: flex;
  align-items: center;
  gap: 8px;
  
  .time-select {
    flex: 1;
  }
  
  .time-separator {
    flex: none;
    color: #909399;
    padding: 0 4px;
  }
}

// 全局样式修复，确保弹窗正确显示
:global(.time-picker-popper) {
  z-index: 3000 !important;
}
</style> 