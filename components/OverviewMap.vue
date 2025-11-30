<template>
  <div class="map-container">
    <div ref="googleMap" class="map"></div>
    
    <div class="map-controls">
      <el-card class="control-panel" shadow="hover">
        <template #header>
          <div class="panel-header">
            <span>Heat Map</span>
            <el-switch
              v-model="showHeatmap"
              active-text="On"
              inactive-text="分布点"
              inline-prompt
              active-color="#2699fb"
              inactive-color="#67C23A"
            />
          </div>
        </template>
        
        <div class="control-content">
          <el-select v-model="selectedArea" placeholder="选择区域" size="small" style="width: 120px">
            <el-option label="Philadelphia" value="philadelphia" />
            <el-option label="Center City" value="center_city" />
            <el-option label="University City" value="university_city" />
            <el-option label="South Philly" value="south_philly" />
            <el-option label="North Philly" value="north_philly" />
          </el-select>
        </div>
      </el-card>
    </div>

    <div class="map-legend">
      <el-card class="legend-panel" shadow="hover">
        <template #header>
          <div class="panel-header">
            <span>Risk Level</span>
          </div>
        </template>
        
        <div class="legend-content">
          <div class="legend-item" v-for="(item, index) in legendItems" :key="index">
            <div class="legend-color" :style="{ backgroundColor: item.color }"></div>
            <span>{{ item.label }}</span>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import request from '@/utils/request'

const GOOGLE_MAPS_API_KEY = 'AIzaSyA90ap0kX7QpMIctbfiPHPSDOaE-WoAfek'

const googleMap = ref(null)
const map = ref(null)
const showHeatmap = ref(true)
const selectedArea = ref('philadelphia')
const crimeData = ref([])
const loading = ref(false)

const legendItems = [
  { color: '#ff4d4f', label: 'High' },
  { color: '#faad14', label: 'Medium' },
  { color: '#67C23A', label: 'Low' },
  { color: '#2699fb', label: 'Safe' }
]

// 费城不同区域的中心坐标
const areaCoordinates = {
  philadelphia: { lat: 39.9526, lng: -75.1652 },
  center_city: { lat: 39.9526, lng: -75.1652 },
  university_city: { lat: 39.9522, lng: -75.1932 },
  south_philly: { lat: 39.9257, lng: -75.1627 },
  north_philly: { lat: 39.9821, lng: -75.1297 }
}

// 根据犯罪类型设置风险值
const getRiskValue = (crimeType) => {
  const riskMap = {
    'Aggravated Assault Firearm': 95,    // 持械严重袭击
    'Robbery Firearm': 95,               // 持械抢劫
    'Robbery No Firearm': 85,            // 非持械抢劫
    'Burglary Residential': 75,          // 住宅入室盗窃
    'Burglary Non-Residential': 70,      // 非住宅入室盗窃
    'Theft from Vehicle': 65,            // 车内盗窃
    'Theft of Vehicle': 80,              // 车辆盗窃
    'Other Assaults': 65,                // 其他袭击
    'Arson': 80,                         // 纵火
    'Vandalism': 60,                     // 破坏公物
    'Narcotic / Drug Law Violations': 75, // 毒品违法
    'Disorderly Conduct': 55,            // 扰乱治安
    'Public Drunkenness': 50,            // 公共场合醉酒
    'All Other Offenses': 45             // 其他违法行为
  }
  return riskMap[crimeType] || 50
}

// 获取犯罪数据
const fetchCrimeData = async () => {
  try {
    loading.value = true
    const response = await request({
      url: '/api/crime/data',
      method: 'get',
      params: {
        current: 1,
        size: 1000
      }
    })
    
    if (response && response.data && response.data.records) {
      crimeData.value = response.data.records.map(crime => ({
        lat: parseFloat(crime.lat) || 0,
        lng: parseFloat(crime.lng) || 0,
        value: getRiskValue(crime.textGeneralCode),
        type: crime.textGeneralCode,
        location: crime.locationBlock,
        time: crime.dispatchDateTime
      })).filter(point => point.lat !== 0 && point.lng !== 0)
      
      console.log(`加载了 ${crimeData.value.length} 条犯罪数据`)
      
      if (map.value) {
        if (showHeatmap.value) {
          initHeatmap()
        } else {
          initMarkers()
        }
      }
    } else {
      console.error('获取犯罪数据失败:', response)
      // 如果API请求失败，使用模拟数据
      useMockData()
    }
  } catch (error) {
    console.error('获取犯罪数据错误:', error)
    // 如果API请求失败，使用模拟数据
    useMockData()
  } finally {
    loading.value = false
  }
}

// 如果API请求失败，使用模拟数据
const useMockData = () => {
  crimeData.value = mockDataPoints
  if (map.value) {
    if (showHeatmap.value) {
      initHeatmap()
    } else {
      initMarkers()
    }
  }
}

// 模拟数据点 - 基于实际犯罪数据
const mockDataPoints = [
  // 高风险区域 - 中心城
  { lat: 39.95332013, lng: -75.16389365, value: 95, type: 'Robbery Firearm', location: '1400 BLOCK JOHN F KENNEDY BLVD' },
  { lat: 39.94974891, lng: -75.16036784, value: 95, type: 'Aggravated Assault Firearm', location: '100 BLOCK S 12TH ST' },
  { lat: 39.95131633, lng: -75.16590749, value: 90, type: 'Robbery No Firearm', location: '1500 BLOCK CHESTNUT ST' },
  { lat: 39.9526, lng: -75.1652, value: 92, type: 'Aggravated Assault Firearm', location: 'CENTER CITY' },
  
  // 高风险区域 - 北费城
  { lat: 39.97656888, lng: -75.23479282, value: 95, type: 'Aggravated Assault Firearm', location: '5600 BLOCK LANSDOWNE AV' },
  { lat: 39.982026, lng: -75.223747, value: 88, type: 'Robbery Firearm', location: 'N 52ND ST & N GEORGES HILL DR' },
  { lat: 39.9856, lng: -75.1297, value: 85, type: 'Theft of Vehicle', location: 'N PHILADELPHIA' },
  
  // 中高风险区域
  { lat: 39.9632464, lng: -75.20074162, value: 75, type: 'Burglary Residential', location: '3900 BLOCK HAVERFORD AV' },
  { lat: 39.982026, lng: -75.223747, value: 80, type: 'Arson', location: 'N 52ND ST & N GEORGES HILL DR' },
  { lat: 39.9522, lng: -75.1932, value: 78, type: 'Narcotic / Drug Law Violations', location: 'UNIVERSITY CITY' },
  { lat: 39.9526, lng: -75.1652, value: 82, type: 'Robbery No Firearm', location: 'CENTER CITY' },
  
  // 中等风险区域 - 南费城
  { lat: 40.07320376, lng: -75.02899518, value: 65, type: 'Other Assaults', location: '9200 BLOCK BLUE GRASS RD' },
  { lat: 40.04449427, lng: -75.02668025, value: 65, type: 'Theft from Vehicle', location: '8100 BLOCK LEON ST' },
  { lat: 40.0737683, lng: -75.02037515, value: 65, type: 'Vandalism', location: '2700 BLOCK Grant Ave' },
  { lat: 39.9257, lng: -75.1627, value: 68, type: 'Disorderly Conduct', location: 'SOUTH PHILADELPHIA' },
  { lat: 39.9285, lng: -75.1567, value: 62, type: 'Burglary Non-Residential', location: 'SOUTH PHILADELPHIA' },
  
  // 中等风险区域 - 其他区域
  { lat: 40.02292268, lng: -75.04672817, value: 70, type: 'Robbery No Firearm', location: '6600 BLOCK HEGERMAN ST' },
  { lat: 39.996783, lng: -75.153985, value: 60, type: 'Other Assaults', location: 'N BROAD ST & W GLENWOOD AV' },
  { lat: 40.08069137, lng: -74.97776507, value: 55, type: 'Public Drunkenness', location: '3800 BLOCK CHALFONT DR' },
  
  // 低风险区域
  { lat: 39.996783, lng: -75.153985, value: 45, type: 'All Other Offenses', location: 'N BROAD ST & W GLENWOOD AV' },
  { lat: 40.08069137, lng: -74.97776507, value: 45, type: 'All Other Offenses', location: '3800 BLOCK CHALFONT DR' },
  { lat: 39.9526, lng: -75.1652, value: 40, type: 'All Other Offenses', location: 'CENTER CITY' },
  { lat: 39.9522, lng: -75.1932, value: 35, type: 'All Other Offenses', location: 'UNIVERSITY CITY' },
  { lat: 39.9257, lng: -75.1627, value: 30, type: 'All Other Offenses', location: 'SOUTH PHILADELPHIA' },
  
  // 额外添加的数据点
  { lat: 39.9585, lng: -75.1723, value: 85, type: 'Robbery No Firearm', location: 'RITTENHOUSE SQUARE' },
  { lat: 39.9485, lng: -75.1567, value: 75, type: 'Burglary Residential', location: 'OLD CITY' },
  { lat: 39.9625, lng: -75.1867, value: 65, type: 'Other Assaults', location: 'POWELTON VILLAGE' },
  { lat: 39.9385, lng: -75.1467, value: 55, type: 'Disorderly Conduct', location: 'QUEEN VILLAGE' },
  { lat: 39.9725, lng: -75.1967, value: 45, type: 'All Other Offenses', location: 'SPRUCE HILL' }
]

let heatmap = null
let markers = []

const initMap = () => {
  if (!googleMap.value) return

  map.value = new google.maps.Map(googleMap.value, {
    center: areaCoordinates[selectedArea.value],
    zoom: 12,
    styles: [
      {
        featureType: 'all',
        elementType: 'all',
        stylers: [{ visibility: 'on' }]
      }
    ]
  })

  // 获取真实数据
  fetchCrimeData()
}

const initHeatmap = () => {
  if (heatmap) {
    heatmap.setMap(null)
  }

  const dataToUse = crimeData.value && crimeData.value.length > 0 ? crimeData.value : mockDataPoints

  const heatmapData = dataToUse.map(point => ({
    location: new google.maps.LatLng(point.lat, point.lng),
    weight: point.value
  }))

  heatmap = new google.maps.visualization.HeatmapLayer({
    data: heatmapData,
    map: map.value,
    radius: 20,
    opacity: 0.8
  })
}

const initMarkers = () => {
  // Clear existing markers
  markers.forEach(marker => marker.setMap(null))
  markers = []

  const dataToUse = crimeData.value && crimeData.value.length > 0 ? crimeData.value : mockDataPoints

  dataToUse.forEach(point => {
    const marker = new google.maps.Marker({
      position: { lat: point.lat, lng: point.lng },
      map: map.value,
      title: `${point.type}\n${point.location}\n风险值: ${point.value}`,
      icon: {
        path: google.maps.SymbolPath.CIRCLE,
        scale: point.value / 5,
        fillColor: getColorByValue(point.value),
        fillOpacity: 0.8,
        strokeWeight: 1,
        strokeColor: '#fff'
      }
    })
    markers.push(marker)
  })
}

const getColorByValue = (value) => {
  if (value >= 80) return '#ff4d4f'
  if (value >= 60) return '#faad14'
  if (value >= 40) return '#67C23A'
  return '#2699fb'
}

watch([showHeatmap, selectedArea], () => {
  if (map.value) {
    map.value.setCenter(areaCoordinates[selectedArea.value])
    if (showHeatmap.value) {
      initHeatmap()
    } else {
      initMarkers()
    }
  }
})

onMounted(() => {
  // Load Google Maps API
  const script = document.createElement('script')
  script.src = `https://maps.googleapis.com/maps/api/js?key=${GOOGLE_MAPS_API_KEY}&libraries=visualization`
  script.async = true
  script.defer = true
  script.onload = initMap
  document.head.appendChild(script)
})

onUnmounted(() => {
  if (map.value) {
    map.value = null
  }
  if (heatmap) {
    heatmap.setMap(null)
  }
  markers.forEach(marker => marker.setMap(null))
})
</script>

<style lang="scss" scoped>
.map-container {
  position: relative;
  width: 100%;
  height: 100%;
  background: #fafdff;
  border-radius: 16px;
  box-shadow: 0 4px 24px 0 #2699fb11, 0 2px 8px 0 #3a4a6b08;
  overflow: hidden;
  border: 2px solid #e3f1ff;

  .map {
    width: 100%;
    height: 100%;
    border-radius: 16px;
  }

  .map-controls {
    position: absolute;
    top: 24px;
    right: 28px;
    z-index: 100;

    .control-panel {
      background: rgba(255,255,255,0.95);
      border: 1.5px solid #2699fb33;
      border-radius: 14px;
      box-shadow: 0 2px 12px #2699fb22;
      min-width: 220px;

      .panel-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        color: #2699fb;
        font-weight: 700;
        font-size: 16px;
      }

      .control-content {
        display: flex;
        flex-direction: column;
        gap: 12px;
        margin-top: 8px;

        :deep(.el-select) {
          .el-input__wrapper {
            background: transparent;
            box-shadow: none;
            border: 1px solid #e3f1ff;
            color: #2699fb;
          }
        }
      }
    }
  }

  .map-legend {
    position: absolute;
    bottom: 24px;
    right: 28px;
    z-index: 100;

    .legend-panel {
      background: rgba(255,255,255,0.95);
      border: 1.5px solid #2699fb33;
      border-radius: 14px;
      box-shadow: 0 2px 12px #2699fb22;
      min-width: 180px;

      .panel-header {
        color: #2699fb;
        font-weight: 700;
        font-size: 16px;
      }

      .legend-content {
        display: flex;
        flex-direction: column;
        gap: 10px;
        margin-top: 8px;

        .legend-item {
          display: flex;
          align-items: center;
          gap: 10px;
          color: #3a4a6b;
          font-size: 15px;

          .legend-color {
            width: 22px;
            height: 22px;
            border-radius: 6px;
            border: 2px solid #e3f1ff;
            box-shadow: 0 2px 8px #2699fb22;
          }
        }
      }
    }
  }
}
</style> 