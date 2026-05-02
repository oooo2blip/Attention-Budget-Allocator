<template>
  <div class="environment-panel">
    <div class="panel-header">
      <h3 class="panel-title">
        <span class="title-icon">🌍</span>
        今日环境
      </h3>
      <button class="btn-icon" @click="$emit('edit')" title="设置环境">
        ⚙️
      </button>
    </div>

    <div v-if="loading" class="loading-state">
      <span class="loading-text">加载中...</span>
    </div>

    <div v-else-if="environment" class="environment-cards">
      <div class="env-card" :class="workloadClass">
        <div class="env-icon">{{ workloadIcon }}</div>
        <div class="env-content">
          <div class="env-label">工作负荷</div>
          <div class="env-value">{{ environment.workloadName }}</div>
          <div class="env-meta">
            <span class="meta-item">
              精力消耗: ×{{ energyConsumption.toFixed(1) }}
            </span>
          </div>
        </div>
      </div>

      <div class="env-card" :class="interruptionClass">
        <div class="env-icon">{{ interruptionIcon }}</div>
        <div class="env-content">
          <div class="env-label">环境干扰</div>
          <div class="env-value">{{ interruptionLevel }}</div>
          <div class="env-meta">
            <span class="meta-item">
              专注影响: -{{ Math.round((environment.interruption || 0) * 40) }}%
            </span>
          </div>
        </div>
      </div>

      <div class="env-card" :class="sleepClass">
        <div class="env-icon">{{ sleepIcon }}</div>
        <div class="env-content">
          <div class="env-label">睡眠质量</div>
          <div class="env-value">{{ sleepLevel }}</div>
          <div class="env-meta">
            <span class="meta-item">
              恢复系数: ×{{ recoveryMultiplier.toFixed(2) }}
            </span>
          </div>
        </div>
      </div>

      <div class="env-card" :class="moodClass">
        <div class="env-icon">{{ moodIcon }}</div>
        <div class="env-content">
          <div class="env-label">心情状态</div>
          <div class="env-value">{{ moodLevel }}</div>
          <div class="env-meta">
            <span class="meta-item" :class="{ 'positive': happinessModifier > 0, 'negative': happinessModifier < 0 }">
              快乐影响: {{ happinessModifier >= 0 ? '+' : '' }}{{ happinessModifier.toFixed(1) }}
            </span>
          </div>
        </div>
      </div>
    </div>

    <div v-if="showEditModal" class="modal-overlay" @click.self="showEditModal = false">
      <div class="modal-content card">
        <div class="modal-header">
          <h2 class="modal-title">
            <span class="title-icon">⚙️</span>
            设置环境
          </h2>
          <button class="close-btn" @click="showEditModal = false">✕</button>
        </div>

        <div class="form-section">
          <div class="form-group">
            <label class="form-label">工作负荷</label>
            <div class="radio-group">
              <label 
                v-for="level in workloadOptions" 
                :key="level.value"
                :class="['radio-item', { selected: editForm.workload === level.value }]"
                @click="editForm.workload = level.value"
              >
                <span class="radio-icon">{{ level.icon }}</span>
                <span class="radio-label">{{ level.label }}</span>
              </label>
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">环境干扰度</label>
            <input 
              type="range"
              v-model.number="editForm.interruption"
              min="0"
              max="1"
              step="0.1"
              class="range-slider"
            />
            <div class="range-labels">
              <span>安静</span>
              <span>{{ Math.round(editForm.interruption * 100) }}%</span>
              <span>干扰多</span>
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">睡眠质量</label>
            <input 
              type="range"
              v-model.number="editForm.sleepQuality"
              min="0"
              max="1"
              step="0.1"
              class="range-slider"
            />
            <div class="range-labels">
              <span>差</span>
              <span>{{ Math.round(editForm.sleepQuality * 100) }}%</span>
              <span>很好</span>
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">心情偏移</label>
            <input 
              type="range"
              v-model.number="editForm.moodBase"
              min="-1"
              max="1"
              step="0.1"
              class="range-slider"
            />
            <div class="range-labels">
              <span>低落</span>
              <span>{{ editForm.moodBase >= 0 ? '+' : '' }}{{ Math.round(editForm.moodBase * 100) }}%</span>
              <span>积极</span>
            </div>
          </div>

          <div class="random-section">
            <button class="btn-secondary" @click="randomizeEnvironment">
              🎲 随机生成
            </button>
          </div>
        </div>

        <div class="modal-footer">
          <button class="btn-secondary" @click="showEditModal = false">取消</button>
          <button class="btn-primary" @click="saveEnvironment" :disabled="isSaving">
            {{ isSaving ? '保存中...' : '💾 保存' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { environmentApi } from '../services/api'

const props = defineProps({
  environment: {
    type: Object,
    default: null
  },
  autoLoad: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:environment', 'edit'])

const loading = ref(false)
const showEditModal = ref(false)
const isSaving = ref(false)

const workloadOptions = [
  { value: 'LOW', label: '低', icon: '🟢' },
  { value: 'MEDIUM', label: '中', icon: '🟡' },
  { value: 'HIGH', label: '高', icon: '🔴' }
]

const editForm = ref({
  workload: 'MEDIUM',
  interruption: 0.3,
  sleepQuality: 0.7,
  moodBase: 0
})

const workloadIcon = computed(() => {
  if (!props.environment?.workload) return '🟡'
  const workload = props.environment.workload
  if (workload === 'LOW') return '🟢'
  if (workload === 'HIGH') return '🔴'
  return '🟡'
})

const workloadClass = computed(() => {
  if (!props.environment?.workload) return ''
  const workload = props.environment.workload
  if (workload === 'LOW') return 'env-positive'
  if (workload === 'HIGH') return 'env-negative'
  return 'env-neutral'
})

const energyConsumption = computed(() => {
  if (!props.environment?.workload) return 1.0
  const workload = props.environment.workload
  if (workload === 'LOW') return 0.7
  if (workload === 'HIGH') return 1.5
  return 1.0
})

const interruptionIcon = computed(() => {
  const level = props.environment?.interruption || 0
  if (level < 0.3) return '🔇'
  if (level > 0.6) return '🔊'
  return '🔉'
})

const interruptionClass = computed(() => {
  const level = props.environment?.interruption || 0
  if (level < 0.3) return 'env-positive'
  if (level > 0.6) return 'env-negative'
  return 'env-neutral'
})

const interruptionLevel = computed(() => {
  const level = props.environment?.interruption || 0
  if (level < 0.3) return '安静'
  if (level > 0.6) return '干扰较多'
  return '有一定干扰'
})

const sleepIcon = computed(() => {
  const level = props.environment?.sleepQuality || 0
  if (level < 0.4) return '😫'
  if (level > 0.8) return '😴'
  return '😐'
})

const sleepClass = computed(() => {
  const level = props.environment?.sleepQuality || 0
  if (level > 0.7) return 'env-positive'
  if (level < 0.5) return 'env-negative'
  return 'env-neutral'
})

const sleepLevel = computed(() => {
  const level = props.environment?.sleepQuality || 0
  if (level < 0.4) return '较差'
  if (level > 0.8) return '很好'
  return '一般'
})

const recoveryMultiplier = computed(() => {
  const level = props.environment?.sleepQuality || 0.7
  return 0.5 + level * 0.5
})

const moodIcon = computed(() => {
  const mood = props.environment?.moodBase || 0
  if (mood < -0.3) return '😔'
  if (mood > 0.3) return '😊'
  return '😐'
})

const moodClass = computed(() => {
  const mood = props.environment?.moodBase || 0
  if (mood > 0.2) return 'env-positive'
  if (mood < -0.2) return 'env-negative'
  return 'env-neutral'
})

const moodLevel = computed(() => {
  const mood = props.environment?.moodBase || 0
  if (mood < -0.3) return '低落'
  if (mood > 0.3) return '积极'
  return '平稳'
})

const happinessModifier = computed(() => {
  const mood = props.environment?.moodBase || 0
  return mood * 20
})

const loadTodayEnvironment = async () => {
  loading.value = true
  try {
    const res = await environmentApi.getTodayEnvironment()
    if (res.success) {
      emit('update:environment', res.data)
    }
  } catch (error) {
    console.error('加载环境失败:', error)
  } finally {
    loading.value = false
  }
}

const openEditModal = () => {
  if (props.environment) {
    editForm.value.workload = props.environment.workload || 'MEDIUM'
    editForm.value.interruption = props.environment.interruption ?? 0.3
    editForm.value.sleepQuality = props.environment.sleepQuality ?? 0.7
    editForm.value.moodBase = props.environment.moodBase ?? 0
  }
  showEditModal.value = true
}

const randomizeEnvironment = () => {
  const workloads = ['LOW', 'MEDIUM', 'HIGH']
  editForm.value.workload = workloads[Math.floor(Math.random() * workloads.length)]
  editForm.value.interruption = Math.round(Math.random() * 100) / 100
  editForm.value.sleepQuality = Math.round((0.4 + Math.random() * 0.6) * 100) / 100
  editForm.value.moodBase = Math.round((Math.random() * 2 - 1) * 100) / 100
}

const saveEnvironment = async () => {
  isSaving.value = true
  try {
    const res = await environmentApi.createOrUpdate({
      workload: editForm.value.workload,
      interruption: editForm.value.interruption,
      sleepQuality: editForm.value.sleepQuality,
      moodBase: editForm.value.moodBase,
      random: false
    })
    if (res.success) {
      emit('update:environment', res.data)
      showEditModal.value = false
    }
  } catch (error) {
    console.error('保存环境失败:', error)
    alert('保存失败，请重试')
  } finally {
    isSaving.value = false
  }
}

watch(
  () => props.autoLoad,
  (shouldLoad) => {
    if (shouldLoad && !props.environment) {
      loadTodayEnvironment()
    }
  },
  { immediate: true }
)

onMounted(() => {
  if (props.autoLoad) {
    loadTodayEnvironment()
  }
})
</script>

<style scoped>
.environment-panel {
  background: var(--bg-card);
  border-radius: 12px;
  padding: 1rem;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.panel-title {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin: 0;
  font-size: 1rem;
  color: var(--text-primary);
}

.title-icon {
  font-size: 1.2rem;
}

.btn-icon {
  background: transparent;
  border: none;
  font-size: 1rem;
  cursor: pointer;
  opacity: 0.7;
  transition: opacity 0.2s ease;
}

.btn-icon:hover {
  opacity: 1;
}

.loading-state {
  text-align: center;
  padding: 2rem;
  color: var(--text-muted);
}

.environment-cards {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 0.75rem;
}

.env-card {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.75rem;
  background: var(--bg-secondary);
  border-radius: 10px;
  border-left: 3px solid var(--border-color);
  transition: all 0.2s ease;
}

.env-card.env-positive {
  border-left-color: var(--accent-green, #22c55e);
  background: rgba(34, 197, 94, 0.1);
}

.env-card.env-negative {
  border-left-color: var(--accent-red, #ff4444);
  background: rgba(255, 68, 68, 0.1);
}

.env-card.env-neutral {
  border-left-color: var(--accent-yellow, #ffcc00);
  background: rgba(255, 204, 0, 0.05);
}

.env-icon {
  font-size: 1.5rem;
  flex-shrink: 0;
}

.env-content {
  flex: 1;
  min-width: 0;
}

.env-label {
  font-size: 0.75rem;
  color: var(--text-muted);
  margin-bottom: 0.125rem;
}

.env-value {
  font-size: 0.95rem;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 0.25rem;
}

.env-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.meta-item {
  font-size: 0.7rem;
  color: var(--text-secondary);
}

.meta-item.positive {
  color: var(--accent-green, #22c55e);
}

.meta-item.negative {
  color: var(--accent-red, #ff4444);
}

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
}

.modal-content {
  width: 100%;
  max-width: 450px;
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
  font-size: 1.1rem;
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
  cursor: pointer;
  transition: all 0.2s ease;
}

.close-btn:hover {
  background: var(--accent-red, #ff4444);
  color: white;
  border-color: var(--accent-red, #ff4444);
}

.form-section {
  margin-bottom: 1.5rem;
}

.form-group {
  margin-bottom: 1.25rem;
}

.form-label {
  display: block;
  margin-bottom: 0.75rem;
  font-size: 0.9rem;
  font-weight: 600;
  color: var(--text-primary);
}

.radio-group {
  display: flex;
  gap: 0.75rem;
}

.radio-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem;
  background: var(--bg-secondary);
  border: 2px solid var(--border-color);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.radio-item:hover {
  border-color: var(--accent-cyan);
}

.radio-item.selected {
  border-color: var(--accent-cyan);
  background: rgba(0, 255, 255, 0.1);
}

.radio-icon {
  font-size: 1.5rem;
}

.radio-label {
  font-size: 0.85rem;
  color: var(--text-secondary);
}

.radio-item.selected .radio-label {
  color: var(--accent-cyan);
  font-weight: 600;
}

.range-slider {
  width: 100%;
  height: 8px;
  border-radius: 4px;
  background: var(--bg-input);
  outline: none;
  -webkit-appearance: none;
  cursor: pointer;
}

.range-slider::-webkit-slider-thumb {
  -webkit-appearance: none;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: var(--accent-cyan);
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(0, 255, 255, 0.4);
}

.range-labels {
  display: flex;
  justify-content: space-between;
  margin-top: 0.5rem;
  font-size: 0.75rem;
  color: var(--text-muted);
}

.range-labels span:nth-child(2) {
  color: var(--accent-cyan);
  font-weight: 600;
}

.random-section {
  text-align: center;
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid var(--border-color);
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  padding-top: 1rem;
  border-top: 1px solid var(--border-color);
}

@media (max-width: 600px) {
  .environment-cards {
    grid-template-columns: 1fr;
  }
  
  .radio-group {
    flex-direction: column;
  }
}
</style>
