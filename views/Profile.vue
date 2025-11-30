<template>
  <div class="page-container">
    <Sidebar />
    <div class="profile-view">
      <div class="content-container">
        <div class="profile-header">
          <h1>个人主页</h1>
          <p>查看和管理您的个人账户信息</p>
        </div>
        
        <el-card class="profile-card" v-loading="loading">
          <div class="avatar-section">
            <el-avatar :size="120" :src="userAvatar" class="user-avatar">
              {{ userInfo.realName ? userInfo.realName.substring(0, 1) : userInfo.username?.substring(0, 1) }}
            </el-avatar>
            <div class="upload-btn">
              <el-upload
                class="avatar-uploader"
                :show-file-list="false"
                :on-success="handleAvatarSuccess"
                :on-error="handleUploadError"
                :before-upload="beforeAvatarUpload"
                :http-request="customUpload"
              >
                <el-button type="primary" size="small">更换头像</el-button>
              </el-upload>
            </div>
          </div>

          <div class="profile-form">
            <el-form 
              :model="userForm" 
              :rules="rules" 
              ref="userFormRef"
              label-width="100px"
              class="user-form"
            >
              <el-form-item label="用户名" prop="username">
                <el-input v-model="userForm.username" disabled />
              </el-form-item>
              
              <el-form-item label="姓名" prop="realName">
                <el-input v-model="userForm.realName" placeholder="请输入您的真实姓名" />
              </el-form-item>
              
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="userForm.email" placeholder="请输入您的邮箱地址" />
              </el-form-item>
              
              <el-form-item label="电话" prop="phone">
                <el-input v-model="userForm.phone" placeholder="请输入您的电话号码" />
              </el-form-item>
              
              <el-form-item label="角色">
                <el-tag type="success">{{ userRoleText }}</el-tag>
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" @click="handleUpdateProfile" :loading="submitting">保存修改</el-button>
                <el-button @click="resetForm">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>
        
        <el-card class="password-card">
          <div class="card-header">
            <h2>修改密码</h2>
          </div>
          
          <div class="password-form">
            <el-form 
              :model="passwordForm" 
              :rules="passwordRules" 
              ref="passwordFormRef"
              label-width="120px"
              class="password-form"
            >
              <el-form-item label="当前密码" prop="password">
                <el-input v-model="passwordForm.password" type="password" show-password placeholder="请输入当前密码" />
              </el-form-item>
              
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" />
              </el-form-item>
              
              <el-form-item label="确认新密码" prop="confirmPassword">
                <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" @click="handleUpdatePassword" :loading="submittingPassword">修改密码</el-button>
                <el-button @click="resetPasswordForm">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import Sidebar from '@/components/Sidebar.vue'
import { getImageUrl } from '@/utils'

const API_BASE_URL = 'http://localhost:8080'

// 状态变量
const userInfo = ref({})
const userFormRef = ref(null)
const passwordFormRef = ref(null)
const loading = ref(false)
const submitting = ref(false)
const submittingPassword = ref(false)

// 用户表单数据
const userForm = ref({
  id: null,
  username: '',
  realName: '',
  email: '',
  phone: '',
  avatar: ''
})

// 密码表单数据
const passwordForm = ref({
  password: '',
  newPassword: '',
  confirmPassword: ''
})

// 计算属性
const userRoleText = computed(() => {
  const roleMap = {
    'ADMIN': '管理员',
    'USER': '普通用户'
  }
  return roleMap[userInfo.value.role] || userInfo.value.role
})

const userAvatar = computed(() => {
  if (userInfo.value.avatar) {
    return getImageUrl(userInfo.value.avatar)
  }
  return 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
})

// 表单验证规则
const rules = {
  realName: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ]
}

// 密码验证规则
const passwordRules = {
  password: [
    { required: true, message: '请输入当前密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6个字符', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6个字符', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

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
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 获取当前用户信息
const fetchUserInfo = async () => {
  loading.value = true
  try {
    // 获取当前用户ID
    const userId = getUserIdFromLocalStorage()
    if (!userId) {
      ElMessage.error('未找到用户信息，请重新登录')
      return
    }
    
    const response = await axiosInstance.get(`/api/users/${userId}`)
    console.log('用户信息响应:', response)
    
    if (response.data && response.data.code === 200) {
      userInfo.value = response.data.data
      
      // 填充表单数据
      userForm.value = {
        id: userInfo.value.id,
        username: userInfo.value.username,
        realName: userInfo.value.realName,
        email: userInfo.value.email,
        phone: userInfo.value.phone,
        avatar: userInfo.value.avatar
      }
    } else {
      ElMessage.error('获取用户信息失败')
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
    ElMessage.error('获取用户信息失败')
  } finally {
    loading.value = false
  }
}

// 从localStorage获取用户ID
const getUserIdFromLocalStorage = () => {
  try {
    const userInfo = JSON.parse(localStorage.getItem('user'))
    return userInfo?.id
  } catch (error) {
    console.error('获取用户ID失败:', error)
    return null
  }
}

// 更新用户信息
const handleUpdateProfile = async () => {
  if (!userFormRef.value) return
  
  await userFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        const response = await axiosInstance.put('/api/users', userForm.value)
        console.log('更新用户信息响应:', response)
        
        if (response.data && response.data.code === 200) {
          ElMessage.success('个人信息更新成功')
          
          // 更新本地存储的用户信息
          try {
            const storedUser = JSON.parse(localStorage.getItem('user'))
            if (storedUser) {
              storedUser.realName = userForm.value.realName
              localStorage.setItem('user', JSON.stringify(storedUser))
            }
          } catch (error) {
            console.error('更新本地用户信息失败:', error)
          }
          
          // 重新获取用户信息
          await fetchUserInfo()
        } else {
          ElMessage.error(response.data?.message || '更新个人信息失败')
        }
      } catch (error) {
        console.error('更新个人信息失败:', error)
        ElMessage.error('更新个人信息失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

// 更新密码
const handleUpdatePassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      submittingPassword.value = true
      try {
        const passwordData = {
          id: userInfo.value.id,
          password: passwordForm.value.password,
          newPassword: passwordForm.value.newPassword
        }
        
        const response = await axiosInstance.put('/api/users/password', passwordData)
        console.log('更新密码响应:', response)
        
        if (response.data && response.data.code === 200) {
          ElMessage.success('密码更新成功')
          resetPasswordForm()
        } else {
          ElMessage.error(response.data?.message || '更新密码失败')
        }
      } catch (error) {
        console.error('更新密码失败:', error)
        ElMessage.error('更新密码失败')
      } finally {
        submittingPassword.value = false
      }
    }
  })
}

// 重置表单
const resetForm = () => {
  if (userFormRef.value) {
    userFormRef.value.resetFields()
    
    // 恢复原始数据
    userForm.value = {
      id: userInfo.value.id,
      username: userInfo.value.username,
      realName: userInfo.value.realName,
      email: userInfo.value.email,
      phone: userInfo.value.phone,
      avatar: userInfo.value.avatar
    }
  }
}

// 重置密码表单
const resetPasswordForm = () => {
  if (passwordFormRef.value) {
    passwordFormRef.value.resetFields()
  }
}

// 头像上传前的验证
const beforeAvatarUpload = (file) => {
  const isJPG = file.type === 'image/jpeg'
  const isPNG = file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG && !isPNG) {
    ElMessage.error('头像只能是 JPG 或 PNG 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('头像大小不能超过 2MB!')
    return false
  }
  return true
}

// 处理头像上传成功
const handleAvatarSuccess = (response) => {
  console.log('头像上传成功:', response)
  if (response && response.code === 200) {
    userForm.value.avatar = response.data
    
    // 更新头像
    updateUserAvatar(response.data)
  } else {
    ElMessage.error(response.message || '头像上传失败')
  }
}

// 更新用户头像
const updateUserAvatar = async (avatarPath) => {
  try {
    const response = await axiosInstance.put('/api/users/avatar', {
      id: userInfo.value.id,
      avatar: avatarPath
    })
    
    if (response.data && response.data.code === 200) {
      ElMessage.success('头像更新成功')
      
      // 更新本地用户信息
      userInfo.value.avatar = avatarPath
      
      // 更新本地存储的用户信息
      try {
        const storedUser = JSON.parse(localStorage.getItem('user'))
        if (storedUser) {
          storedUser.avatar = avatarPath
          localStorage.setItem('user', JSON.stringify(storedUser))
        }
      } catch (error) {
        console.error('更新本地用户头像失败:', error)
      }
    } else {
      ElMessage.error(response.data?.message || '头像更新失败')
    }
  } catch (error) {
    console.error('更新头像失败:', error)
    ElMessage.error('头像更新失败')
  }
}

// 处理上传错误
const handleUploadError = (error) => {
  console.error('上传错误:', error)
  ElMessage.error(error.message || '头像上传失败')
}

// 自定义上传方法
const customUpload = async (options) => {
  const { file, onSuccess, onError } = options
  const formData = new FormData()
  formData.append('file', file)
  
  try {
    const response = await axiosInstance.post('/api/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
        'Authorization': localStorage.getItem('token') || '',
        'X-Requested-With': 'XMLHttpRequest'
      }
    })
    
    console.log('头像上传响应:', response.data)
    if (response.data && response.data.code === 200) {
      onSuccess(response.data)
    } else {
      onError(new Error(response.data?.message || '上传失败'))
    }
  } catch (error) {
    console.error('上传失败:', error)
    onError(error)
  }
}

// 获取认证token
const getAuthToken = computed(() => {
  try {
    return localStorage.getItem('token') || ''
  } catch (e) {
    console.warn('无法访问 localStorage:', e)
    return ''
  }
})

// 页面加载时获取数据
onMounted(() => {
  fetchUserInfo()
})
</script>

<style lang="scss" scoped>
.page-container {
  display: flex;
  height: 100vh;
  width: 100vw;
  overflow: hidden;

  .profile-view {
    flex: 1;
    padding: 24px;
    height: 100%;
    background: linear-gradient(135deg, #eaf6ff 0%, #f5faff 100%);
    overflow-y: auto;

    .content-container {
      max-width: 800px;
      margin: 0 auto;
      padding: 16px;

      .profile-header {
        margin-bottom: 24px;
        
        h1 {
          font-size: 28px;
          color: #2699fb;
          margin-bottom: 8px;
          font-weight: 700;
        }
        
        p {
          color: #3a4a6b99;
          font-size: 16px;
        }
      }

      .profile-card {
        margin-bottom: 24px;
        border-radius: 12px;
        box-shadow: 0 4px 16px rgba(38, 153, 251, 0.08);
        
        .avatar-section {
          display: flex;
          flex-direction: column;
          align-items: center;
          margin-bottom: 36px;
          
          .user-avatar {
            margin-bottom: 16px;
            border: 4px solid #e3f1ff;
            box-shadow: 0 4px 16px rgba(38, 153, 251, 0.16);
            font-size: 36px;
            background-color: #2699fb;
            color: #fff;
          }
          
          .upload-btn {
            margin-top: 12px;
          }
        }
        
        .profile-form {
          max-width: 600px;
          margin: 0 auto;
        }
      }
      
      .password-card {
        border-radius: 12px;
        box-shadow: 0 4px 16px rgba(38, 153, 251, 0.08);
        
        .card-header {
          margin-bottom: 24px;
          
          h2 {
            font-size: 20px;
            color: #2699fb;
            font-weight: 600;
            margin: 0;
          }
        }
        
        .password-form {
          max-width: 600px;
          margin: 0 auto;
        }
      }
    }
  }
}
</style> 