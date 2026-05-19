<template>
  <div class="home">
    <div class="welcome-card">
      <h2>欢迎使用实验室设备预约系统</h2>
      <p>高效管理实验室设备，合理规划使用时间</p>
    </div>

    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon">🔧</div>
        <div class="stat-info">
          <h3>{{ equipmentCount }}</h3>
          <p>设备总数</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">📅</div>
        <div class="stat-info">
          <h3>{{ reservationCount }}</h3>
          <p>预约记录</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">👥</div>
        <div class="stat-info">
          <h3>{{ userCount }}</h3>
          <p>注册用户</p>
        </div>
      </div>
    </div>

    <div class="notifications-section">
      <h3>📢 系统通知</h3>
      <div v-if="notifications.length === 0" class="empty-state">
        暂无通知
      </div>
      <ul v-else class="notification-list">
        <li v-for="(note, index) in notifications" :key="index" :class="{ 'overdue-note': isOverdueNote(note) }">
          <span v-if="isOverdueNote(note)" class="warning-icon">⚠️</span>
          {{ note }}
        </li>
      </ul>
    </div>

    <div class="quick-actions">
      <h3>⚡ 快捷操作</h3>
      <div class="action-buttons">
        <router-link to="/equipments" class="action-btn">
          查看设备列表
        </router-link>
        <router-link to="/reservations" class="action-btn primary">
          新建预约
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'

const equipmentCount = ref(0)
const reservationCount = ref(0)
const userCount = ref(0)
const notifications = ref([])

const isOverdueNote = (note) => {
  return note.includes('超时') || note.includes('违规')
}

onMounted(async () => {
  try {
    const [eqRes, resRes, userRes, noteRes] = await Promise.all([
      api.get('/equipments'),
      api.get('/reservations'),
      api.get('/users'),
      api.get('/notifications')
    ])
    equipmentCount.value = eqRes.data.length
    reservationCount.value = resRes.data.length
    userCount.value = userRes.data.length
    notifications.value = noteRes.data.slice(-5).reverse()
  } catch (e) {
    console.error('加载数据失败', e)
  }
})
</script>

<style scoped>
.home {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.welcome-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 2rem;
  border-radius: 12px;
  text-align: center;
}

.welcome-card h2 {
  margin-bottom: 0.5rem;
  font-size: 1.75rem;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1.5rem;
}

.stat-card {
  background: white;
  padding: 1.5rem;
  border-radius: 12px;
  display: flex;
  align-items: center;
  gap: 1rem;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}

.stat-icon {
  font-size: 2.5rem;
}

.stat-info h3 {
  font-size: 2rem;
  color: #333;
  margin-bottom: 0.25rem;
}

.stat-info p {
  color: #666;
  font-size: 0.9rem;
}

.notifications-section,
.quick-actions {
  background: white;
  padding: 1.5rem;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}

.notifications-section h3,
.quick-actions h3 {
  margin-bottom: 1rem;
  color: #333;
}

.empty-state {
  color: #999;
  text-align: center;
  padding: 1rem;
}

.notification-list {
  list-style: none;
}

.notification-list li {
  padding: 0.75rem 1rem;
  background: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 0.5rem;
  color: #555;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.notification-list li.overdue-note {
  background: linear-gradient(135deg, #fff5f5 0%, #fff3cd 100%);
  border-left: 4px solid #dc3545;
  color: #721c24;
  font-weight: 500;
  animation: note-pulse 2s infinite;
}

@keyframes note-pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.85;
  }
}

.warning-icon {
  font-size: 1.2rem;
}

.action-buttons {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.action-btn {
  padding: 0.75rem 1.5rem;
  background: #e9ecef;
  color: #495057;
  border: none;
  border-radius: 8px;
  text-decoration: none;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.action-btn.primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}
</style>
