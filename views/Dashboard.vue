<template>
  <div class="dashboard">
    <Header class="dashboard-header" />
    <div class="dashboard-body">
      <Sidebar class="dashboard-sidebar" />
      <div class="dashboard-main">
        <div class="main-content">
          <div class="map-info-row">
            <div class="map-section">
              <OverviewMap />
            </div>
            <div class="info-section">
              <InfoPanel />
            </div>
          </div>
          <div class="chart-section">
            <CrimeRateChart />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import Header from '@/components/Header.vue'
import Sidebar from '@/components/Sidebar.vue'
import OverviewMap from '@/components/OverviewMap.vue'
import CrimeRateChart from '@/components/CrimeRateChart.vue'
import InfoPanel from '@/components/InfoPanel.vue'
</script>

<style lang="scss" scoped>
.dashboard {
  min-height: 100vh;
  background: linear-gradient(135deg, #eaf6ff 0%, #f5faff 100%);
  display: flex;
  flex-direction: column;

  .dashboard-header {
    flex-shrink: 0;
    box-shadow: 0 2px 8px rgba(38,153,251,0.04);
    z-index: 10;
  }

  .dashboard-body {
    flex: 1;
    display: flex;
    overflow: hidden;
    padding: 32px 0 32px 0;
    .dashboard-sidebar {
      width: 240px;
      background: #fff;
      box-shadow: 2px 0 16px 0 #2699fb11;
      z-index: 5;
      margin-left: 32px;
      border-radius: 24px;
      height: calc(100vh - 104px);
      align-self: flex-start;
    }
    .dashboard-main {
      flex: 1;
      display: flex;
      flex-direction: column;
      padding: 0 40px 0 40px;
      overflow: visible;
      .main-content {
        width: 100%;
        display: flex;
        flex-direction: column;
        gap: 32px;
        .map-info-row {
          display: flex;
          flex-direction: row;
          gap: 32px;
          align-items: stretch;
        }
        .map-section {
          flex: 2.7;
          min-width: 0;
          display: flex;
          align-items: stretch;
        }
        .info-section {
          flex: 1;
          min-width: 340px;
          max-width: 400px;
          display: flex;
          align-items: stretch;
        }
        .chart-section {
          margin-top: 0;
          width: 100%;
          min-height: 320px;
          display: flex;
          align-items: stretch;
          > * {
            flex: 1;
          }
        }
      }
    }
  }
}

// 自定义滚动条样式
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}
::-webkit-scrollbar-track {
  background: rgba(200, 200, 200, 0.1);
  border-radius: 3px;
}
::-webkit-scrollbar-thumb {
  background: rgba(64, 158, 255, 0.2);
  border-radius: 3px;
  &:hover {
    background: rgba(64, 158, 255, 0.3);
  }
}
</style> 