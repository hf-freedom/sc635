<template>
  <div class="statistics">
    <h2>📊 数据统计</h2>

    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon">📅</div>
        <div class="stat-content">
          <h3>{{ stats.totalReservations }}</h3>
          <p>总预约数</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">🔧</div>
        <div class="stat-content">
          <h3>{{ stats.totalEquipments }}</h3>
          <p>设备总数</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">👥</div>
        <div class="stat-content">
          <h3>{{ stats.totalUsers }}</h3>
          <p>用户总数</p>
        </div>
      </div>
      <div :class="['stat-card', { 'warning': stats.overdueCount > 0 }]">
        <div class="stat-icon">⏰</div>
        <div class="stat-content">
          <h3>{{ stats.overdueCount }}</h3>
          <p>超时未归还</p>
        </div>
      </div>
      <div :class="['stat-card', { 'warning': stats.pendingApprovalCount > 0 }]">
        <div class="stat-icon">⏳</div>
        <div class="stat-content">
          <h3>{{ stats.pendingApprovalCount }}</h3>
          <p>待审批预约</p>
        </div>
      </div>
    </div>

    <div class="charts-section">
      <div class="chart-card">
        <h3>📉 预约取消率</h3>
        <div class="rate-display">
          <div class="rate-circle">
            <span class="rate-value">{{ stats.cancellationRate.toFixed(1) }}%</span>
          </div>
        </div>
      </div>

      <div class="chart-card">
        <h3>⏰ 故障总时长</h3>
        <div class="time-display">
          <span class="time-value">{{ Math.floor(stats.totalFaultDurationMinutes / 60) }}</span>
          <span class="time-unit">小时</span>
          <span class="time-value">{{ stats.totalFaultDurationMinutes % 60 }}</span>
          <span class="time-unit">分钟</span>
        </div>
      </div>
    </div>

    <div class="equipment-section">
      <h3>🔧 设备使用率</h3>
      <div v-if="equipments.length === 0" class="empty-state">
        暂无设备数据
      </div>
      <div class="usage-list">
        <div v-for="eq in equipments" :key="eq.id" class="usage-item">
          <div class="usage-header">
            <span class="eq-name">{{ eq.name }}</span>
            <span class="usage-percent">{{ (stats.equipmentUsageRates[eq.id] || 0).toFixed(1) }}%</span>
          </div>
          <div class="usage-bar-container">
            <div 
              class="usage-bar" 
              :style="{ width: Math.min(stats.equipmentUsageRates[eq.id] || 0, 100) + '%' }"
            ></div>
          </div>
        </div>
      </div>
    </div>

    <div class="fault-section">
      <h3>⚠️ 故障报告记录</h3>
      <div v-if="faultReports.length === 0" class="empty-state">
        暂无故障报告
      </div>
      <div v-else class="fault-list">
        <div v-for="report in faultReports" :key="report.id" class="fault-item">
          <div class="fault-header">
            <span class="fault-id">故障 #{{ report.id }}</span>
            <span :class="['fault-status', report.resolved ? 'resolved' : 'pending']">
              {{ report.resolved ? '已修复' : '待修复' }}
            </span>
          </div>
          <p class="fault-detail">设备ID: {{ report.equipmentId }} | 上报人ID: {{ report.reporterId }}</p>
          <p class="fault-desc">描述: {{ report.description }}</p>
          <p class="fault-time">上报时间: {{ report.createdAt }}</p>
        </div>
      </div>
    </div>

    <div class="users-section">
      <h3>👤 用户状态</h3>
      <div class="user-list">
        <div v-for="user in users" :key="user.id" class="user-item">
          <div class="user-info">
            <span class="user-name">{{ user.username }}</span>
            <span class="user-email">{{ user.email }}</span>
          </div>
          <div class="user-status">
            <span class="violation-count">违规次数: {{ user.violationCount || 0 }}</span>
            <span v-if="user.restricted" class="restricted-badge">🚫 已限制高价值设备预约</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'

const stats = ref({
  cancellationRate: 0,
  equipmentUsageRates: {},
  totalFaultDurationMinutes: 0,
  totalReservations: 0,
  totalEquipments: 0,
  totalUsers: 0,
  overdueCount: 0,
  pendingApprovalCount: 0
})
const equipments = ref([])
const faultReports = ref([])
const users = ref([])

onMounted(async () => {
  try {
    const [statsRes, eqRes, faultRes, userRes] = await Promise.all([
      api.get('/statistics'),
      api.get('/equipments'),
      api.get('/faults'),
      api.get('/users')
    ])
    stats.value = statsRes.data
    equipments.value = eqRes.data
    faultReports.value = faultRes.data
    users.value = userRes.data
  } catch (e) {
    console.error('加载数据失败', e)
  }
})
</script>

<style scoped>
.statistics h2 {
  margin-bottom: 1.5rem;
  color: #333;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.stat-card {
  background: white;
  padding: 1.5rem;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  display: flex;
  align-items: center;
  gap: 1rem;
  transition: all 0.3s;
}

.stat-card.warning {
  background: linear-gradient(135deg, #fff5f5 0%, #fff3cd 100%);
  border: 2px solid #dc3545;
  animation: warning-pulse 2s infinite;
}

@keyframes warning-pulse {
  0%, 100% {
    box-shadow: 0 2px 8px rgba(220, 53, 69, 0.2);
  }
  50% {
    box-shadow: 0 4px 16px rgba(220, 53, 69, 0.4);
  }
}

.stat-icon {
  font-size: 3rem;
}

.stat-content h3 {
  font-size: 2.5rem;
  color: #333;
  margin-bottom: 0.25rem;
}

.stat-content p {
  color: #666;
  font-size: 1rem;
}

.charts-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.chart-card {
  background: white;
  padding: 2rem;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}

.chart-card h3 {
  margin-bottom: 1.5rem;
  color: #444;
  font-size: 1.1rem;
}

.rate-display {
  display: flex;
  justify-content: center;
}

.rate-circle {
  width: 150px;
  height: 150px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.rate-value {
  color: white;
  font-size: 2rem;
  font-weight: 600;
}

.time-display {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.time-value {
  font-size: 2.5rem;
  font-weight: 600;
  color: #333;
}

.time-unit {
  font-size: 1rem;
  color: #666;
  margin-right: 0.5rem;
}

.equipment-section,
.fault-section,
.users-section {
  background: white;
  padding: 1.5rem;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  margin-bottom: 1.5rem;
}

.equipment-section h3,
.fault-section h3,
.users-section h3 {
  margin-bottom: 1.25rem;
  color: #444;
  font-size: 1.1rem;
}

.empty-state {
  text-align: center;
  color: #999;
  padding: 2rem;
}

.usage-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.usage-item {
  padding: 1rem;
  background: #f8f9fa;
  border-radius: 8px;
}

.usage-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 0.75rem;
}

.eq-name {
  font-weight: 500;
  color: #333;
}

.usage-percent {
  color: #667eea;
  font-weight: 600;
}

.usage-bar-container {
  width: 100%;
  height: 10px;
  background: #e9ecef;
  border-radius: 5px;
  overflow: hidden;
}

.usage-bar {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 5px;
  transition: width 0.3s;
}

.fault-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.fault-item {
  padding: 1rem;
  background: #f8f9fa;
  border-radius: 8px;
}

.fault-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 0.5rem;
}

.fault-id {
  font-weight: 500;
  color: #333;
}

.fault-status {
  padding: 0.25rem 0.6rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 500;
}

.fault-status.resolved {
  background: #d4edda;
  color: #155724;
}

.fault-status.pending {
  background: #f8d7da;
  color: #721c24;
}

.fault-detail,
.fault-desc,
.fault-time {
  color: #666;
  font-size: 0.9rem;
  margin-bottom: 0.25rem;
}

.user-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.user-item {
  padding: 1rem;
  background: #f8f9fa;
  border-radius: 8px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 1rem;
}

.user-name {
  font-weight: 500;
  color: #333;
  margin-right: 1rem;
}

.user-email {
  color: #666;
  font-size: 0.9rem;
}

.user-status {
  display: flex;
  align-items: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.violation-count {
  color: #666;
  font-size: 0.9rem;
}

.restricted-badge {
  background: #f8d7da;
  color: #721c24;
  padding: 0.3rem 0.7rem;
  border-radius: 6px;
  font-size: 0.85rem;
  font-weight: 500;
}
</style>
