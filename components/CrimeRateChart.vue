<template>
  <div class="chart-container">
    <div class="chart-header">
      <h3>Crime Rate Prediction</h3>
    </div>
    
    <div class="chart-content">
      <div ref="chartRef" class="chart"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'

const chartRef = ref(null)
const chart = ref(null)

// 模拟数据
const xData = [
  '2025-11-16(Sun)', '2025-11-17(Mon)', '2025-11-18(Tue)', '2025-11-19(Wed)',
  '2025-11-20(Thu)', '2025-11-21(Fri)', '2025-11-22(Sat)', '2025-11-23(Sun)',
  '2025-11-24(Mon)', '2025-11-25(Tue)', '2025-11-26(Wed)', '2025-11-27(Thu)',
  '2025-11-28(Fri)', '2025-11-29(Sat)'
]
const yData = [
  0.034, 0.0995, 0.0681, 0.069, 0.2459, 0.3153, 0.0671, 0.2753, 0.1362, 0.0342, 0.0341, 0.4541, 0.3514, 0.1781
]

const colors = yData.map(v => v > 0.24 ? '#fa8072' : '#6ec6f3')

const renderChart = () => {
  if (!chartRef.value) return
  chart.value = echarts.init(chartRef.value)
  const option = {
    backgroundColor: 'transparent',
    title: {
      text: 'Crime Rate Over Time',
      left: 'center',
      top: 10,
      textStyle: {
        fontSize: 18
      }
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: params => {
        const p = params[0]
        return `${p.axisValue}<br/>Crime Rate: ${(p.data * 100).toFixed(2)}%`
      }
    },
    grid: {
      left: '5%',
      right: '5%',
      bottom: '18%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: xData,
      axisLabel: {
        rotate: 30,
        color: '#222',
        fontSize: 13,
        fontWeight: 'bold',
        formatter: value => value,
        margin: 12
      },
      axisLine: {
        lineStyle: { color: '#888' }
      }
    },
    yAxis: {
      type: 'value',
      min: 0,
      max: 0.5,
      axisLabel: {
        formatter: value => (value * 100).toFixed(0) + '%',
        color: '#222',
        fontSize: 13
      },
      name: 'Crime Rate',
      nameLocation: 'middle',
      nameGap: 45,
      nameTextStyle: {
        fontSize: 15
      },
      splitLine: {
        lineStyle: { color: '#eee', type: 'dashed' }
      }
    },
    series: [
      {
        type: 'bar',
        data: yData,
        itemStyle: {
          color: (params) => colors[params.dataIndex]
        },
        label: {
          show: true,
          position: 'top',
          formatter: p => (p.data * 100).toFixed(2) + '%',
          color: (params) => colors[params.dataIndex],
          fontWeight: 'bold',
          fontSize: 13,
          rotate: 0
        },
        barWidth: 32
      }
    ]
  }
  chart.value.setOption(option)
}

onMounted(() => {
  renderChart()
  window.addEventListener('resize', () => {
    if (chart.value) chart.value.resize()
  })
})

onUnmounted(() => {
  if (chart.value) chart.value.dispose()
})
</script>

<style lang="scss" scoped>
.chart-container {
  background: linear-gradient(135deg, #fafdff 0%, #eaf6ff 100%);
  border-radius: 10px;
  box-shadow: 0 4px 20px rgba(38, 153, 251, 0.15);
  padding: 20px;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: flex-start;

  .chart-header {
    display: flex;
    flex-direction: column;
    margin-bottom: 15px;

    h3 {
      color: #3a4a6b;
      margin: 0;
      font-size: 18px;
      font-weight: bold;
    }
  }

  .chart-content {
    flex: 1;
    position: relative;

    .chart {
      width: 100%;
      height: 100%;
      min-height: 350px;
    }
  }
}
</style> 