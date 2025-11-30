<template>
  <div class="info-panel">
    <el-card class="panel-card" shadow="hover">
      <template #header>
        <div class="panel-header">
          <span>Personal Info</span>
          <el-tag type="success" effect="dark">Active</el-tag>
        </div>
      </template>
      <div class="panel-content">
        <div class="user-section">
          <el-avatar :size="56" :src="userAvatarUrl" />
          <div class="user-info">
            <div class="user-name">{{ userInfo.realName || '未登录用户' }}</div>
            <div class="user-meta">Student | Campus Safety Center</div>
          </div>
        </div>
        <div class="stat-grid">
          <div class="stat-item" v-for="(stat, index) in statistics" :key="index">
            <div class="stat-icon" :style="{ background: stat.bg }">
              <el-icon :size="28"><component :is="stat.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
        </div>
        <div class="risk-section">
          <h4>High-risk Prediction</h4>
          <div class="risk-bar">
            <div class="risk-segment high" :style="{ width: riskData.high + '%' }">
              <span>High</span>
              <span>{{ riskData.high }}%</span>
            </div>
            <div class="risk-segment medium" :style="{ width: riskData.medium + '%' }">
              <span>Medium</span>
              <span>{{ riskData.medium }}%</span>
            </div>
            <div class="risk-segment low" :style="{ width: riskData.low + '%' }">
              <span>Low</span>
              <span>{{ riskData.low }}%</span>
            </div>
          </div>
        </div>
        <div class="alert-section">
          <h4>Latest Report</h4>
          <el-scrollbar height="120px">
            <div class="alert-list">
              <div class="alert-item" v-for="(alert, index) in alerts" :key="index">
                <el-tag :type="alert.type" size="small">{{ alert.level }}</el-tag>
                <span class="alert-content">{{ alert.content }}</span>
                <span class="alert-time">{{ alert.time }}</span>
              </div>
            </div>
          </el-scrollbar>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import {
  User,
  VideoCamera,
  Warning,
  Bell
} from '@element-plus/icons-vue'
import { ref, onMounted, computed } from 'vue'
import request from '@/utils/request'
import { getUserAvatar } from '@/utils'

const crimeData = ref([])
const loading = ref(false)
const userInfo = ref({})

// 头像URL计算属性
const userAvatarUrl = computed(() => {
  return getUserAvatar(userInfo.value)
})

// 获取用户信息
const getUserInfo = () => {
  try {
    const storedUser = localStorage.getItem('user')
    if (storedUser) {
      userInfo.value = JSON.parse(storedUser)
      console.log('从本地存储获取用户信息:', userInfo.value)
    } else {
      console.warn('本地存储中未找到用户信息')
    }
  } catch (error) {
    console.error('获取用户信息错误:', error)
  }
}

// 将角色转换为中文显示
const userRoleText = computed(() => {
  const roleMap = {
    'TEACHER': '教师',
    'STUDENT': '学生',
    'ADMIN': '管理员'
  }
  return roleMap[userInfo.value.role] || '安全管理员'
})

// 获取犯罪数据
const fetchCrimeData = async () => {
  try {
    loading.value = true
    const response = await request({
      url: '/api/crime/data',
      method: 'get',
      params: {
        current: 1,
        size: 1000 // 获取足够数据进行统计
      }
    })
    
    if (response && response.data && response.data.records) {
      crimeData.value = response.data.records
      console.log(`加载了 ${crimeData.value.length} 条犯罪数据`)
    } else {
      console.error('获取犯罪数据失败:', response)
    }
  } catch (error) {
    console.error('获取犯罪数据错误:', error)
  } finally {
    loading.value = false
  }
}

// 统计数据
const statistics = computed(() => {
  // 默认值
  const defaultStats = [
    { label: '记录总数', value: '0', icon: 'User', bg: 'linear-gradient(135deg,#2699fb 0%,#aeefff 100%)' },
    { label: '监控在线', value: '256', icon: 'VideoCamera', bg: 'linear-gradient(135deg,#67C23A 0%,#b7f7d8 100%)' },
    { label: '预警事件', value: '0', icon: 'Warning', bg: 'linear-gradient(135deg,#faad14 0%,#fff3cd 100%)' },
    { label: '未读消息', value: '5', icon: 'Bell', bg: 'linear-gradient(135deg,#ff4d4f 0%,#ffd6d6 100%)' }
  ]
  
  if (!crimeData.value || crimeData.value.length === 0) {
    return defaultStats
  }
  
  // 计算总记录数
  const totalRecords = crimeData.value.length
  
  // 计算高危事件数量（根据textGeneralCode判断风险级别）
  const highRiskEvents = crimeData.value.filter(crime => {
    const code = crime.textGeneralCode
    return code === 'Aggravated Assault Firearm' || 
           code === 'Robbery Firearm' ||
           code === 'Arson'
  }).length
  
  // 更新统计信息
  return [
    { label: 'Total Crime', value: totalRecords.toLocaleString(), icon: 'User', bg: 'linear-gradient(135deg,#2699fb 0%,#aeefff 100%)' },
    { label: 'Monitor Online', value: '256', icon: 'VideoCamera', bg: 'linear-gradient(135deg,#67C23A 0%,#b7f7d8 100%)' }, // 这个是固定值
    { label: 'Report', value: highRiskEvents.toLocaleString(), icon: 'Warning', bg: 'linear-gradient(135deg,#faad14 0%,#fff3cd 100%)' },
    { label: 'Unread', value: '5', icon: 'Bell', bg: 'linear-gradient(135deg,#ff4d4f 0%,#ffd6d6 100%)' } // 这个是固定值
  ]
})

// 风险数据统计
const riskData = computed(() => {
  // 默认风险分布
  const defaultRisk = {
    high: 15,
    medium: 35,
    low: 50
  }
  
  if (!crimeData.value || crimeData.value.length === 0) {
    return defaultRisk
  }
  
  // 统计不同风险级别的犯罪数量
  let highRisk = 0
  let mediumRisk = 0
  let lowRisk = 0
  
  crimeData.value.forEach(crime => {
    const code = crime.textGeneralCode
    
    // 高风险犯罪类型
    if (code === 'Aggravated Assault Firearm' || 
        code === 'Robbery Firearm' || 
        code === 'Arson' ||
        code === 'Robbery No Firearm') {
      highRisk++
    }
    // 中风险犯罪类型
    else if (code === 'Burglary Residential' || 
             code === 'Theft of Vehicle' || 
             code === 'Narcotic / Drug Law Violations' ||
             code === 'Burglary Non-Residential') {
      mediumRisk++
    }
    // 低风险犯罪类型
    else {
      lowRisk++
    }
  })
  
  const total = highRisk + mediumRisk + lowRisk
  
  if (total === 0) return defaultRisk
  
  // 计算百分比
  return {
    high: Math.round((highRisk / total) * 100),
    medium: Math.round((mediumRisk / total) * 100),
    low: Math.round((lowRisk / total) * 100)
  }
})

// 生成预警事件
const alerts = computed(() => {
  // 默认预警
  const defaultAlerts = [
    { level: '高危', type: 'danger', content: '检测到可疑人员进入教学区', time: '10:30' },
    { level: '中危', type: 'warning', content: '图书馆区域人流密度过高', time: '10:25' },
    { level: '低危', type: 'info', content: '食堂区域出现人员聚集', time: '10:20' },
    { level: '高危', type: 'danger', content: '检测到未授权车辆进入校园', time: '10:15' },
    { level: '中危', type: 'warning', content: '体育馆区域监控设备离线', time: '10:10' }
  ]
  
  if (!crimeData.value || crimeData.value.length < 5) {
    return defaultAlerts
  }
  
  // 从最近的犯罪数据生成预警
  return crimeData.value.slice(0, 5).map(crime => {
    const code = crime.textGeneralCode
    let level = 'Low'
    let type = 'info'
    
    // 根据犯罪类型确定风险级别
    if (code === 'Aggravated Assault Firearm' || 
        code === 'Robbery Firearm' || 
        code === 'Arson') {
      level = 'Dangerous'
      type = 'danger'
    } else if (code === 'Burglary Residential' || 
               code === 'Theft of Vehicle' || 
               code === 'Narcotic / Drug Law Violations') {
      level = '中危'
      type = 'warning'
    }
    
    // 尝试解析时间，提取小时和分钟
    let time = '未知'
    try {
      const date = new Date(crime.dispatchDateTime || crime.dispatchTime)
      if (!isNaN(date.getTime())) {
        time = `${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
      }
    } catch (e) {
      console.warn('时间解析错误:', e)
    }
    
    // 生成内容描述
    const content = `${crime.textGeneralCode} - ${crime.locationBlock || '未知位置'}`
    
    return { level, type, content, time }
  })
})

onMounted(() => {
  getUserInfo()
  fetchCrimeData()
})
</script>

<style lang="scss" scoped>
.info-panel {
  height: 100%;
  .panel-card {
    height: 100%;
    background: linear-gradient(135deg, #fafdff 0%, #eaf6ff 100%);
    border: 2px solid #e3f1ff;
    border-radius: 16px;
    box-shadow: 0 4px 24px 0 #2699fb11, 0 2px 8px 0 #3a4a6b08;
    backdrop-filter: blur(6px);
    .panel-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      color: #2699fb;
      font-size: 18px;
      font-weight: 700;
      letter-spacing: 1px;
    }
    .panel-content {
      color: #3a4a6b;
      padding: 0 2px;
      .user-section {
        display: flex;
        align-items: center;
        gap: 16px;
        margin-bottom: 18px;
        .user-info {
          .user-name {
            font-size: 18px;
            font-weight: 700;
            color: #2699fb;
          }
          .user-meta {
            font-size: 13px;
            color: #3a4a6b99;
            margin-top: 2px;
          }
        }
      }
      .stat-grid {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 16px;
        margin-bottom: 22px;
        .stat-item {
          display: flex;
          align-items: center;
          gap: 14px;
          padding: 12px 10px;
          background: #fff;
          border-radius: 12px;
          box-shadow: 0 2px 8px #2699fb11;
          .stat-icon {
            width: 44px;
            height: 44px;
            border-radius: 12px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 28px;
            color: #fff;
            box-shadow: 0 2px 8px #2699fb22;
          }
          .stat-info {
            .stat-value {
              font-size: 22px;
              font-weight: bold;
              margin-bottom: 2px;
              color: #2699fb;
            }
            .stat-label {
              font-size: 13px;
              color: #3a4a6b99;
            }
          }
        }
      }
      .risk-section {
        margin-bottom: 22px;
        h4 {
          margin: 0 0 10px 0;
          font-size: 16px;
          color: #ff4d4f;
          font-weight: 700;
        }
        .risk-bar {
          height: 32px;
          display: flex;
          border-radius: 8px;
          overflow: hidden;
          box-shadow: 0 2px 8px #ff4d4f22;
          .risk-segment {
            display: flex;
            align-items: center;
            justify-content: space-between;
            padding: 0 12px;
            color: #fff;
            font-size: 15px;
            font-weight: 600;
            transition: width 0.3s ease;
            &.high {
              background: linear-gradient(90deg,#ff4d4f 0%,#ffb3b3 100%);
            }
            &.medium {
              background: linear-gradient(90deg,#faad14 0%,#fff3cd 100%);
              color: #3a4a6b;
            }
            &.low {
              background: linear-gradient(90deg,#67C23A 0%,#b7f7d8 100%);
              color: #3a4a6b;
            }
          }
        }
      }
      .alert-section {
        h4 {
          margin: 0 0 10px 0;
          font-size: 16px;
          color: #2699fb;
          font-weight: 700;
        }
        .alert-list {
          .alert-item {
            display: flex;
            align-items: center;
            gap: 10px;
            padding: 8px 0;
            border-bottom: 1px solid #e3f1ff;
            &:last-child {
              border-bottom: none;
            }
            .alert-content {
              flex: 1;
              font-size: 14px;
              color: #3a4a6b;
            }
            .alert-time {
              font-size: 12px;
              color: #3a4a6b99;
            }
          }
        }
      }
    }
  }
}
</style> 