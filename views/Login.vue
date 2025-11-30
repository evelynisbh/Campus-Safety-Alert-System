<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="card-header">
          <h2>校园安全预警系统</h2>
        </div>
      </template>
      
      <el-tabs v-model="activeTab" class="auth-tabs">
        <el-tab-pane label="登录" name="login">
          <el-form
            ref="loginFormRef"
            :model="loginForm"
            :rules="loginRules"
            label-width="0"
            class="login-form"
          >
            <el-form-item prop="username">
              <el-input
                v-model="loginForm.username"
                placeholder="用户名"
                :prefix-icon="User"
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="密码"
                :prefix-icon="Lock"
                @keyup.enter="handleLogin"
              />
            </el-form-item>
            <el-form-item>
              <el-button
                :loading="loginLoading"
                type="primary"
                class="auth-button"
                @click="handleLogin"
              >
                登录
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        
        <el-tab-pane label="注册" name="register">
          <el-form
            ref="registerFormRef"
            :model="registerForm"
            :rules="registerRules"
            label-width="0"
            class="register-form"
          >
            <el-form-item prop="username">
              <el-input
                v-model="registerForm.username"
                placeholder="用户名"
                :prefix-icon="User"
              />
            </el-form-item>
            <el-form-item prop="realName">
              <el-input
                v-model="registerForm.realName"
                placeholder="真实姓名"
                prefix-icon="el-icon-user"
              />
            </el-form-item>
            <el-form-item prop="email">
              <el-input
                v-model="registerForm.email"
                placeholder="邮箱"
                prefix-icon="el-icon-message"
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="registerForm.password"
                type="password"
                placeholder="密码"
                :prefix-icon="Lock"
              />
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input
                v-model="registerForm.confirmPassword"
                type="password"
                placeholder="确认密码"
                :prefix-icon="Lock"
              />
            </el-form-item>
            <el-form-item>
              <el-button
                :loading="registerLoading"
                type="primary"
                class="auth-button"
                @click="handleRegister"
              >
                注册
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const activeTab = ref('login')
const loginLoading = ref(false)
const registerLoading = ref(false)
const loginFormRef = ref(null)
const registerFormRef = ref(null)

// 登录表单
const loginForm = reactive({
  username: '',
  password: ''
})

// 注册表单
const registerForm = reactive({
  username: '',
  realName: '',
  email: '',
  password: '',
  confirmPassword: ''
})

// 登录表单验证规则
const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

// 注册表单验证规则
const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度应在 3 到 20 个字符之间', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度应在 2 到 20 个字符之间', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于 6 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { 
      validator: (rule, value, callback) => {
        if (value !== registerForm.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      }, 
      trigger: 'blur' 
    }
  ]
}

// 登录处理
const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  try {
    await loginFormRef.value.validate()
    loginLoading.value = true
    
    // 打印请求数据
    console.log('登录请求数据:', loginForm)
    
    try {
      const response = await request({
        url: '/api/users/login',
        method: 'post',
        data: loginForm
      })
      
      // 打印响应数据
      console.log('登录响应数据:', response)
      
      if (response.code === 200 && response.data) {
        // 保存token
        localStorage.setItem('token', response.data)
        
        // 获取用户信息
        const userResponse = await request({
          url: '/api/users/current',
          method: 'get'
        })
        
        if (userResponse.code === 200) {
          localStorage.setItem('user', JSON.stringify(userResponse.data))
        }
        
        ElMessage.success('登录成功')
        router.push('/')
      } else {
        ElMessage.error(response.message || '登录失败，请重试')
      }
    } catch (networkError) {
      console.error('网络请求失败:', networkError)
      if (networkError.message === 'Network Error') {
        ElMessage.error('网络连接错误，请检查后端服务是否正常运行，或联系管理员解决跨域问题')
      } else {
        ElMessage.error('登录失败: ' + networkError.message)
      }
    }
  } catch (formError) {
    console.error('表单验证失败:', formError)
    ElMessage.error('表单验证失败，请检查输入')
  } finally {
    loginLoading.value = false
  }
}

// 注册处理
const handleRegister = async () => {
  if (!registerFormRef.value) return
  
  try {
    await registerFormRef.value.validate()
    registerLoading.value = true
    
    // 准备注册数据，不包含确认密码字段
    const registerData = {
      username: registerForm.username,
      password: registerForm.password,
      realName: registerForm.realName,
      email: registerForm.email,
      role: 'USER' // 默认注册为普通用户
    }
    
    console.log('注册请求数据:', registerData)
    
    try {
      const response = await request({
        url: '/api/users/register',
        method: 'post',
        data: registerData
      })
      
      console.log('注册响应数据:', response)
      
      if (response.code === 200) {
        ElMessage.success('注册成功，请登录')
        
        // 清空注册表单
        registerForm.username = ''
        registerForm.realName = ''
        registerForm.email = ''
        registerForm.password = ''
        registerForm.confirmPassword = ''
        
        // 切换到登录选项卡
        activeTab.value = 'login'
      } else {
        ElMessage.error(response.message || '注册失败，请重试')
      }
    } catch (networkError) {
      console.error('网络请求失败:', networkError)
      if (networkError.message === 'Network Error') {
        ElMessage.error('网络连接错误，请检查后端服务是否正常运行，或联系管理员解决跨域问题')
      } else {
        ElMessage.error('注册失败: ' + networkError.message)
      }
    }
  } catch (formError) {
    console.error('表单验证失败:', formError)
    ElMessage.error('表单验证失败，请检查输入')
  } finally {
    registerLoading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #1e2a78 0%, #2699fb 100%);

  .login-card {
    width: 450px;
    border-radius: 8px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);

    .card-header {
      text-align: center;
      h2 {
        margin: 0;
        color: #1e2a78;
        font-size: 24px;
      }
    }

    .auth-tabs {
      :deep(.el-tabs__header) {
        margin-bottom: 20px;
      }
      
      :deep(.el-tabs__nav-wrap::after) {
        background-color: #e3f1ff;
      }
      
      :deep(.el-tabs__item) {
        font-size: 16px;
        
        &.is-active {
          color: #2699fb;
          font-weight: 600;
        }
      }
      
      :deep(.el-tabs__active-bar) {
        background-color: #2699fb;
      }
    }

    .login-form,
    .register-form {
      padding: 10px 0;

      .auth-button {
        width: 100%;
      }
    }
  }
}
</style> 