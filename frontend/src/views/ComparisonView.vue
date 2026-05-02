<template>
  <div class="comparison-view">
    <div class="page-header">
      <h1 class="page-title">
        <span class="title-icon">🔄</span>
        多人对比模拟
      </h1>
      <p class="page-subtitle">
        使用相同的注意力分配，对比不同人格特质产生的不同结果
      </p>
    </div>

    <div class="comparison-layout">
      <div class="sidebar-section">
        <div class="card">
          <h3 class="section-title">
            <span class="section-icon">👤</span>
            选择 Persona
          </h3>
          <p class="section-hint">至少选择2个Persona进行对比</p>
          
          <div v-if="loadingPersonas" class="loading-state">
            加载中...
          </div>
          
          <div v-else class="persona-list">
            <div 
              v-for="persona in personas" 
              :key="persona.id"
              :class="['persona-select-item', { selected: selectedPersonaIds.includes(persona.id) }]"
              @click="togglePersonaSelection(persona.id)"
            >
              <div class="select-checkbox">
                <span v-if="selectedPersonaIds.includes(persona.id)">✓</span>
              </div>
              <div class="select-info">
                <div class="select-name">{{ persona.name }}</div>
                <div class="select-desc" v-if="persona.description">
                  {{ persona.description }}
                </div>
              </div>
            </div>
          </div>
          
          <div v-if="personas.length === 0" class="empty-state">
            <p>暂无 Persona，请先创建</p>
            <button class="btn-primary small" @click="goToPersonaConfig">
              去创建 Persona
            </button>
          </div>
        </div>

        <div class="card">
          <h3 class="section-title">
            <span class="section-icon">📋</span>
            注意力分配
          </h3>
          
          <div v-if="tasks.length === 0" class="empty-state">
            <p>暂无任务，分配无法进行</p>
          </div>
          
          <div v-else class="task-allocation-list">
            <div v-for="task in tasks" :key="task.id" class="task-allocation-item">
              <div class="task-info">
                <span class="task-type-badge" :class="task.type.toLowerCase()">
                  {{ getTaskTypeLabel(task.type) }}
                </span>
                <span class="task-name">{{ task.name }}</span>
              </div>
              <div class="task-allocation-input">
                <AllocationSlider
                  v-model="allocations[task.id]"
                  :max="100"
                  :min="0"
                  :show-default="true"
                  :default-value="task.cost"
                  @change="onAllocationChange"
                  @use-default="() => { allocations[task.id] = task.cost; onAllocationChange(); }"
                />
              </div>
            </div>
          </div>

          <div class="allocation-summary">
            <div class="summary-row">
              <span class="summary-label">总分配</span>
              <span 
                class="summary-value"
                :class="{ 'overdraft': totalAllocated > 100 }"
              >
                <AnimatedNumber :value="totalAllocated" :decimals="0" /> / 100
              </span>
            </div>
            <ProgressBar
              v-if="tasks.length > 0"
              label="分配进度"
              :current="totalAllocated"
              :max="100"
              :color="totalAllocated > 100 ? 'red' : 'cyan'"
            />
          </div>
        </div>

        <div class="auto-update-info" v-if="canRunComparison">
          <div class="info-content">
            <span class="info-icon">⚡</span>
            <span class="info-text">
              {{ isComparing ? '计算中...' : '自动计算已启用' }}
            </span>
          </div>
        </div>
      </div>

      <div class="results-section">
        <div v-if="!canRunComparison" class="result-placeholder">
          <div class="placeholder-icon">🔄</div>
          <p class="placeholder-text">选择Persona并设置分配</p>
          <p class="placeholder-hint">
            选择至少2个Persona，设置注意力分配即可开始对比
          </p>
        </div>

        <div v-else-if="!comparisonResult && isComparing" class="result-placeholder">
          <div class="placeholder-icon calculating">
            <span class="spinner"></span>
          </div>
          <p class="placeholder-text">计算对比结果中...</p>
          <p class="placeholder-hint">
            请稍候，正在为所有选中的Persona进行计算
          </p>
        </div>

        <div v-else class="results-container">
          <div class="results-header">
            <h3 class="results-title">
              <span class="title-icon">📊</span>
              对比结果
            </h3>
            <div class="results-meta">
              <span>共 {{ comparisonResult.results?.length || 0 }} 个 Persona</span>
              <span v-if="comparisonResult.date">
                日期: {{ comparisonResult.date }}
              </span>
            </div>
          </div>

          <div v-if="comparisonResult.summary" class="summary-section">
            <div class="summary-grid">
              <div class="summary-item" v-if="comparisonResult.summary.highestHappinessPersona">
                <span class="item-label">😊 最快乐</span>
                <span class="item-value">{{ comparisonResult.summary.highestHappinessPersona }}</span>
                <span class="item-detail">
                  <AnimatedNumber :value="comparisonResult.summary.highestHappinessValue" :decimals="1" />
                </span>
              </div>
              <div class="summary-item" v-if="comparisonResult.summary.highestGrowthPersona">
                <span class="item-label">📈 最成长</span>
                <span class="item-value">{{ comparisonResult.summary.highestGrowthPersona }}</span>
                <span class="item-detail">
                  <AnimatedNumber :value="comparisonResult.summary.highestGrowthValue" :decimals="1" />
                </span>
              </div>
              <div class="summary-item" v-if="comparisonResult.summary.lowestBurnoutPersona">
                <span class="item-label">🔥 最不易倦怠</span>
                <span class="item-value">{{ comparisonResult.summary.lowestBurnoutPersona }}</span>
              </div>
              <div class="summary-item" v-if="comparisonResult.summary.mostEfficientPersona">
                <span class="item-label">⚡ 最高效</span>
                <span class="item-value">{{ comparisonResult.summary.mostEfficientPersona }}</span>
              </div>
            </div>
          </div>

          <div v-if="comparisonResult.summary?.insights?.length > 0" class="insights-section">
            <h4 class="insights-title">💡 洞察分析</h4>
            <div class="insights-list">
              <div 
                v-for="(insight, index) in comparisonResult.summary.insights" 
                :key="index"
                class="insight-card"
                :class="getInsightClass(insight.type)"
              >
                <div class="insight-header">
                  <span class="insight-icon">{{ getInsightIcon(insight.type) }}</span>
                  <span class="insight-title">{{ insight.title }}</span>
                </div>
                <p class="insight-desc">{{ insight.description }}</p>
                <div class="insight-meta">
                  <span v-if="insight.affectedPersona" class="meta-tag">
                    🎯 {{ insight.affectedPersona }}
                  </span>
                  <span v-if="insight.impact" class="meta-tag">
                    📊 {{ insight.impact }}
                  </span>
                </div>
                <p v-if="insight.suggestion" class="insight-suggestion">
                  💡 建议: {{ insight.suggestion }}
                </p>
              </div>
            </div>
          </div>

          <div class="comparison-cards">
            <div 
              v-for="(result, index) in comparisonResult.results" 
              :key="result.personaId"
              class="comparison-card"
              :style="{ '--card-order': index }"
            >
              <div class="card-header">
                <div class="persona-avatar-large">
                  <span class="avatar-icon">{{ getPersonaIcon(result.persona) }}</span>
                </div>
                <div class="persona-info">
                  <h4 class="persona-name">{{ result.personaName }}</h4>
                  <p class="persona-desc" v-if="result.persona?.description">
                    {{ result.persona.description }}
                  </p>
                </div>
              </div>

              <div class="card-stats">
                <div class="stat-row happiness-row">
                  <div class="stat-info">
                    <span class="stat-icon">😊</span>
                    <span class="stat-label">快乐值</span>
                  </div>
                  <div class="stat-value-bar">
                    <AnimatedNumber 
                      class="stat-number"
                      :value="result.happinessValue || 0" 
                      :decimals="1" 
                    />
                    <div class="mini-progress">
                      <div 
                        class="progress-fill happiness-fill"
                        :style="{ width: (result.happinessValue || 0) + '%' }"
                      ></div>
                    </div>
                  </div>
                </div>

                <div class="stat-row growth-row">
                  <div class="stat-info">
                    <span class="stat-icon">📈</span>
                    <span class="stat-label">成长值</span>
                  </div>
                  <div class="stat-value-bar">
                    <AnimatedNumber 
                      class="stat-number"
                      :value="result.growthValue || 0" 
                      :decimals="1" 
                    />
                    <div class="mini-progress">
                      <div 
                        class="progress-fill growth-fill"
                        :style="{ width: (result.growthValue || 0) + '%' }"
                      ></div>
                    </div>
                  </div>
                </div>

                <div class="stat-row burnout-row">
                  <div class="stat-info">
                    <span class="stat-icon">🔥</span>
                    <span class="stat-label">倦怠变化</span>
                  </div>
                  <div class="stat-value-bar">
                    <span 
                      class="stat-number"
                      :class="{ 'burnout-positive': (result.burnoutChange || 0) <= 0, 'burnout-negative': (result.burnoutChange || 0) > 0 }"
                    >
                      {{ (result.burnoutChange || 0) >= 0 ? '+' : '' }}
                      <AnimatedNumber 
                        :value="result.burnoutChange || 0" 
                        :decimals="1" 
                      />
                    </span>
                  </div>
                </div>

                <div class="stat-row efficiency-row">
                  <div class="stat-info">
                    <span class="stat-icon">⚡</span>
                    <span class="stat-label">浪费率</span>
                  </div>
                  <div class="stat-value-bar">
                    <AnimatedNumber 
                      class="stat-number"
                      :value="result.wasteRate || 0" 
                      :decimals="1" 
                    />%
                  </div>
                </div>
              </div>

              <div v-if="result.keyDifferences?.length > 0" class="card-differences">
                <div class="differences-label">关键差异</div>
                <ul class="differences-list">
                  <li v-for="(diff, i) in result.keyDifferences" :key="i">
                    {{ diff }}
                  </li>
                </ul>
              </div>

              <div v-if="result.persona" class="card-traits">
                <div class="traits-label">人格特质</div>
                <div class="traits-grid">
                  <div class="trait-item">
                    <span class="trait-name">长期偏好</span>
                    <div class="trait-bar">
                      <div 
                        class="trait-fill"
                        :style="{ width: (result.persona.delayRewardBias || 0.5) * 100 + '%' }"
                      ></div>
                    </div>
                  </div>
                  <div class="trait-item">
                    <span class="trait-name">压力敏感</span>
                    <div class="trait-bar">
                      <div 
                        class="trait-fill trait-red"
                        :style="{ width: (result.persona.stressSensitivity || 0.5) * 100 + '%' }"
                      ></div>
                    </div>
                  </div>
                  <div class="trait-item">
                    <span class="trait-name">探索欲</span>
                    <div class="trait-bar">
                      <div 
                        class="trait-fill trait-purple"
                        :style="{ width: (result.persona.curiosity || 0.5) * 100 + '%' }"
                      ></div>
                    </div>
                  </div>
                  <div class="trait-item">
                    <span class="trait-name">自控力</span>
                    <div class="trait-bar">
                      <div 
                        class="trait-fill trait-green"
                        :style="{ width: (result.persona.selfControl || 0.5) * 100 + '%' }"
                      ></div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { personaApi, taskApi, comparisonApi } from '../services/api'
import ProgressBar from '../components/ProgressBar.vue'
import AllocationSlider from '../components/AllocationSlider.vue'
import AnimatedNumber from '../components/AnimatedNumber.vue'

const router = useRouter()

const personas = ref([])
const tasks = ref([])
const selectedPersonaIds = ref([])
const allocations = ref({})
const loadingPersonas = ref(false)
const isComparing = ref(false)
const comparisonResult = ref(null)

const totalAllocated = computed(() => {
  return Object.values(allocations.value).reduce((sum, val) => sum + (val || 0), 0)
})

const canRunComparison = computed(() => {
  return selectedPersonaIds.value.length >= 2 && 
         totalAllocated.value > 0
})

let debounceTimer = null
let lastRequestTime = 0
let pendingRequest = false

const loadPersonas = async () => {
  loadingPersonas.value = true
  try {
    const res = await personaApi.getAllPersonas()
    if (res.success) {
      personas.value = res.data || []
    }
  } catch (error) {
    console.error('加载 Persona 失败:', error)
  } finally {
    loadingPersonas.value = false
  }
}

const loadTasks = async () => {
  try {
    const res = await taskApi.getAllTasks()
    if (res.success) {
      tasks.value = res.data || []
      tasks.value.forEach(task => {
        allocations.value[task.id] = task.cost || 10
      })
    }
  } catch (error) {
    console.error('加载任务失败:', error)
  }
}

const togglePersonaSelection = (id) => {
  const index = selectedPersonaIds.value.indexOf(id)
  if (index === -1) {
    selectedPersonaIds.value.push(id)
  } else {
    selectedPersonaIds.value.splice(index, 1)
  }
}

const onAllocationChange = () => {
}

const getTaskTypeLabel = (type) => {
  const labels = {
    LEARNING: '学习',
    WORK: '工作',
    ENTERTAINMENT: '娱乐',
    SOCIAL: '社交'
  }
  return labels[type] || type
}

const getPersonaIcon = (persona) => {
  if (!persona) return '👤'
  const name = persona.name || ''
  const bias = persona.delayRewardBias || 0.5
  const stress = persona.stressSensitivity || 0.5
  const curiosity = persona.curiosity || 0.5
  
  if (name.includes('学术') || name.includes('学习')) return '🎓'
  if (name.includes('工作')) return '💼'
  if (name.includes('娱乐') || name.includes('享乐')) return '🎮'
  if (name.includes('平衡')) return '⚖️'
  if (name.includes('默认')) return '👤'
  
  if (bias > 0.6) return '🎯'
  if (stress > 0.6) return '😰'
  if (curiosity > 0.6) return '🔭'
  
  return '👤'
}

const getInsightClass = (type) => {
  const classes = {
    HAPPINESS: 'insight-yellow',
    GROWTH: 'insight-green',
    BURNOUT: 'insight-red',
    BALANCE: 'insight-purple'
  }
  return classes[type] || 'insight-neutral'
}

const getInsightIcon = (type) => {
  const icons = {
    HAPPINESS: '😊',
    GROWTH: '📈',
    BURNOUT: '🔥',
    BALANCE: '⚖️'
  }
  return icons[type] || '💡'
}

const goToPersonaConfig = () => {
  router.push('/personas')
}

const runComparison = async () => {
  if (!canRunComparison.value) return
  
  const now = Date.now()
  
  if (now - lastRequestTime < 200) {
    pendingRequest = true
    return
  }
  
  lastRequestTime = now
  isComparing.value = true
  
  try {
    const allocationItems = Object.entries(allocations.value)
      .filter(([_, amount]) => amount > 0)
      .map(([taskId, amount]) => ({
        taskId: parseInt(taskId),
        allocatedAmount: amount
      }))
    
    const request = {
      personaIds: [...selectedPersonaIds.value],
      allocations: allocationItems,
      generateExplanations: true
    }
    
    const res = await comparisonApi.comparePersonas(request)
    
    if (res.success) {
      comparisonResult.value = res.data
    }
    
    await nextTick()
    
    if (pendingRequest) {
      pendingRequest = false
      runComparison()
    }
  } catch (error) {
    console.error('对比计算失败:', error)
  } finally {
    isComparing.value = false
  }
}

const debouncedRunComparison = () => {
  if (debounceTimer) {
    clearTimeout(debounceTimer)
  }
  
  debounceTimer = setTimeout(() => {
    runComparison()
  }, 350)
}

watch([selectedPersonaIds, allocations], () => {
  if (canRunComparison.value) {
    debouncedRunComparison()
  } else {
    comparisonResult.value = null
  }
}, { deep: true, flush: 'post' })

onMounted(() => {
  loadPersonas()
  loadTasks()
})
</script>

<style scoped>
.comparison-view {
  min-height: 100%;
}

.page-header {
  margin-bottom: 2rem;
  text-align: center;
}

.page-title {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1rem;
  margin: 0 0 0.5rem 0;
  font-size: 2rem;
}

.title-icon {
  font-size: 2.5rem;
}

.page-subtitle {
  margin: 0;
  color: var(--text-secondary);
  font-size: 1.05rem;
}

.comparison-layout {
  display: grid;
  grid-template-columns: 350px 1fr;
  gap: 2rem;
}

.sidebar-section {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.card {
  background: var(--bg-card);
  border-radius: 12px;
  padding: 1rem;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin: 0 0 0.5rem 0;
  font-size: 1rem;
  color: var(--text-primary);
}

.section-icon {
  font-size: 1.2rem;
}

.section-hint {
  margin: 0 0 1rem 0;
  font-size: 0.8rem;
  color: var(--text-muted);
}

.loading-state {
  text-align: center;
  padding: 2rem;
  color: var(--text-muted);
}

.persona-list {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.persona-select-item {
  display: flex;
  align-items: flex-start;
  gap: 0.75rem;
  padding: 0.75rem;
  background: var(--bg-secondary);
  border: 2px solid transparent;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.persona-select-item:hover {
  border-color: var(--accent-cyan);
}

.persona-select-item.selected {
  background: rgba(0, 255, 255, 0.1);
  border-color: var(--accent-cyan);
}

.select-checkbox {
  width: 20px;
  height: 20px;
  border: 2px solid var(--border-color);
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-top: 2px;
}

.persona-select-item.selected .select-checkbox {
  background: var(--accent-cyan);
  border-color: var(--accent-cyan);
  color: white;
}

.select-info {
  flex: 1;
  min-width: 0;
}

.select-name {
  font-size: 0.9rem;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 0.25rem;
}

.select-desc {
  font-size: 0.75rem;
  color: var(--text-secondary);
  line-height: 1.4;
}

.empty-state {
  text-align: center;
  padding: 1.5rem;
}

.empty-state p {
  margin: 0 0 0.75rem 0;
  color: var(--text-muted);
  font-size: 0.85rem;
}

.task-allocation-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  max-height: 350px;
  overflow-y: auto;
  padding-right: 0.25rem;
}

.task-allocation-item {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  padding: 0.75rem;
  background: var(--bg-secondary);
  border-radius: 8px;
}

.task-info {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  min-width: 0;
}

.task-type-badge {
  padding: 0.2rem 0.5rem;
  border-radius: 4px;
  font-size: 0.7rem;
  font-weight: 600;
  text-transform: uppercase;
  flex-shrink: 0;
}

.task-type-badge.learning {
  background: rgba(34, 197, 94, 0.15);
  color: var(--accent-green, #22c55e);
}

.task-type-badge.work {
  background: rgba(59, 130, 246, 0.15);
  color: #3b82f6;
}

.task-type-badge.entertainment {
  background: rgba(255, 136, 0, 0.15);
  color: var(--accent-orange, #ff8800);
}

.task-type-badge.social {
  background: rgba(168, 85, 247, 0.15);
  color: var(--accent-purple, #a855f7);
}

.task-name {
  font-size: 0.85rem;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.task-allocation-input {
  width: 100%;
}

.allocation-summary {
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid var(--border-color);
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 0.75rem;
}

.summary-label {
  font-size: 0.85rem;
  color: var(--text-secondary);
}

.summary-value {
  font-size: 1.1rem;
  font-weight: 700;
  color: var(--text-primary);
}

.summary-value.overdraft {
  color: var(--accent-red, #ff4444);
}

.auto-update-info {
  background: linear-gradient(135deg, rgba(0, 255, 255, 0.1), rgba(0, 170, 255, 0.1));
  border: 1px solid rgba(0, 255, 255, 0.3);
  border-radius: 8px;
  padding: 0.75rem;
}

.info-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  color: var(--accent-cyan);
  font-size: 0.9rem;
}

.info-icon {
  font-size: 1rem;
}

.results-section {
  display: flex;
  flex-direction: column;
}

.result-placeholder {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem 2rem;
  background: var(--bg-card);
  border-radius: 12px;
  border: 2px dashed var(--border-color);
}

.placeholder-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
  opacity: 0.5;
}

.placeholder-icon.calculating {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 80px;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 3px solid var(--border-color);
  border-top-color: var(--accent-cyan);
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.placeholder-text {
  margin: 0 0 0.5rem 0;
  font-size: 1.2rem;
  color: var(--text-secondary);
}

.placeholder-hint {
  margin: 0;
  font-size: 0.9rem;
  color: var(--text-muted);
  text-align: center;
}

.results-container {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 1rem;
  border-bottom: 1px solid var(--border-color);
}

.results-title {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin: 0;
  font-size: 1.1rem;
  color: var(--text-primary);
}

.results-meta {
  display: flex;
  gap: 1rem;
  font-size: 0.85rem;
  color: var(--text-muted);
}

.summary-section {
  background: var(--bg-card);
  border-radius: 12px;
  padding: 1rem;
  border: 1px solid var(--border-color);
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 1rem;
}

.summary-item {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  padding: 0.75rem;
  background: var(--bg-secondary);
  border-radius: 8px;
  text-align: center;
}

.item-label {
  font-size: 0.75rem;
  color: var(--text-muted);
}

.item-value {
  font-size: 1rem;
  font-weight: 700;
  color: var(--text-primary);
}

.item-detail {
  font-size: 0.85rem;
  color: var(--accent-cyan);
}

.insights-section {
  background: var(--bg-card);
  border-radius: 12px;
  padding: 1rem;
}

.insights-title {
  margin: 0 0 0.75rem 0;
  font-size: 0.95rem;
  color: var(--text-primary);
}

.insights-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.insight-card {
  padding: 0.75rem;
  border-radius: 8px;
  border-left: 3px solid var(--border-color);
  background: var(--bg-secondary);
}

.insight-card.insight-yellow {
  border-left-color: var(--accent-yellow, #ffcc00);
  background: rgba(255, 204, 0, 0.05);
}

.insight-card.insight-green {
  border-left-color: var(--accent-green, #22c55e);
  background: rgba(34, 197, 94, 0.08);
}

.insight-card.insight-red {
  border-left-color: var(--accent-red, #ff4444);
  background: rgba(255, 68, 68, 0.08);
}

.insight-card.insight-purple {
  border-left-color: var(--accent-purple, #a855f7);
  background: rgba(168, 85, 247, 0.08);
}

.insight-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 0.5rem;
}

.insight-icon {
  font-size: 1rem;
}

.insight-title {
  font-size: 0.9rem;
  font-weight: 600;
  color: var(--text-primary);
}

.insight-desc {
  margin: 0 0 0.5rem 0;
  font-size: 0.8rem;
  color: var(--text-secondary);
  line-height: 1.5;
}

.insight-meta {
  display: flex;
  gap: 0.75rem;
  margin-bottom: 0.5rem;
}

.meta-tag {
  font-size: 0.7rem;
  color: var(--text-muted);
  padding: 0.2rem 0.5rem;
  background: var(--bg-card);
  border-radius: 4px;
}

.insight-suggestion {
  margin: 0;
  font-size: 0.75rem;
  color: var(--accent-cyan);
  padding: 0.5rem;
  background: rgba(0, 255, 255, 0.05);
  border-radius: 4px;
}

.comparison-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1.5rem;
}

.comparison-card {
  background: var(--bg-card);
  border-radius: 12px;
  padding: 1.25rem;
  border: 2px solid var(--border-color);
  transition: all 0.3s ease;
}

.comparison-card:hover {
  border-color: var(--accent-cyan);
  box-shadow: 0 4px 20px rgba(0, 255, 255, 0.1);
}

.card-header {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
  margin-bottom: 1.25rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid var(--border-color);
}

.persona-avatar-large {
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, var(--accent-cyan), var(--accent-purple, #a855f7));
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.avatar-icon {
  font-size: 1.75rem;
}

.persona-info {
  flex: 1;
  min-width: 0;
}

.persona-name {
  margin: 0 0 0.25rem 0;
  font-size: 1.1rem;
  color: var(--text-primary);
}

.persona-desc {
  margin: 0;
  font-size: 0.8rem;
  color: var(--text-secondary);
  line-height: 1.4;
}

.card-stats {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  margin-bottom: 1rem;
}

.stat-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.5rem 0.75rem;
  border-radius: 8px;
}

.stat-row.happiness-row {
  background: rgba(255, 204, 0, 0.08);
}

.stat-row.growth-row {
  background: rgba(34, 197, 94, 0.08);
}

.stat-row.burnout-row {
  background: rgba(255, 68, 68, 0.05);
}

.stat-row.efficiency-row {
  background: rgba(0, 255, 255, 0.05);
}

.stat-info {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.stat-icon {
  font-size: 1.1rem;
}

.stat-label {
  font-size: 0.85rem;
  color: var(--text-secondary);
}

.stat-value-bar {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 0.25rem;
}

.stat-number {
  font-size: 1.1rem;
  font-weight: 700;
  color: var(--text-primary);
}

.stat-number.burnout-positive {
  color: var(--accent-green, #22c55e);
}

.stat-number.burnout-negative {
  color: var(--accent-red, #ff4444);
}

.mini-progress {
  width: 80px;
  height: 4px;
  background: var(--bg-input);
  border-radius: 2px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: 2px;
  transition: width 0.5s ease;
}

.progress-fill.happiness-fill {
  background: var(--accent-yellow, #ffcc00);
}

.progress-fill.growth-fill {
  background: var(--accent-green, #22c55e);
}

.card-differences {
  margin-bottom: 1rem;
  padding: 0.75rem;
  background: var(--bg-secondary);
  border-radius: 8px;
}

.differences-label {
  font-size: 0.75rem;
  font-weight: 600;
  color: var(--text-muted);
  margin-bottom: 0.5rem;
}

.differences-list {
  margin: 0;
  padding-left: 1rem;
}

.differences-list li {
  font-size: 0.75rem;
  color: var(--text-secondary);
  line-height: 1.5;
  margin-bottom: 0.25rem;
}

.differences-list li:last-child {
  margin-bottom: 0;
}

.card-traits {
  padding-top: 1rem;
  border-top: 1px solid var(--border-color);
}

.traits-label {
  font-size: 0.75rem;
  font-weight: 600;
  color: var(--text-muted);
  margin-bottom: 0.75rem;
}

.traits-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 0.75rem;
}

.trait-item {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.trait-name {
  font-size: 0.7rem;
  color: var(--text-secondary);
}

.trait-bar {
  height: 4px;
  background: var(--bg-input);
  border-radius: 2px;
  overflow: hidden;
}

.trait-fill {
  height: 100%;
  background: var(--accent-cyan);
  border-radius: 2px;
  transition: width 0.5s ease;
}

.trait-fill.trait-red {
  background: var(--accent-red, #ff4444);
}

.trait-fill.trait-green {
  background: var(--accent-green, #22c55e);
}

.trait-fill.trait-purple {
  background: var(--accent-purple, #a855f7);
}

@media (max-width: 1024px) {
  .comparison-layout {
    grid-template-columns: 1fr;
  }
  
  .sidebar-section {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 1rem;
  }
  
  .auto-update-info {
    grid-column: 1 / -1;
  }
}

@media (max-width: 768px) {
  .sidebar-section {
    grid-template-columns: 1fr;
  }
  
  .comparison-cards {
    grid-template-columns: 1fr;
  }
  
  .summary-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
