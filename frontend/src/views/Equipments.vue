<template>
  <div class="equipments">
    <h2>🔧 设备列表</h2>
    
    <div class="equipment-grid">
      <div v-for="eq in equipments" :key="eq.id" :class="['equipment-card', eq.status === 'FAULTY' ? 'equipment-faulty' : '']">
        <div class="eq-header">
          <h3>{{ eq.name }}</h3>
          <span :class="['status-badge', eq.status]">{{ getStatusText(eq.status) }}</span>
        </div>
        <p class="eq-desc">{{ eq.description }}</p>
        <div class="eq-meta">
          <span v-if="eq.isHighValue" class="high-value-badge">💎 高价值设备</span>
          <span class="eq-value">价值: ¥{{ eq.value }}</span>
        </div>
        <div v-if="eq.status === 'FAULTY'" class="fault-notice">
          ⚠️ 设备故障中，暂不可预约
        </div>
        <div class="eq-actions">
          <template v-if="eq.status === 'AVAILABLE'">
            <button class="btn btn-primary" @click="showReservationModal(eq)">
              预约设备
            </button>
            <button class="btn btn-danger" @click="reportFault(eq)">
              上报故障
            </button>
          </template>
          <template v-else-if="eq.status === 'FAULTY'">
            <button class="btn btn-success" @click="repairEquipment(eq.id)">
              修复完成
            </button>
          </template>
          <template v-else>
            <span class="status-text">设备使用中</span>
          </template>
        </div>
      </div>
    </div>

    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal">
        <h3>预约设备: {{ selectedEquipment?.name }}</h3>
        <div class="form-group">
          <label>选择用户</label>
          <select v-model="form.userId" class="form-control">
            <option v-for="user in users" :key="user.id" :value="user.id">
              {{ user.username }} ({{ user.email }})
            </option>
          </select>
        </div>
        <div class="form-group">
          <label>开始时间</label>
          <input v-model="form.startTime" type="datetime-local" class="form-control" />
        </div>
        <div class="form-group">
          <label>结束时间</label>
          <input v-model="form.endTime" type="datetime-local" class="form-control" />
        </div>
        <p class="hint">💡 预约超过4小时需要管理员审批</p>
        <div class="modal-actions">
          <button class="btn btn-secondary" @click="showModal = false">取消</button>
          <button class="btn btn-primary" @click="submitReservation">确认预约</button>
        </div>
      </div>
    </div>

    <div v-if="showFaultModal" class="modal-overlay" @click.self="showFaultModal = false">
      <div class="modal">
        <h3>上报设备故障: {{ selectedEquipment?.name }}</h3>
        <div class="form-group">
          <label>故障描述</label>
          <textarea v-model="faultDescription" class="form-control" rows="4" placeholder="请详细描述故障情况..."></textarea>
        </div>
        <div class="modal-actions">
          <button class="btn btn-secondary" @click="showFaultModal = false">取消</button>
          <button class="btn btn-danger" @click="submitFaultReport">确认上报</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'
import { useRouter } from 'vue-router'

const router = useRouter()
const equipments = ref([])
const users = ref([])
const showModal = ref(false)
const showFaultModal = ref(false)
const selectedEquipment = ref(null)
const faultDescription = ref('')
const form = ref({
  userId: '',
  startTime: '',
  endTime: ''
})

const getStatusText = (status) => {
  const map = {
    'AVAILABLE': '可用',
    'IN_USE': '使用中',
    'FAULTY': '故障',
    'MAINTENANCE': '维护中'
  }
  return map[status] || status
}

const showReservationModal = (eq) => {
  selectedEquipment.value = eq
  form.value = { userId: users.value[0]?.id || '', startTime: '', endTime: '' }
  showModal.value = true
}

const reportFault = (eq) => {
  selectedEquipment.value = eq
  faultDescription.value = ''
  showFaultModal.value = true
}

const submitReservation = async () => {
  try {
    await api.post('/reservations', {
      userId: form.value.userId,
      equipmentId: selectedEquipment.value.id,
      startTime: form.value.startTime,
      endTime: form.value.endTime
    })
    alert('预约成功！')
    showModal.value = false
    router.push('/reservations')
  } catch (e) {
    alert(e.response?.data?.error || '预约失败')
  }
}

const submitFaultReport = async () => {
  try {
    await api.post('/faults', {
      equipmentId: selectedEquipment.value.id,
      reporterId: users.value[0]?.id || 1,
      description: faultDescription.value
    })
    alert('故障已上报，该设备已禁止预约')
    showFaultModal.value = false
    loadEquipments()
  } catch (e) {
    alert(e.response?.data?.error || '上报失败')
  }
}

const repairEquipment = async (id) => {
  try {
    await api.put(`/faults/equipment/${id}/repair`)
    alert('设备已修复，恢复预约功能')
    loadEquipments()
  } catch (e) {
    alert(e.response?.data?.error || '操作失败')
  }
}

const loadEquipments = async () => {
  const res = await api.get('/equipments')
  equipments.value = res.data
}

onMounted(async () => {
  await loadEquipments()
  const userRes = await api.get('/users')
  users.value = userRes.data
})
</script>

<style scoped>
.equipments h2 {
  margin-bottom: 1.5rem;
  color: #333;
}

.equipment-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 1.5rem;
}

.equipment-card {
  background: white;
  padding: 1.5rem;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  transition: all 0.3s;
}

.equipment-card.equipment-faulty {
  background: linear-gradient(135deg, #fff5f5 0%, #fff0f0 100%);
  border: 2px solid #f8d7da;
  box-shadow: 0 4px 12px rgba(220, 53, 69, 0.15);
}

.fault-notice {
  background: #f8d7da;
  color: #721c24;
  padding: 0.75rem 1rem;
  border-radius: 8px;
  margin-bottom: 1rem;
  font-weight: 500;
  text-align: center;
}

.status-text {
  padding: 0.6rem 1.2rem;
  background: #fff3cd;
  color: #856404;
  border-radius: 8px;
  font-weight: 500;
}

.eq-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.eq-header h3 {
  color: #333;
  font-size: 1.2rem;
}

.status-badge {
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 500;
}

.status-badge.AVAILABLE {
  background: #d4edda;
  color: #155724;
}

.status-badge.FAULTY {
  background: #f8d7da;
  color: #721c24;
}

.status-badge.IN_USE,
.status-badge.MAINTENANCE {
  background: #fff3cd;
  color: #856404;
}

.eq-desc {
  color: #666;
  margin-bottom: 1rem;
}

.eq-meta {
  display: flex;
  gap: 0.75rem;
  margin-bottom: 1.25rem;
  flex-wrap: wrap;
}

.high-value-badge {
  background: #e7f5ff;
  color: #1864ab;
  padding: 0.25rem 0.6rem;
  border-radius: 6px;
  font-size: 0.8rem;
}

.eq-value {
  color: #868e96;
  font-size: 0.9rem;
}

.eq-actions {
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

.btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.btn-danger {
  background: #dc3545;
  color: white;
}

.btn-success {
  background: #28a745;
  color: white;
}

.btn-secondary {
  background: #6c757d;
  color: white;
}

.btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal {
  background: white;
  padding: 2rem;
  border-radius: 12px;
  width: 90%;
  max-width: 500px;
}

.modal h3 {
  margin-bottom: 1.5rem;
  color: #333;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  color: #555;
  font-weight: 500;
}

.form-control {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 1rem;
}

.hint {
  color: #666;
  font-size: 0.9rem;
  margin: 1rem 0;
  padding: 0.75rem;
  background: #fff9db;
  border-radius: 6px;
}

.modal-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
  margin-top: 1.5rem;
}
</style>
