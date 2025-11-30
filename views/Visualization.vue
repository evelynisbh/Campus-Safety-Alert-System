<template>
  <div class="page-container">
    <Sidebar />
    <div class="visualization-view">
      <div class="page-header">
        <h2>visualization</h2>
        <div class="header-controls">
          <el-select v-model="globalTimeRange" size="small" style="width: 140px">
            <el-option label="Dayly" value="today" />
            <el-option label="Weekly" value="week" />
            <el-option label="本月数据" value="month" />
            <el-option label="本季度数据" value="quarter" />
          </el-select>
          <el-button type="primary" size="small" :icon="Refresh" circle @click="refreshData" />
        </div>
      </div>

      <div class="chart-grid">
        <!-- 犯罪类型分布 -->
        <el-card class="chart-card" :body-style="{ padding: '0' }">
          <div class="card-header-wrapper">
            <div class="card-header">
              <div class="header-left">
                <el-icon><PieChart /></el-icon>
                <span>Criminal Type</span>
              </div>
              <el-select v-model="crimeTypeTimeRange" size="small" style="width: 120px">
                <el-option label="Weekly" value="week" />
                <el-option label="Monthly" value="month" />
                <el-option label="A quarter" value="quarter" />
              </el-select>
            </div>
          </div>
          <div ref="crimeTypeChart" class="chart"></div>
        </el-card>

        <!-- 高发时间段分析 -->
        <el-card class="chart-card" :body-style="{ padding: '0' }">
          <div class="card-header-wrapper">
            <div class="card-header">
              <div class="header-left">
                <el-icon><Timer /></el-icon>
                <span>Time Distribution</span>
              </div>
              <el-select v-model="timeRange" size="small" style="width: 120px">
                <el-option label="Hour" value="hour" />
                <el-option label="按星期" value="week" />
                <el-option label="按月份" value="month" />
              </el-select>
            </div>
          </div>
          <div ref="timeAnalysisChart" class="chart"></div>
        </el-card>

        <!-- 区域风险等级分布 -->
        <el-card class="chart-card" :body-style="{ padding: '0' }">
          <div class="card-header-wrapper">
            <div class="card-header">
              <div class="header-left">
                <el-icon><Warning /></el-icon>
                <span>Regional Risk Radar Chart</span>
              </div>
              <el-tag type="danger" effect="dark">High: {{ highRiskAreaCount }}个</el-tag>
            </div>
          </div>
          <div ref="riskLevelChart" class="chart"></div>
        </el-card>

        <!-- 犯罪趋势预测 -->
        <el-card class="chart-card" :body-style="{ padding: '0' }">
          <div class="card-header-wrapper">
            <div class="card-header">
              <div class="header-left">
                <el-icon><TrendCharts /></el-icon>
                <span>Trend Analysis</span>
              </div>
              <el-select v-model="predictionRange" size="small" style="width: 120px">
                <el-option label="weekly" value="week" />
                <el-option label="30天数据" value="month" />
              </el-select>
            </div>
          </div>
          <div ref="predictionChart" class="chart"></div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, computed } from 'vue'
import * as echarts from 'echarts'
import { PieChart, Timer, Warning, TrendCharts, Refresh } from '@element-plus/icons-vue'
import Sidebar from '@/components/Sidebar.vue'
import request from '@/utils/request'

const globalTimeRange = ref('week')
const crimeTypeTimeRange = ref('week')
const timeRange = ref('hour')
const predictionRange = ref('week')

const crimeTypeChart = ref(null)
const timeAnalysisChart = ref(null)
const riskLevelChart = ref(null)
const predictionChart = ref(null)

const crimeData = ref([])
const loading = ref(false)
const highRiskAreaCount = ref(2)

let charts = []

// 获取犯罪数据
const fetchCrimeData = async () => {
  try {
    loading.value = true
    const response = await request({
      url: '/api/crime/data',
      method: 'get',
      params: {
        current: 1,
        size: 5000 // 增加数据量以获取更准确的统计
      }
    })
    
    if (response && response.data && response.data.records) {
      crimeData.value = response.data.records
      console.log(`加载了 ${crimeData.value.length} 条犯罪数据`)
      // 立即刷新图表，确保使用最新API数据
      refreshData()
    } else {
      console.error('获取犯罪数据失败:', response)
      // 如果请求失败，仍然使用模拟数据初始化图表
      refreshData()
    }
  } catch (error) {
    console.error('获取犯罪数据错误:', error)
    // 错误时使用模拟数据初始化图表
    refreshData()
  } finally {
    loading.value = false
    // 使用 ElMessage 显示加载状态
    if (crimeData.value.length > 0) {
      // 导入 ElMessage
      import('element-plus').then(({ ElMessage }) => {
        ElMessage({
          message: `已成功加载 ${crimeData.value.length} 条犯罪数据`,
          type: 'success',
          duration: 2000
        })
      })
    }
  }
}

// 处理犯罪类型数据
const getCrimeTypeData = () => {
  if (!crimeData.value || crimeData.value.length === 0) {
    // 使用默认数据
    return [
      { value: 35, name: '持械严重袭击', itemStyle: { color: '#ff4d4f' } },
      { value: 28, name: '持械抢劫', itemStyle: { color: '#ff7a45' } },
      { value: 42, name: '入室盗窃', itemStyle: { color: '#faad14' } },
      { value: 30, name: '车辆盗窃', itemStyle: { color: '#52c41a' } },
      { value: 25, name: '其他袭击', itemStyle: { color: '#13c2c2' } },
      { value: 20, name: '其他违法行为', itemStyle: { color: '#2699fb' } }
    ]
  }
  
  // 根据犯罪类型统计
  const typeCount = {}
  
  // 英文类型对应的中文映射
  const typeMapping = {
    'Aggravated Assault No Firearm': 'Aggravated Assault No Firearm',
    'Aggravated Assault Firearm': 'Aggravated Assault Firearm',
    'All Other Offenses': 'All Other Offenses',
    'Arson': 'Arson',
    'Burglary Non-Residential': 'Burglary Non-Residential',
    'Burglary Residential': 'Burglary Residential',
    'Disorderly Conduct': 'Disorderly Conduct',
    'DRIVING UNDER THE INFLUENCE': 'DRIVING UNDER THE INFLUENCE',
    'Embezzlement': '挪用公款',
    'Forgery and Counterfeiting': '伪造与假冒',
    'Fraud': 'Fraud',
    'Gambling Violations': '赌博违法',
    'Homicide - Criminal': '刑事杀人',
    'Liquor Law Violations': '酒精法律违规',
    'Motor Vehicle Theft': 'Motor Vehicle Theft',
    'Narcotic / Drug Law Violations': '毒品违法',
    'Offenses Against Family and Children': '家庭与儿童犯罪',
    'Other Assaults': 'Other Assaults',
    'Prostitution and Commercialized Vice': '卖淫及商业化淫乱',
    'Public Drunkenness': '公共场所醉酒',
    'Rape': '强奸',
    'Receiving Stolen Property': '接收赃物',
    'Robbery Firearm': '持械抢劫',
    'Robbery No Firearm': '抢劫(无武器)',
    'Theft from Vehicle': 'Theft from Vehicle',
    'Thefts': 'Thefts',
    'Vagrancy/Loitering': '流浪/闲荡',
    'Vandalism/Criminal Mischief': 'Vandalism/Criminal Mischief',
    'Weapon Violations': '武器违法'
  }
  
  crimeData.value.forEach(crime => {
    const englishType = crime.textGeneralCode || '未知类型'
    // 转换为中文类型，如果映射表中没有则保留原文
    const chineseType = typeMapping[englishType] || englishType
    
    if (!typeCount[chineseType]) {
      typeCount[chineseType] = 0
    }
    typeCount[chineseType]++
  })
  
  // 将统计结果转换为图表所需格式
  const colors = ['#ff4d4f', '#ff7a45', '#faad14', '#52c41a', '#13c2c2', '#2699fb', '#722ed1', '#eb2f96']
  const result = Object.entries(typeCount)
    .sort((a, b) => b[1] - a[1]) // 按数量降序排序
    .slice(0, 8) // 取前8个类型
    .map(([name, value], index) => ({
      name, 
      value,
      itemStyle: { color: colors[index % colors.length] }
    }))
  
  return result
}

// 处理时间分析数据
const getTimeAnalysisData = () => {
  if (!crimeData.value || crimeData.value.length === 0) {
    // 根据当前选择的时间范围返回模拟数据
    if (timeRange.value === 'hour') {
      return {
        xData: ['0-3点', '3-6点', '6-9点', '9-12点', '12-15点', '15-18点', '18-21点', '21-24点'],
        yData: [10, 15, 8, 12, 20, 25, 30, 22],
        nameText: '时间段'
      }
    } else if (timeRange.value === 'week') {
      return {
        xData: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
        yData: [25, 20, 30, 35, 40, 45, 25],
        nameText: '星期'
      }
    } else if (timeRange.value === 'month') {
      return {
        xData: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'],
        yData: [35, 25, 30, 40, 45, 50, 55, 50, 45, 40, 35, 30],
        nameText: '月份'
      }
    }
  }
  
  if (timeRange.value === 'hour') {
    // 按小时统计
    const hourCount = Array(8).fill(0) // 8个时间段
    const hourLabels = ['0-3点', '3-6点', '6-9点', '9-12点', '12-15点', '15-18点', '18-21点', '21-24点']
    
    crimeData.value.forEach(crime => {
      try {
        const date = new Date(crime.dispatchDateTime || crime.dispatchTime)
        if (!isNaN(date.getTime())) {
          const hour = date.getHours()
          // 将24小时制映射到8个时间段
          const timeSlot = Math.floor(hour / 3)
          if (timeSlot >= 0 && timeSlot < 8) {
            hourCount[timeSlot]++
          }
        }
      } catch (e) {
        console.warn('时间解析错误:', e)
      }
    })
    
    return {
      xData: hourLabels,
      yData: hourCount,
      nameText: '时间段'
    }
    
  } else if (timeRange.value === 'week') {
    // 按星期统计
    const weekCount = Array(7).fill(0)
    const weekLabels = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    
    crimeData.value.forEach(crime => {
      try {
        const date = new Date(crime.dispatchDateTime || crime.dispatchDate)
        if (!isNaN(date.getTime())) {
          // 获取星期几，注意JS中0是星期日
          let day = date.getDay()
          // 转换为周一到周日的索引
          day = day === 0 ? 6 : day - 1
          if (day >= 0 && day < 7) {
            weekCount[day]++
          }
        }
      } catch (e) {
        console.warn('日期解析错误:', e)
      }
    })
    
    return {
      xData: weekLabels,
      yData: weekCount,
      nameText: '星期'
    }
    
  } else if (timeRange.value === 'month') {
    // 按月份统计
    const monthCount = Array(12).fill(0)
    const monthLabels = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
    
    crimeData.value.forEach(crime => {
      try {
        const date = new Date(crime.dispatchDateTime || crime.dispatchDate)
        if (!isNaN(date.getTime())) {
          const month = date.getMonth() // 0-11
          if (month >= 0 && month < 12) {
            monthCount[month]++
          }
        }
      } catch (e) {
        console.warn('日期解析错误:', e)
      }
    })
    
    return {
      xData: monthLabels,
      yData: monthCount,
      nameText: '月份'
    }
  }
  
  // 默认返回小时统计
  return {
    xData: ['0-3点', '3-6点', '6-9点', '9-12点', '12-15点', '15-18点', '18-21点', '21-24点'],
    yData: [10, 15, 8, 12, 20, 25, 30, 22],
    nameText: '时间段'
  }
}

// 处理区域风险数据
const getRiskLevelData = () => {
  // 定义区域列表 - 中文区域名称
  const areas = ['中心城区', '北部区域', '南部区域', '大学城区', '西部区域']
  
  // 如果没有API数据，生成随机的风险值用于测试
  if (!crimeData.value || crimeData.value.length === 0) {
    console.warn('未获取到API数据，使用随机风险值进行测试')
    highRiskAreaCount.value = 2
    // 返回随机差异的风险值数据
    return [
      90 + Math.floor(Math.random() * 10), // 中心城区 - 极高风险
      80 + Math.floor(Math.random() * 9),  // 北部区域 - 高风险
      70 + Math.floor(Math.random() * 9),  // 南部区域 - 中风险
      60 + Math.floor(Math.random() * 9),  // 大学城区 - 低风险
      50 + Math.floor(Math.random() * 9)   // 西部区域 - 很低风险
    ]
  }
  
  // 根据location_block字段判断所属区域
  // 这里使用简单的关键词匹配方法，实际应根据数据格式调整
  const areaKeywords = {
    '中心城区': ['CENTER CITY', 'DOWNTOWN', 'MARKET ST', 'CHESTNUT ST'],
    '北部区域': ['NORTH', 'NORTH PHILLY', 'GERMANTOWN', 'OLNEY'],
    '南部区域': ['SOUTH', 'SOUTH PHILLY', 'POINT BREEZE'],
    '大学城区': ['UNIVERSITY', 'UNIVERSITY CITY', 'DREXEL', 'PENN'],
    '西部区域': ['WEST', 'WEST PHILLY', 'MANTUA', 'OVERBROOK']
  }
  
  // 统计每个区域的犯罪数量
  const areaCounts = {}
  areas.forEach(area => { areaCounts[area] = 0 })
  
  // 未归类的犯罪均匀分布到各区域
  let uncategorized = 0
  
  crimeData.value.forEach(crime => {
    const location = (crime.locationBlock || '').toUpperCase()
    let matched = false
    
    for (const [area, keywords] of Object.entries(areaKeywords)) {
      for (const keyword of keywords) {
        if (location.includes(keyword)) {
          areaCounts[area]++
          matched = true
          break
        }
      }
      if (matched) break
    }
    
    if (!matched) {
      uncategorized++
    }
  })
  
  // 将未归类的均匀分布
  const uncategorizedPerArea = Math.floor(uncategorized / areas.length)
  areas.forEach(area => {
    areaCounts[area] += uncategorizedPerArea
  })
  
  // 计算各区域的风险值（基于犯罪数量的相对比例，范围为50-100）
  const maxCount = Math.max(...Object.values(areaCounts), 1) // 防止除以零
  
  // 计算原始风险值
  const rawRiskValues = areas.map(area => {
    const count = areaCounts[area] || 0 // 防止undefined
    // 将犯罪数量映射到50-100的风险值范围
    return 50 + Math.round((count / maxCount) * 50)
  })
  
  // 强制区分风险等级，确保五个区域分别落入不同风险等级区间
  const orderedIndices = rawRiskValues
    .map((value, index) => ({ value, index }))
    .sort((a, b) => b.value - a.value)
    .map(item => item.index)
  
  // 根据排名分配风险等级边界值
  const adjustedValues = []
  for (let i = 0; i < areas.length; i++) {
    const originalIndex = orderedIndices.indexOf(i)
    
    if (originalIndex === 0) {
      // 最高风险
      adjustedValues[i] = Math.max(90, rawRiskValues[i])
    } else if (originalIndex === 1) {
      // 高风险
      adjustedValues[i] = 80 + Math.min(9, Math.round((rawRiskValues[i] - 50) / 50 * 9))
    } else if (originalIndex === 2) {
      // 中风险
      adjustedValues[i] = 70 + Math.min(9, Math.round((rawRiskValues[i] - 50) / 50 * 9))
    } else if (originalIndex === 3) {
      // 低风险
      adjustedValues[i] = 60 + Math.min(9, Math.round((rawRiskValues[i] - 50) / 50 * 9))
    } else {
      // 很低风险
      adjustedValues[i] = 50 + Math.min(9, Math.round((rawRiskValues[i] - 50) / 50 * 9))
    }
  }
  
  console.log('API数据计算的风险值:', adjustedValues)
  
  // 计算高风险区域数量（风险值大于75的区域）
  highRiskAreaCount.value = adjustedValues.filter(value => value > 75).length
  
  return adjustedValues
}

// 处理犯罪趋势预测数据
const getPredictionData = () => {
  if (!crimeData.value || crimeData.value.length === 0) {
    // 根据当前选择的预测范围返回模拟数据
    if (predictionRange.value === 'week') {
      return {
        xData: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
        actual: [30, 25, 35, 40, 35, 45, 30],
        nameText: '星期'
      }
    } else if (predictionRange.value === 'month') {
      const days = Array.from({ length: 30 }, (_, i) => `${i + 1}日`)
      const actual = Array.from({ length: 30 }, () => Math.floor(Math.random() * 20) + 20)
      
      return {
        xData: days,
        actual,
        nameText: '日期'
      }
    }
  }
  
  if (predictionRange.value === 'week') {
    // 按星期统计
    const weekCount = Array(7).fill(0)
    const weekLabels = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    
    crimeData.value.forEach(crime => {
      try {
        const date = new Date(crime.dispatchDateTime || crime.dispatchDate)
        if (!isNaN(date.getTime())) {
          // 获取星期几，注意JS中0是星期日
          let day = date.getDay()
          // 转换为周一到周日的索引
          day = day === 0 ? 6 : day - 1
          if (day >= 0 && day < 7) {
            weekCount[day]++
          }
        }
      } catch (e) {
        console.warn('日期解析错误:', e)
      }
    })
    
    return {
      xData: weekLabels,
      actual: weekCount,
      nameText: '星期'
    }
    
  } else if (predictionRange.value === 'month') {
    // 按月中日期统计（1-30日）
    const dayCount = Array(30).fill(0)
    const dayLabels = Array.from({ length: 30 }, (_, i) => `${i + 1}日`)
    
    crimeData.value.forEach(crime => {
      try {
        const date = new Date(crime.dispatchDateTime || crime.dispatchDate)
        if (!isNaN(date.getTime())) {
          const day = date.getDate() - 1 // 0-29索引
          if (day >= 0 && day < 30) {
            dayCount[day]++
          }
        }
      } catch (e) {
        console.warn('日期解析错误:', e)
      }
    })
    
    return {
      xData: dayLabels,
      actual: dayCount,
      nameText: '日期'
    }
  }
  
  // 默认返回周统计
  return {
    xData: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
    actual: [30, 25, 35, 40, 35, 45, 30],
    nameText: '星期'
  }
}

// 刷新数据
const refreshData = () => {
  initCrimeTypeChart()
  initTimeAnalysisChart()
  initRiskLevelChart()
  initPredictionChart()
}

// 初始化犯罪类型分布图表
const initCrimeTypeChart = () => {
  const chart = echarts.init(crimeTypeChart.value)
  const typeData = getCrimeTypeData()
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)',
      backgroundColor: 'rgba(255,255,255,0.9)',
      borderColor: '#2699fb',
      borderWidth: 1,
      textStyle: {
        color: '#3a4a6b'
      }
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center',
      textStyle: {
        color: '#3a4a6b'
      },
      itemWidth: 10,
      itemHeight: 10,
      itemGap: 20
    },
    series: [
      {
        name: '犯罪类型',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '20',
            fontWeight: 'bold',
            color: '#2699fb'
          },
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(38,153,251,0.5)'
          }
        },
        labelLine: {
          show: false
        },
        data: typeData
      }
    ]
  }
  
  chart.setOption(option)
  charts.push(chart)
}

// 初始化高发时间段分析图表
const initTimeAnalysisChart = () => {
  const chart = echarts.init(timeAnalysisChart.value)
  const timeData = getTimeAnalysisData()
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      },
      backgroundColor: 'rgba(255,255,255,0.9)',
      borderColor: '#2699fb',
      borderWidth: 1,
      textStyle: {
        color: '#3a4a6b'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: timeData.xData,
      name: timeData.nameText,
      nameLocation: 'middle',
      nameGap: 30,
      nameTextStyle: {
        color: '#3a4a6b',
        fontSize: 12,
        padding: [10, 0, 0, 0]
      },
      axisLabel: {
        color: '#3a4a6b',
        fontSize: 12,
        margin: 12,
        interval: 0,
        rotate: 0
      },
      axisLine: {
        show: true,
        lineStyle: {
          color: '#e3f1ff',
          width: 2
        }
      },
      axisTick: {
        show: true,
        alignWithLabel: true,
        lineStyle: {
          color: '#e3f1ff'
        }
      },
      splitLine: {
        show: true,
        lineStyle: {
          color: '#e3f1ff',
          type: 'dashed'
        }
      }
    },
    yAxis: {
      type: 'value',
      name: 'Amount',
      nameTextStyle: {
        color: '#3a4a6b',
        fontSize: 12,
        padding: [0, 0, 0, 40]
      },
      axisLabel: {
        color: '#3a4a6b',
        fontSize: 12,
        margin: 12
      },
      axisLine: {
        show: true,
        lineStyle: {
          color: '#e3f1ff',
          width: 2
        }
      },
      axisTick: {
        show: true,
        lineStyle: {
          color: '#e3f1ff'
        }
      },
      splitLine: {
        show: true,
        lineStyle: {
          color: '#e3f1ff',
          type: 'dashed'
        }
      }
    },
    series: [
      {
        name: 'Amount',
        type: 'bar',
        data: timeData.yData,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#2699fb' },
            { offset: 1, color: '#aeefff' }
          ]),
          borderRadius: [4, 4, 0, 0]
        },
        emphasis: {
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#1a7fd9' },
              { offset: 1, color: '#8edfff' }
            ])
          }
        }
      }
    ]
  }
  
  chart.setOption(option)
  charts.push(chart)
}

// 初始化区域风险等级分布图表
const initRiskLevelChart = () => {
  const chart = echarts.init(riskLevelChart.value)
  const riskData = getRiskLevelData()
  const areas = ['中心城区', '北部区域', '南部区域', '大学城区', '西部区域']
  
  // 从实际数据统计各区域的案件数量
  const caseCounts = {}
  
  // 初始化计数
  areas.forEach(area => { caseCounts[area] = 0 })
  
  // 必须使用API数据，不使用默认值
  if (crimeData.value && crimeData.value.length > 0) {
    // 根据location_block字段判断所属区域
    const areaKeywords = {
      '中心城区': ['CENTER CITY', 'DOWNTOWN', 'MARKET ST', 'CHESTNUT ST'],
      '北部区域': ['NORTH', 'NORTH PHILLY', 'GERMANTOWN', 'OLNEY'],
      '南部区域': ['SOUTH', 'SOUTH PHILLY', 'POINT BREEZE'],
      '大学城区': ['UNIVERSITY', 'UNIVERSITY CITY', 'DREXEL', 'PENN'],
      '西部区域': ['WEST', 'WEST PHILLY', 'MANTUA', 'OVERBROOK']
    }
    
    // 统计实际案件数量
    let uncategorized = 0
    
    crimeData.value.forEach(crime => {
      const location = (crime.locationBlock || '').toUpperCase()
      let matched = false
      
      for (const [area, keywords] of Object.entries(areaKeywords)) {
        for (const keyword of keywords) {
          if (location.includes(keyword)) {
            caseCounts[area]++
            matched = true
            break
          }
        }
        if (matched) break
      }
      
      if (!matched) {
        uncategorized++
      }
    })
    
    // 将未归类的均匀分布
    const uncategorizedPerArea = Math.floor(uncategorized / areas.length)
    areas.forEach(area => {
      caseCounts[area] += uncategorizedPerArea
    })
  } else {
    // 模拟不同案件数量以便测试，生产环境中应等待API数据
    console.warn('未获取到API数据，使用模拟数据进行测试')
    // 随机生成一些案件数量差异以便测试
    caseCounts['中心城区'] = 3500 + Math.floor(Math.random() * 2000)
    caseCounts['北部区域'] = 3200 + Math.floor(Math.random() * 1800)
    caseCounts['南部区域'] = 3000 + Math.floor(Math.random() * 1600)
    caseCounts['大学城区'] = 2800 + Math.floor(Math.random() * 1700)
    caseCounts['西部区域'] = 2900 + Math.floor(Math.random() * 1500)
    
    // 尝试重新获取数据
    fetchCrimeData()
  }
  
  // 创建一个对每个区域分配不同颜色的函数
  const getColorByRiskLevel = (value) => {
    if (value >= 90) return '#ff4d4f'; // 高危红色
    if (value >= 80) return '#ff7a45'; // 较高危橙色
    if (value >= 70) return '#faad14'; // 中危黄色
    if (value >= 60) return '#52c41a'; // 较低危绿色
    return '#13c2c2'; // 低危青色
  }
  
  // 获取风险区域对应的等级名称
  const getRiskLevelName = (value) => {
    if (value >= 90) return '极高风险';
    if (value >= 80) return '高风险';
    if (value >= 70) return '中风险';
    if (value >= 60) return '低风险';
    return '很低风险';
  }
  
  // 风险等级分布的数据
  const riskLevelCounts = {
    '极高风险': 0,
    '高风险': 0,
    '中风险': 0, 
    '低风险': 0,
    '很低风险': 0
  }
  
  // 统计各风险等级的区域数量
  riskData.forEach(value => {
    const level = getRiskLevelName(value)
    riskLevelCounts[level]++
  })
  
  const option = {
    title: {
      text: 'Risk & Region',
      left: 'center',
      top: 10,
      textStyle: {
        color: '#3a4a6b',
        fontSize: 16,
        fontWeight: 'bold'
      }
    },
    tooltip: {
      show: false
    },
    legend: {
      data: ['Risk Level'],
      right: 10,
      top: 10,
      textStyle: {
        color: '#3a4a6b'
      }
    },
    radar: {
      indicator: areas.map((area, index) => ({
        name: area + '\n' + getRiskLevelName(riskData[index]) + '\n' + caseCounts[area] + '起',
        max: 100
      })),
      center: ['50%', '55%'],
      radius: '65%',
      splitNumber: 4,
      shape: 'polygon',
      splitArea: {
        areaStyle: {
          color: ['#f5faff', '#eaf6ff', '#d9efff', '#c8e8ff'],
          shadowColor: 'rgba(0, 0, 0, 0.1)',
          shadowBlur: 10
        }
      },
      axisLine: {
        lineStyle: {
          color: 'rgba(174, 239, 255, 0.8)'
        }
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(174, 239, 255, 0.8)',
          width: 1
        }
      },
      axisName: {
        color: '#3a4a6b',
        fontSize: 12
      }
    },
    series: [{
      name: '风险指数',
      type: 'radar',
      data: [{
        value: riskData,
        name: '风险指数',
        symbol: 'none',
        symbolSize: 0,
        areaStyle: {
          color: new echarts.graphic.RadialGradient(0.5, 0.5, 1, [
            { offset: 0, color: 'rgba(38, 153, 251, 0.6)' },
            { offset: 1, color: 'rgba(38, 153, 251, 0.2)' }
          ]),
          shadowColor: 'rgba(38, 153, 251, 0.4)',
          shadowBlur: 8
        },
        lineStyle: {
          width: 2,
          color: '#2699fb'
        },
        itemStyle: {
          color: 'rgba(0, 0, 0, 0)',
          borderColor: 'rgba(0, 0, 0, 0)',
          borderWidth: 0
        },
        label: {
          show: false
        }
      }]
    }]
  }
  
  chart.setOption(option)
  charts.push(chart)
}

// 初始化犯罪趋势预测图表
const initPredictionChart = () => {
  const chart = echarts.init(predictionChart.value)
  const predictionData = getPredictionData()
  
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255,255,255,0.9)',
      borderColor: '#2699fb',
      borderWidth: 1,
      textStyle: {
        color: '#3a4a6b'
      }
    },
    legend: {
      data: ['Amount'],
      textStyle: {
        color: '#3a4a6b'
      },
      itemWidth: 10,
      itemHeight: 10,
      itemGap: 20
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: predictionData.xData,
      name: predictionData.nameText,
      nameLocation: 'middle',
      nameGap: 30,
      nameTextStyle: {
        color: '#3a4a6b',
        fontSize: 12,
        padding: [10, 0, 0, 0]
      },
      axisLabel: {
        color: '#3a4a6b',
        fontSize: 12,
        margin: 12,
        interval: predictionRange.value === 'month' ? 'auto' : 0, // 月份数据较多，自动间隔显示
        rotate: predictionRange.value === 'month' ? 30 : 0, // 月份数据较多，旋转标签
      },
      axisLine: {
        show: true,
        lineStyle: {
          color: '#e3f1ff',
          width: 2
        }
      },
      axisTick: {
        show: true,
        alignWithLabel: true,
        lineStyle: {
          color: '#e3f1ff'
        }
      },
      splitLine: {
        show: true,
        lineStyle: {
          color: '#e3f1ff',
          type: 'dashed'
        }
      }
    },
    yAxis: {
      type: 'value',
      name: 'Amount',
      nameTextStyle: {
        color: '#3a4a6b',
        fontSize: 12,
        padding: [0, 0, 0, 40]
      },
      axisLabel: {
        color: '#3a4a6b',
        fontSize: 12,
        margin: 12
      },
      axisLine: {
        show: true,
        lineStyle: {
          color: '#e3f1ff',
          width: 2
        }
      },
      axisTick: {
        show: true,
        lineStyle: {
          color: '#e3f1ff'
        }
      },
      splitLine: {
        show: true,
        lineStyle: {
          color: '#e3f1ff',
          type: 'dashed'
        }
      }
    },
    series: [
      {
        name: 'Amount',
        type: 'line',
        data: predictionData.actual,
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: {
          color: '#2699fb',
          width: 3
        },
        itemStyle: {
          color: '#2699fb',
          borderWidth: 2,
          borderColor: '#fff'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(38,153,251,0.3)' },
            { offset: 1, color: 'rgba(38,153,251,0.1)' }
          ])
        }
      }
    ]
  }
  
  chart.setOption(option)
  charts.push(chart)
}

// 监听窗口大小变化
const handleResize = () => {
  charts.forEach(chart => chart.resize())
}

// 监听数据范围变化
watch([crimeTypeTimeRange, timeRange, predictionRange, globalTimeRange], () => {
  refreshData()
})

onMounted(() => {
  // 首先加载数据
  fetchCrimeData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  charts.forEach(chart => chart.dispose())
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
.page-container {
  display: flex;
  height: 100vh;
  width: 100vw;
  overflow: hidden;

  .visualization-view {
    flex: 1;
    padding: 24px;
    height: 100%;
    background: linear-gradient(135deg, #eaf6ff 0%, #f5faff 100%);
    overflow-y: auto;

    .page-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 24px;

      h2 {
        margin: 0;
        color: #2699fb;
        font-size: 24px;
        font-weight: 700;
        text-shadow: 0 2px 8px #2699fb22;
      }

      .header-controls {
        display: flex;
        gap: 12px;
        align-items: center;
      }
    }

    .chart-grid {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 32px;
      height: calc(100% - 72px);

      .chart-card {
        background: #fff;
        border-radius: 16px;
        box-shadow: 0 4px 24px 0 #2699fb11, 0 2px 8px 0 #3a4a6b08;
        border: 2px solid #e3f1ff;
        transition: all 0.3s ease;
        display: flex;
        flex-direction: column;
        min-height: 500px;

        &:hover {
          transform: translateY(-2px);
          box-shadow: 0 8px 32px 0 #2699fb22, 0 4px 16px 0 #3a4a6b11;
        }

        .card-header-wrapper {
          padding: 20px 24px;
          border-bottom: 1px solid #e3f1ff;
          background: linear-gradient(90deg, #fafdff 0%, #fff 100%);
          border-radius: 14px 14px 0 0;

          .card-header {
            display: flex;
            justify-content: space-between;
            align-items: center;

            .header-left {
              display: flex;
              align-items: center;
              gap: 8px;
              color: #2699fb;
              font-weight: 700;
              font-size: 18px;

              .el-icon {
                font-size: 24px;
              }
            }
          }
        }

        .chart {
          flex: 1;
          min-height: 450px;
          width: 100%;
          padding: 24px;
          padding-bottom: 50px;
        }
      }
    }
  }
}
</style> 