<template>
  <div v-if="show" class="modal-overlay" @click.self="handleClose">
    <div class="modal-content card">
      <div class="modal-header">
        <h2 class="modal-title">
          <span class="title-icon">➕</span>
          {{ isEdit ? '编辑任务' : '创建新任务' }}
        </h2>
        <button class="close-btn" @click="handleClose">
          ✕
        </button>
      </div>
      
      <form @submit.prevent="handleSubmit" class="modal-form">
        <div class="form-group">
          <label class="form-label">任务名称</label>
          <input 
            v-model="formData.name"
            type="text" 
            placeholder="例如：阅读专业书籍"
            class="form-input"
            required
          />
        </div>
        
        <div class="form-row">
          <div class="form-group">
            <label class="form-label">标准消耗 (1-100)</label>
            <input 
              v-model.number="formData.cost"
              type="number" 
              min="1"
              max="100"
              placeholder="10"
              class="form-input"
              required
            />
          </div>
          
          <div class="form-group">
            <label class="form-label">长期价值权重 (0.1-5.0)</label>
            <input 
              v-model.number="formData.weight"
              type="number" 
              min="0.1"
              max="5.0"
              step="0.1"
              placeholder="1.0"
              class="form-input"
            />
            <span class="form-hint">学习类建议2.0，娱乐建议0.5</span>
          </div>
        </div>
        
        <div class="form-row">
          <div class="form-group">
            <label class="form-label">任务类型</label>
            <select v-model="formData.type" class="form-select" required>
              <option value="" disabled>请选择类型</option>
              <option value="WORK">💼 工作</option>
              <option value="ENTERTAINMENT">🎮 娱乐</option>
              <option value="LEARNING">📚 学习</option>
              <option value="SOCIAL">👥 社交</option>
            </select>
          </div>
          
          <div class="form-group">
            <label class="form-label">回报类型</label>
            <select v-model="formData.rewardType" class="form-select" required>
              <option value="" disabled>请选择回报</option>
              <option value="SHORT_TERM_HAPPINESS">😊 短期快乐</option>
              <option value="LONG_TERM_GAIN">📈 长期收益</option>
              <option value="NO_FEEDBACK">😐 无反馈</option>
            </select>
          </div>
        </div>
        
        <div class="type-info" v-if="formData.type">
          <div class="info-card" :class="`type-${formData.type}`">
            <span class="info-icon">{{ getTypeIcon(formData.type) }}</span>
            <div class="info-content">
              <h4 class="info-title">{{ getTypeDisplayName(formData.type) }}</h4>
              <p class="info-desc">{{ getTypeDescription(formData.type) }}</p>
            </div>
          </div>
        </div>
        
        <div class="modal-footer">
          <button type="button" class="btn-secondary" @click="handleClose">
            取消
          </button>
          <button type="submit" class="btn-primary" :disabled="isSubmitting">
            {{ isSubmitting ? '保存中...' : (isEdit ? '保存修改' : '创建任务') }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, computed } from 'vue'

const props = defineProps({
  show: {
    type: Boolean,
    default: false
  },
  editTask: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['close', 'create', 'update'])

const isEdit = computed(() => !!props.editTask)
const isSubmitting = ref(false)

const defaultFormData = {
  name: '',
  cost: 10,
  type: '',
  rewardType: '',
  weight: 1.0
}

const formData = ref({ ...defaultFormData })

watch(() => props.editTask, (task) => {
  if (task) {
    formData.value = {
      name: task.name || '',
      cost: task.cost || 10,
      type: task.type || '',
      rewardType: task.rewardType || '',
      weight: task.weight || 1.0
    }
  } else {
    formData.value = { ...defaultFormData }
  }
}, { immediate: true })

const getTypeIcon = (type) => {
  const icons = {
    'WORK': '💼',
    'ENTERTAINMENT': '🎮',
    'LEARNING': '📚',
    'SOCIAL': '👥'
  }
  return icons[type] || '📋'
}

const getTypeDisplayName = (type) => {
  const names = {
    'WORK': '工作',
    'ENTERTAINMENT': '娱乐',
    'LEARNING': '学习',
    'SOCIAL': '社交'
  }
  return names[type] || type
}

const getTypeDescription = (type) => {
  const descriptions = {
    'WORK': '中等即时快乐，中等长期收益。建议权重1.0-1.5',
    'ENTERTAINMENT': '高即时快乐，但过量会衰减。建议权重0.3-0.8',
    'LEARNING': '低即时快乐，高长期收益。建议权重1.5-2.5',
    'SOCIAL': '中等即时快乐，中等长期收益。建议权重0.8-1.2'
  }
  return descriptions[type] || ''
}

const handleClose = () => {
  emit('close')
}

const handleSubmit = () => {
  if (!formData.value.name || !formData.value.type || !formData.value.rewardType) {
    return
  }
  
  isSubmitting.value = true
  
  const data = {
    name: formData.value.name.trim(),
    cost: formData.value.cost,
    type: formData.value.type,
    rewardType: formData.value.rewardType,
    weight: formData.value.weight
  }
  
  setTimeout(() => {
    if (isEdit.value) {
      emit('update', { ...data, id: props.editTask.id })
    } else {
      emit('create', data)
    }
    isSubmitting.value = false
  }, 300)
}
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 1rem;
  animation: fadeIn 0.2s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.modal-content {
  width: 100%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from { transform: translateY(30px); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid var(--border-color);
}

.modal-title {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin: 0;
  font-size: 1.3rem;
}

.title-icon {
  font-size: 1.5rem;
}

.close-btn {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  color: var(--text-secondary);
  font-size: 1rem;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.close-btn:hover {
  background: var(--accent-red);
  color: white;
  border-color: var(--accent-red);
}

.modal-form {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.form-label {
  font-size: 0.9rem;
  font-weight: 600;
  color: var(--text-primary);
}

.form-input, .form-select {
  padding: 0.75rem 1rem;
  font-size: 1rem;
}

.form-hint {
  font-size: 0.75rem;
  color: var(--text-muted);
}

.type-info {
  margin-top: 0.5rem;
}

.info-card {
  padding: 1rem;
  border-radius: 10px;
  display: flex;
  gap: 1rem;
  align-items: flex-start;
}

.info-card.type-WORK {
  background: rgba(0, 170, 255, 0.1);
  border: 1px solid rgba(0, 170, 255, 0.2);
}

.info-card.type-ENTERTAINMENT {
  background: rgba(255, 255, 0, 0.08);
  border: 1px solid rgba(255, 255, 0, 0.2);
}

.info-card.type-LEARNING {
  background: rgba(0, 255, 136, 0.1);
  border: 1px solid rgba(0, 255, 136, 0.2);
}

.info-card.type-SOCIAL {
  background: rgba(170, 0, 255, 0.08);
  border: 1px solid rgba(170, 0, 255, 0.2);
}

.info-icon {
  font-size: 2rem;
}

.info-title {
  margin: 0 0 0.25rem 0;
  font-size: 1rem;
  color: var(--text-primary);
}

.info-desc {
  margin: 0;
  font-size: 0.85rem;
  color: var(--text-secondary);
  line-height: 1.5;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid var(--border-color);
}

@media (max-width: 500px) {
  .form-row {
    grid-template-columns: 1fr;
  }
  
  .modal-content {
    padding: 1rem;
  }
}
</style>
