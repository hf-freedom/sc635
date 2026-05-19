<template>
  <div class="reservations">
    <h2>📅 预约管理</h2>

    <div v-if="overdueReservations.length > 0" class="overdue-section">
      <h3>⚠️ 超时未归还预约</h3>
      <div class="reservation-list">
        <div v-for="res in overdueReservations" :key="res.id" class="reservation-card overdue">
          <div class="res-info">
            <div class="res-header">
              <h4>预约 #{{ res.id }}</h4>
              <span class="status-badge OVERDUE">已超时</span>
            </div>
            <p class="detail">设备ID: {{ res.equipmentId }} | 用户ID: {{ res.userId }}</p>
            <p class="time">
              {{ res.startTime }} 至 {{ res.endTime }}
            </p>
            <div class="safety-status">
              <span v-if="res.safetyConfirmed" class="safety-confirmed">✅ 已完成安全确认</span>
              <span v-else class="safety-pending">⚠️ 未完成安全确认</span>
            </div>
            <p class="overdue-warning">
              ⚠️ 预约已超时未归还，请尽快处理并确认归还！
            </p>
          </div>
          <div class="res-actions">
            <button class="btn btn-return" @click="handleReturn(res.id)">
              ✅ 确认归还
            </button>
          </div>
        </div>
      </div>
    </div>

    <div v-if="pendingApprovals.length > 0" class="approval-section">
      <h3>⏳ 待审批预约</h3>
      <div class="reservation-list">
        <div v-for="res in pendingApprovals" :key="res.id" class="reservation-card approval">
          <div class="res-info">
            <h4>设备ID: {{ res.equipmentId }} | 用户ID: {{ res.userId }}</h4>
            <p class="time">
              {{ res.startTime }} 至 {{ res.endTime }}
            </p>
            <p class="reason">预约时长超过4小时，需要管理员审批</p>
          </div>
          <div class="res-actions">
            <button class="btn btn-success" @click="approveReservation(res.id, true)">
              批准
            </button>
            <button class="btn btn-danger" @click="approveReservation(res.id, false)">
              拒绝
            </button>
          </div>
        </div>
      </div>
    </div>

    <h3>📋 所有预约记录</h3>
    <div v-if="reservations.length === 0" class="empty-state">
      暂无预约记录
    </div>
    <div class="reservation-list">
      <div v-for="res in reservations" :key="res.id" :class="['reservation-card', { 'needs-safety': res.status === 'APPROVED' && !res.safetyConfirmed }]">
        <div class="res-info">
          <div class="res-header">
            <h4>预约 #{{ res.id }}</h4>
            <span :class="['status-badge', res.status]">
              {{ getStatusText(res.status) }}
            </span>
          </div>
          <p class="detail">设备ID: {{ res.equipmentId }} | 用户ID: {{ res.userId }}</p>
          <p class="time">
            {{ res.startTime }} 至 {{ res.endTime }}
          </p>
          <div class="safety-status">
            <span v-if="res.safetyConfirmed" class="safety-confirmed">✅ 已完成安全确认</span>
            <span v-else class="safety-pending">⚠️ 未完成安全确认</span>
          </div>
          <div v-if="res.isOverdue" class="overdue-badge">
            ⚠️ 已超时未归还
          </div>
        </div>
        <div class="res-actions">
          <button 
            v-if="res.status === 'APPROVED' && !res.safetyConfirmed"
            class="btn btn-safety" 
            @click="confirmSafety(res.id)"
          >
            🔐 完成安全确认
          </button>
          <span v-if="res.status === 'APPROVED' && res.safetyConfirmed" class="success-tag">
            ✅ 安全已确认
          </span>
          <button 
            v-if="res.status === 'APPROVED' || res.status === 'PENDING_APPROVAL'"
            class="btn btn-danger" 
            @click="cancelReservation(res.id)"
          >
            取消预约
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import api from '../api'

const reservations = ref([])

const pendingApprovals = computed(() => {
  return reservations.value.filter(r => r.status === 'PENDING_APPROVAL')
})

const getStatusText = (status) => {
  const map = {
    'PENDING_APPROVAL': '待审批',
    'APPROVED': '已批准',
    'REJECTED': '已拒绝',
    'CANCELLED': '已取消',
    'COMPLETED': '已完成',
    'WAITLIST': '候补'
  }
  return map[status] || status
}

const approveReservation = async (id, approved) => {
  try {
    await api.put(`/reservations/${id}/approve`, { approved })
    alert(approved ? '预约已批准' : '预约已拒绝')
    loadReservations()
  } catch (e) {
    alert('操作失败')
  }
}

const confirmSafety = async (id) => {
  try {
    await api.put(`/reservations/${id}/safety`)
    alert('安全确认已完成')
    loadReservations()
  } catch (e) {
    alert('操作失败')
  }
}

const cancelReservation = async (id) => {
  if (!confirm('确定要取消该预约吗？')) return
  try {
    await api.put(`/reservations/${id}/cancel`, { reason: '用户取消' })
    alert('预约已取消，若有候补预约将自动通知')
    loadReservations()
  } catch (e) {
    alert('操作失败')
  }
}

const loadReservations = async () => {
  const res = await api.get('/reservations')
  reservations.value = res.data.sort((a, b) => b.id - a.id)
}

import { computed } from 'vue'

onMounted(loadReservations)
</script>

<style scoped>
.reservations h2 {
  margin-bottom: 1.5rem;
  color: #333;
}

.reservations h3 {
  margin: 2rem 0 1rem;
  color: #444;
  font-size: 1.1rem;
}

.approval-section {
  background: #fff9db;
  padding: 1.5rem;
  border-radius: 12px;
  margin-bottom: 2rem;
}

.approval-section h3 {
  margin-top: 0;
  color: #856404;
}

.empty-state {
  background: white;
  padding: 3rem;
  text-align: center;
  border-radius: 12px;
  color: #999;
}

.reservation-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.reservation-card {
  background: white;
  padding: 1.5rem;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1.5rem;
  transition: all 0.3s;
}

.reservation-card:hover {
  box-shadow: 0 4px 16px rgba(0,0,0,0.12);
}

.reservation-card.needs-safety {
  border: 2px solid #667eea;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
}

.reservation-card.approval {
  background: #fff9db;
}

.res-header {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 0.5rem;
}

.res-header h4 {
  color: #333;
  font-size: 1rem;
}

.status-badge {
  padding: 0.25rem 0.6rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 500;
}

.status-badge.APPROVED {
  background: #d4edda;
  color: #155724;
}

.status-badge.PENDING_APPROVAL {
  background: #fff3cd;
  color: #856404;
}

.status-badge.CANCELLED,
.status-badge.REJECTED {
  background: #f8d7da;
  color: #721c24;
}

.detail {
  color: #666;
  margin-bottom: 0.5rem;
  font-size: 0.9rem;
}

.time {
  color: #555;
  font-weight: 500;
  margin-bottom: 0.75rem;
}

.safety-status {
  margin-bottom: 0.5rem;
}

.safety-confirmed {
  color: #155724;
  font-size: 0.9rem;
  font-weight: 500;
  background: #d4edda;
  padding: 0.3rem 0.6rem;
  border-radius: 6px;
  display: inline-block;
}

.safety-pending {
  color: #856404;
  font-size: 0.9rem;
  font-weight: 500;
  background: #fff3cd;
  padding: 0.3rem 0.6rem;
  border-radius: 6px;
  display: inline-block;
}

.overdue-badge {
  display: inline-block;
  background: #f8d7da;
  color: #721c24;
  padding: 0.4rem 0.8rem;
  border-radius: 6px;
  font-size: 0.85rem;
  font-weight: 500;
}

.reason {
  color: #856404;
  font-size: 0.9rem;
}

.res-actions {
  display: flex;
  gap: 0.75rem;
  flex-wrap: wrap;
}

.btn {
  padding: 0.6rem 1.2rem;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s;
}

.btn-success {
  background: #28a745;
  color: white;
}

.btn-danger {
  background: #dc3545;
  color: white;
}

.btn-warning {
  background: #ffc107;
  color: #212529;
}

.btn-safety {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  animation: pulse 2s infinite;
}

.btn-return {
  background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
  color: white;
  animation: pulse-green 2s infinite;
}

@keyframes pulse-green {
  0%, 100% {
    box-shadow: 0 0 0 0 rgba(40, 167, 69, 0.4);
  }
  50% {
    box-shadow: 0 0 0 8px rgba(40, 167, 69, 0);
  }
}

@keyframes pulse {
  0%, 100% {
    box-shadow: 0 0 0 0 rgba(102, 126, 234, 0.4);
  }
  50% {
    box-shadow: 0 0 0 8px rgba(102, 126, 234, 0);
  }
}

.success-tag {
  padding: 0.6rem 1.2rem;
  background: #d4edda;
  color: #155724;
  border-radius: 8px;
  font-weight: 500;
  font-size: 0.9rem;
}

.btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}
</style>
