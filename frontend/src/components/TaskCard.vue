<template>
  <div class="task-card" :class="{ 'low-value': isLowValue }">
    <div class="task-header">
      <div class="task-info">
        <span class="task-icon">{{ taskIcon }}</span>
        <div class="task-title-group">
          <h3 class="task-name">{{ task.name }}</h3>
          <div class="task-tags">
            <span :class="['task-tag', `tag-${task.type}`]">
              {{ getTypeDisplayName(task.type) }}
            </span>
            <span :class="['task-tag', `tag-${task.rewardType}`]">
              {{ getRewardDisplayName(task.rewardType) }}
            </span>
          </div>
        </div>
      </div>
      <div class="task-cost">
        <div class="cost-header">
          <span class="cost-label">标准消耗</span>
          <span class="cost-value">{{ task.cost }}</span>
        </div>
        <button 
          class="use-default-btn"
          @click="useDefaultCost"
          :disabled="allocation === task.cost"
        >
          🎯 使用标准消耗
        </button>
      </div>
    </div>
    
    <div class="task-body">
      <div class="allocation-input-group">
        <label class="input-label">分配注意力</label>
        <div class="input-controls">
          <button 
            class="control-btn minus"
            @click="adjustAllocation(-1)"
            :disabled="allocation <= 0"
          >
            −
          </button>
          <input 
            type="number" 
            v-model.number="allocation"
            min="0"
            max="100"
            class="allocation-input"
            @input="handleInput"
          />
          <button 
            class="control-btn plus"
            @click="adjustAllocation(1)"
          >
            +
          </button>
        </div>
      </div>
      
      <div class="task-meta">
        <div class="meta-item">
          <span class="meta-icon">⚖️</span>
          <span class="meta-label">权重:</span>
          <span class="meta-value">{{ task.weight?.toFixed(1) || '1.0' }}</span>
        </div>
        <div 
          v-if="taskContribution" 
          class="meta-item contribution"
        >
          <span class="meta-icon" :class="{ 'highlight': isHappinessHigh }">
            {{ isHappinessHigh ? '😊' : '📈' }}
          </span>
          <span class="meta-label">{{ isHappinessHigh ? '快乐:' : '成长:' }}</span>
          <span class="meta-value highlight">+{{ taskContribution.toFixed(1) }}</span>
        </div>
      </div>
    </div>
    
    <div v-if="isLowValue" class="low-value-warning">
      <span class="warning-icon">⚠️</span>
      <span class="warning-text">低价值行为</span>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'

const props = defineProps({
  task: {
    type: Object,
    required: true
  },
  modelValue: {
    type: Number,
    default: 0
  },
  taskContribution: {
    type: Number,
    default: null
  },
  isLowValue: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'change'])

const allocation = ref(props.modelValue)

watch(() => props.modelValue, (newVal) => {
  allocation.value = newVal
})

const taskIcon = computed(() => {
  const type = props.task?.type
  const icons = {
    'WORK': '💼',
    'ENTERTAINMENT': '🎮',
    'LEARNING': '📚',
    'SOCIAL': '👥'
  }
  return icons[type] || '📋'
})

const isHappinessHigh = computed(() => {
  const rewardType = props.task?.rewardType
  return rewardType === 'SHORT_TERM_HAPPINESS' || props.task?.type === 'ENTERTAINMENT'
})

const getTypeDisplayName = (type) => {
  const names = {
    'WORK': '工作',
    'ENTERTAINMENT': '娱乐',
    'LEARNING': '学习',
    'SOCIAL': '社交'
  }
  return names[type] || type
}

const getRewardDisplayName = (type) => {
  const names = {
    'SHORT_TERM_HAPPINESS': '短期快乐',
    'LONG_TERM_GAIN': '长期收益',
    'NO_FEEDBACK': '无反馈'
  }
  return names[type] || type
}

const adjustAllocation = (delta) => {
  const newValue = Math.max(0, Math.min(100, (allocation.value || 0) + delta))
  allocation.value = newValue
  emitUpdate()
}

const handleInput = () => {
  allocation.value = Math.max(0, Math.min(100, allocation.value || 0))
  emitUpdate()
}

const useDefaultCost = () => {
  allocation.value = props.task.cost
  emitUpdate()
}

const emitUpdate = () => {
  emit('update:modelValue', allocation.value)
  emit('change', { taskId: props.task.id, amount: allocation.value })
}
</script>

<style scoped>
.task-card {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 1.25rem;
  transition: all 0.3s ease;
  margin-bottom: 1rem;
}

.task-card:hover {
  border-color: rgba(0, 255, 255, 0.4);
  box-shadow: var(--shadow-glow);
  transform: translateY(-2px);
}

.task-card.low-value {
  border-color: rgba(255, 68, 68, 0.3);
}

.task-card.low-value:hover {
  border-color: rgba(255, 68, 68, 0.5);
  box-shadow: 0 0 20px rgba(255, 68, 68, 0.15);
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1rem;
}

.task-info {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
}

.task-icon {
  font-size: 2rem;
  line-height: 1;
}

.task-title-group {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}

.task-name {
  font-size: 1.1rem;
  margin: 0;
  color: var(--text-primary);
}

.task-tags {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.task-tag {
  font-size: 0.75rem;
  padding: 0.2rem 0.6rem;
  border-radius: 4px;
  font-weight: 500;
}

.tag-WORK {
  background: rgba(0, 170, 255, 0.15);
  color: var(--accent-blue);
  border: 1px solid rgba(0, 170, 255, 0.3);
}

.tag-ENTERTAINMENT {
  background: rgba(255, 255, 0, 0.15);
  color: var(--accent-yellow);
  border: 1px solid rgba(255, 255, 0, 0.3);
}

.tag-LEARNING {
  background: rgba(0, 255, 136, 0.15);
  color: var(--accent-green);
  border: 1px solid rgba(0, 255, 136, 0.3);
}

.tag-SOCIAL {
  background: rgba(170, 0, 255, 0.15);
  color: var(--accent-purple);
  border: 1px solid rgba(170, 0, 255, 0.3);
}

.tag-SHORT_TERM_HAPPINESS {
  background: rgba(255, 136, 0, 0.15);
  color: var(--accent-orange);
  border: 1px solid rgba(255, 136, 0, 0.3);
}

.tag-LONG_TERM_GAIN {
  background: rgba(0, 255, 255, 0.15);
  color: var(--accent-cyan);
  border: 1px solid rgba(0, 255, 255, 0.3);
}

.tag-NO_FEEDBACK {
  background: rgba(136, 136, 136, 0.15);
  color: var(--text-secondary);
  border: 1px solid rgba(136, 136, 136, 0.3);
}

.task-cost {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 0.5rem;
}

.cost-header {
  display: flex;
  align-items: baseline;
  gap: 0.5rem;
}

.cost-label {
  font-size: 0.75rem;
  color: var(--text-muted);
}

.cost-value {
  font-size: 1.25rem;
  font-weight: 700;
  color: var(--accent-cyan);
}

.use-default-btn {
  padding: 0.35rem 0.75rem;
  font-size: 0.75rem;
  background: linear-gradient(135deg, rgba(0, 255, 255, 0.15), rgba(0, 170, 255, 0.1));
  border: 1px solid rgba(0, 255, 255, 0.3);
  border-radius: 6px;
  color: var(--accent-cyan);
  transition: all 0.2s ease;
  white-space: nowrap;
}

.use-default-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, var(--accent-cyan), var(--accent-blue));
  color: var(--bg-primary);
  box-shadow: 0 0 10px rgba(0, 255, 255, 0.4);
}

.use-default-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  background: var(--bg-secondary);
  border-color: var(--border-color);
  color: var(--text-muted);
}

.task-body {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 1rem;
}

.allocation-input-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.input-label {
  font-size: 0.8rem;
  color: var(--text-secondary);
}

.input-controls {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.control-btn {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  font-size: 1.25rem;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  color: var(--text-primary);
  transition: all 0.2s ease;
  padding: 0;
}

.control-btn:hover:not(:disabled) {
  background: var(--accent-cyan);
  color: var(--bg-primary);
  border-color: var(--accent-cyan);
}

.control-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.allocation-input {
  width: 70px;
  height: 36px;
  text-align: center;
  font-size: 1rem;
  font-weight: 600;
  padding: 0;
  border-radius: 8px;
}

.task-meta {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
  align-items: flex-end;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 0.35rem;
  font-size: 0.85rem;
  color: var(--text-secondary);
}

.meta-item.contribution {
  font-weight: 600;
}

.meta-icon {
  font-size: 0.95rem;
}

.meta-icon.highlight {
  animation: pulse 1.5s infinite;
}

.meta-value.highlight {
  color: var(--accent-green);
  font-weight: 700;
}

.low-value-warning {
  display: flex;
  align-items: center;
  gap: 0.35rem;
  margin-top: 0.75rem;
  padding: 0.5rem 0.75rem;
  background: rgba(255, 68, 68, 0.1);
  border-radius: 6px;
  border: 1px solid rgba(255, 68, 68, 0.2);
}

.warning-icon {
  font-size: 1rem;
}

.warning-text {
  font-size: 0.8rem;
  color: var(--accent-red);
  font-weight: 500;
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.7; transform: scale(1.1); }
}

@media (max-width: 500px) {
  .task-body {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .task-meta {
    flex-direction: row;
    width: 100%;
    justify-content: space-between;
  }
}
</style>
