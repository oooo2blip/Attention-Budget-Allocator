<template>
  <div class="home-view">
    <div class="page-header">
      <h1 class="page-title">
        <span class="title-icon">⚡</span>
        注意力预算分配器
      </h1>
      <p class="page-subtitle">
        今天是 {{ todayDate }}，合理分配你的注意力资源
      </p>
    </div>

    <div class="main-layout">
      <div class="left-section">
        <div class="card">
          <div class="section-header">
            <h2 class="section-title">
              <span class="section-icon">🎯</span>
              注意力池
            </h2>
            <button class="btn-secondary small" @click="showPoolSettings = true">
              ⚙️ 设置
            </button>
          </div>
          
          <ProgressBar
            label="今日注意力"
            :current="usedAttention"
            :max="poolConfig.totalAttention"
            :remaining="poolConfig.totalAttention - usedAttention"
            :color="poolColor"
          />
          
          <div class="pool-info">
            <div class="info-item">
              <span class="info-label">允许透支</span>
              <span :class="['info-value', { enabled: poolConfig.allowOverdraft }]">
                {{ poolConfig.allowOverdraft ? '✓ 已启用' : '✗ 未启用' }}
              </span>
            </div>
            <div v-if="isOverdraft" class="info-item overdraft-warning">
              <span class="warning-icon">⚠️</span>
              <span class="warning-text">已透支 {{ Math.abs(remainingAttention) }} 点</span>
            </div>
          </div>
        </div>

        <div class="card">
          <StatusPanel :state="currentState" />
        </div>

        <div class="card">
          <div class="section-header">
            <h2 class="section-title">
              <span class="section-icon">📋</span>
              任务列表
            </h2>
            <button class="btn-primary small" @click="openCreateTaskModal">
              ➕ 新建任务
            </button>
          </div>
          
          <div v-if="tasks.length === 0" class="empty-state">
            <div class="empty-icon">📭</div>
            <p class="empty-text">暂无任务</p>
            <p class="empty-hint">点击上方按钮创建你的第一个任务</p>
          </div>
          
          <div v-else class="task-list">
            <TaskCard
              v-for="task in tasks"
              :key="task.id"
              :task="task"
              v-model="allocations[task.id]"
              :task-contribution="getTaskContribution(task.id)"
              :is-low-value="isTaskLowValue(task.id)"
              @change="handleAllocationChange"
              @drag-start="onDragStart"
              @drag-end="onDragEnd"
            />
          </div>
        </div>
      </div>

      <div class="right-section">
        <div class="card result-card" :class="{ 'calculating': isCalculating }">
          <h2 class="section-title">
            <span class="section-icon">📊</span>
            实时计算结果
            <span v-if="isCalculating" class="calculating-indicator">
              <span class="pulse-dot"></span>
              计算中...
            </span>
          </h2>
          
          <div v-if="!hasAllocations" class="result-placeholder">
            <div class="placeholder-icon">🔮</div>
            <p class="placeholder-text">开始分配注意力</p>
            <p class="placeholder-hint">在左侧拖动滑块调整分配，这里将实时显示计算结果</p>
          </div>
          
          <div v-else class="result-panel">
            <div class="metric-row happiness-metric">
              <div class="metric-header">
                <span class="metric-icon">😊</span>
                <span class="metric-label">快乐值</span>
              </div>
              <div class="metric-value-group">
                <AnimatedNumber 
                  :value="animatedHappiness" 
                  :decimals="1"
                  class="metric-number"
                />
                <span class="metric-unit">/ 100</span>
              </div>
            </div>
            
            <div class="progress-bar-row">
              <ProgressBar
                label=""
                :current="animatedHappiness"
                :max="100"
                color="yellow"
                :show-details="false"
                :show-label="false"
              />
            </div>
            
            <div class="metric-row growth-metric">
              <div class="metric-header">
                <span class="metric-icon">📈</span>
                <span class="metric-label">成长值</span>
              </div>
              <div class="metric-value-group">
                <AnimatedNumber 
                  :value="animatedGrowth" 
                  :decimals="1"
                  class="metric-number"
                />
                <span class="metric-unit">/ 100</span>
              </div>
            </div>
            
            <div class="progress-bar-row">
              <ProgressBar
                label=""
                :current="animatedGrowth"
                :max="100"
                color="green"
                :show-details="false"
                :show-label="false"
              />
            </div>

            <div class="metric-row burnout-metric">
              <div class="metric-header">
                <span class="metric-icon">🔥</span>
                <span class="metric-label">倦怠变化</span>
              </div>
              <div class="metric-value-group">
                <AnimatedNumber 
                  :value="animatedBurnoutChange" 
                  :decimals="1"
                  class="metric-number"
                  :class="{ 'positive': animatedBurnoutChange > 0, 'negative': animatedBurnoutChange < 0 }"
                />
              </div>
            </div>

            <div class="waste-rate-section">
              <div class="waste-header">
                <span class="waste-label">⚠️ 注意力浪费率</span>
                <span :class="['waste-value', `waste-${wasteLevel}`]">
                  <AnimatedNumber :value="animatedWasteRate" :decimals="1" />%
                </span>
              </div>
              <div class="waste-description" v-if="simulationResult?.wasteRate">
                <p v-if="simulationResult.wasteRate < 20">
                  ✨ 优秀！注意力使用非常高效
                </p>
                <p v-else-if="simulationResult.wasteRate < 40">
                  💡 良好，可适当减少低价值活动
                </p>
                <p v-else>
                  ⚠️ 浪费率较高，建议优化注意力分配
                </p>
              </div>
            </div>

            <div v-if="simulationResult?.warnings?.length > 0" class="warnings-section">
              <h3 class="warnings-title">系统提示</h3>
              <div class="warning-list">
                <div 
                  v-for="(warning, index) in simulationResult.warnings" 
                  :key="index"
                  class="warning-item"
                >
                  <span class="warning-icon">💡</span>
                  <span class="warning-text">{{ warning }}</span>
                </div>
              </div>
            </div>

            <div class="action-buttons">
              <button 
                class="btn-secondary" 
                @click="handleSimulate"
                :disabled="isCalculating"
              >
                {{ isCalculating ? '计算中...' : '重新计算' }}
              </button>
              <button 
                class="btn-primary" 
                @click="handleSave"
                :disabled="isSaving || !hasValidAllocations"
              >
                {{ isSaving ? '保存中...' : '💾 保存今日分配' }}
              </button>
            </div>
          </div>
        </div>

        <div class="card tips-card">
          <h3 class="tips-title">💡 使用提示</h3>
          <ul class="tips-list">
            <li>
              <span class="tip-icon">🎮</span>
              <span class="tip-text">娱乐类任务提供高即时快乐，但超过30%后会产生衰减</span>
            </li>
            <li>
              <span class="tip-icon">📚</span>
              <span class="tip-text">学习类任务即时快乐低，但能带来高长期成长值</span>
            </li>
            <li>
              <span class="tip-icon">⚖️</span>
              <span class="tip-text">权重越高的任务，成长值贡献越大</span>
            </li>
            <li>
              <span class="tip-icon">🎚️</span>
              <span class="tip-text">拖动滑块实时调整，结果自动计算</span>
            </li>
          </ul>
        </div>
      </div>
    </div>

    <CreateTaskModal
      :show="showCreateTaskModal"
      :edit-task="editingTask"
      @close="closeCreateTaskModal"
      @create="createTask"
      @update="updateTask"
    />

    <div v-if="showPoolSettings" class="modal-overlay" @click.self="showPoolSettings = false">
      <div class="modal-content card">
        <div class="modal-header">
          <h2 class="modal-title">
            <span class="title-icon">⚙️</span>
            注意力池设置
          </h2>
          <button class="close-btn" @click="showPoolSettings = false">✕</button>
        </div>
        
        <div class="form-group">
          <label class="form-label">每日总注意力值</label>
          <input 
            v-model.number="poolEditConfig.totalAttention"
            type="number" 
            min="50"
            max="200"
            class="form-input"
          />
          <span class="form-hint">建议范围：50-200，默认100</span>
        </div>
        
        <div class="form-group">
          <label class="form-label">允许透支</label>
          <div class="toggle-switch" @click="poolEditConfig.allowOverdraft = !poolEditConfig.allowOverdraft">
            <div :class="['toggle-thumb', { active: poolEditConfig.allowOverdraft }]"></div>
          </div>
          <span class="form-hint">
            {{ poolEditConfig.allowOverdraft ? '已启用：允许注意力透支' : '未启用：注意力用完后无法继续分配' }}
          </span>
        </div>
        
        <div class="modal-footer">
          <button class="btn-secondary" @click="showPoolSettings = false">取消</button>
          <button class="btn-primary" @click="savePoolSettings">保存设置</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, reactive, onMounted, watch, nextTick } from 'vue'
import { poolApi, taskApi, allocationApi, stateApi } from '../services/api'
import ProgressBar from '../components/ProgressBar.vue'
import TaskCard from '../components/TaskCard.vue'
import CreateTaskModal from '../components/CreateTaskModal.vue'
import StatusPanel from '../components/StatusPanel.vue'
import AnimatedNumber from '../components/AnimatedNumber.vue'

const todayDate = computed(() => {
  const now = new Date()
  return now.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
})

const tasks = ref([])
const poolConfig = reactive({
  totalAttention: 100,
  allowOverdraft: false
})

const poolEditConfig = reactive({
  totalAttention: 100,
  allowOverdraft: false
})

const allocations = reactive({})
const simulationResult = ref(null)
const showCreateTaskModal = ref(false)
const showPoolSettings = ref(false)
const editingTask = ref(null)
const isCalculating = ref(false)
const isSaving = ref(false)
const currentState = ref(null)
const isDragging = ref(false)

const animatedHappiness = ref(0)
const animatedGrowth = ref(0)
const animatedWasteRate = ref(0)
const animatedBurnoutChange = ref(0)

watch(() => simulationResult.value, (result) => {
  if (result) {
    animatedHappiness.value = result.happinessValue || 0
    animatedGrowth.value = result.growthValue || 0
    animatedWasteRate.value = result.wasteRate || 0
    animatedBurnoutChange.value = result.burnoutDelta || 0
  }
}, { deep: true })

const hasAllocations = computed(() => {
  return Object.values(allocations).some(v => v > 0)
})

const hasValidAllocations = computed(() => {
  if (!hasAllocations.value) return false
  if (isOverdraft.value && !poolConfig.allowOverdraft) return false
  return true
})

const usedAttention = computed(() => {
  return Object.values(allocations).reduce((sum, val) => sum + (val || 0), 0)
})

const remainingAttention = computed(() => {
  return poolConfig.totalAttention - usedAttention.value
})

const isOverdraft = computed(() => {
  return remainingAttention.value < 0
})

const poolColor = computed(() => {
  if (isOverdraft.value) return 'red'
  if (usedAttention.value > poolConfig.totalAttention * 0.8) return 'yellow'
  return 'cyan'
})

const wasteLevel = computed(() => {
  const rate = simulationResult.value?.wasteRate || 0
  if (rate < 20) return 'low'
  if (rate < 40) return 'medium'
  return 'high'
})

const getTaskContribution = (taskId) => {
  if (!simulationResult.value?.taskDetails) return null
  const detail = simulationResult.value.taskDetails.find(d => d.taskId === taskId)
  if (!detail) return null
  return detail.happinessContribution > detail.growthContribution 
    ? detail.happinessContribution 
    : detail.growthContribution
}

const isTaskLowValue = (taskId) => {
  if (!simulationResult.value?.taskDetails) return false
  const detail = simulationResult.value.taskDetails.find(d => d.taskId === taskId)
  return detail?.isLowValue || false
}

const loadData = async () => {
  try {
    const [poolRes, tasksRes, stateRes] = await Promise.all([
      poolApi.getTodayPool(),
      taskApi.getAllTasks(),
      stateApi.getCurrentState()
    ])
    
    if (poolRes.success && poolRes.data) {
      poolConfig.totalAttention = poolRes.data.totalAttention
      poolConfig.allowOverdraft = poolRes.data.allowOverdraft
    }
    
    if (tasksRes.success && tasksRes.data) {
      tasks.value = tasksRes.data
      tasks.value.forEach(task => {
        if (allocations[task.id] === undefined) {
          allocations[task.id] = task.cost
        }
      })
    }
    
    if (stateRes.success && stateRes.data) {
      currentState.value = stateRes.data
    }
    
    if (hasAllocations.value) {
      await nextTick()
      handleSimulate()
    }
  } catch (error) {
    console.error('加载数据失败:', error)
    addDefaultTasks()
  }
}

const addDefaultTasks = () => {
  const defaultTasks = [
    { id: 1, name: '阅读专业书籍', cost: 15, type: 'LEARNING', rewardType: 'LONG_TERM_GAIN', weight: 2.0 },
    { id: 2, name: '玩游戏/刷视频', cost: 20, type: 'ENTERTAINMENT', rewardType: 'SHORT_TERM_HAPPINESS', weight: 0.5 },
    { id: 3, name: '工作项目开发', cost: 25, type: 'WORK', rewardType: 'LONG_TERM_GAIN', weight: 1.5 },
    { id: 4, name: '社交聚会', cost: 10, type: 'SOCIAL', rewardType: 'SHORT_TERM_HAPPINESS', weight: 1.0 },
    { id: 5, name: '在线课程学习', cost: 15, type: 'LEARNING', rewardType: 'LONG_TERM_GAIN', weight: 2.0 }
  ]
  tasks.value = defaultTasks
  defaultTasks.forEach(task => {
    allocations[task.id] = task.cost
  })
}

const handleAllocationChange = () => {
  if (hasAllocations.value) {
    if (isDragging.value) {
      debouncedSimulateDrag()
    } else {
      debouncedSimulate()
    }
  } else {
    simulationResult.value = null
  }
}

const onDragStart = () => {
  isDragging.value = true
}

const onDragEnd = () => {
  isDragging.value = false
  if (hasAllocations.value) {
    handleSimulate()
  }
}

let simulateTimeout = null
const debouncedSimulate = () => {
  if (simulateTimeout) clearTimeout(simulateTimeout)
  simulateTimeout = setTimeout(handleSimulate, 300)
}

let dragSimulateTimeout = null
const debouncedSimulateDrag = () => {
  if (dragSimulateTimeout) clearTimeout(dragSimulateTimeout)
  dragSimulateTimeout = setTimeout(handleSimulate, 150)
}

let lastRequestTime = 0
let pendingRequest = false

const handleSimulate = async () => {
  if (!hasAllocations.value) return
  
  const now = Date.now()
  
  if (now - lastRequestTime < 100) {
    pendingRequest = true
    return
  }
  
  lastRequestTime = now
  isCalculating.value = true
  
  try {
    const allocationItems = Object.entries(allocations)
      .filter(([_, amount]) => amount > 0)
      .map(([taskId, amount]) => ({
        taskId: parseInt(taskId),
        allocatedAmount: amount
      }))
    
    const res = await allocationApi.simulate({
      allocations: allocationItems
    })
    
    if (res.success) {
      simulationResult.value = res.data
    }
    
    await nextTick()
    
    if (pendingRequest) {
      pendingRequest = false
      handleSimulate()
    }
  } catch (error) {
    console.error('模拟计算失败:', error)
  } finally {
    isCalculating.value = false
  }
}

const handleSave = async () => {
  if (!hasValidAllocations.value) return
  
  isSaving.value = true
  
  try {
    const allocationItems = Object.entries(allocations)
      .filter(([_, amount]) => amount > 0)
      .map(([taskId, amount]) => ({
        taskId: parseInt(taskId),
        allocatedAmount: amount
      }))
    
    const res = await allocationApi.save({
      allocations: allocationItems
    })
    
    if (res.success) {
      simulationResult.value = res.data
      alert('✅ 今日分配已保存！')
    }
  } catch (error) {
    console.error('保存失败:', error)
    alert('保存失败，请重试')
  } finally {
    isSaving.value = false
  }
}

const openCreateTaskModal = (task = null) => {
  editingTask.value = task
  showCreateTaskModal.value = true
}

const closeCreateTaskModal = () => {
  showCreateTaskModal.value = false
  editingTask.value = null
}

const createTask = async (taskData) => {
  try {
    const res = await taskApi.createTask(taskData)
    if (res.success) {
      tasks.value.unshift(res.data)
      allocations[res.data.id] = res.data.cost
    }
  } catch (error) {
    console.error('创建任务失败:', error)
    const newTask = { ...taskData, id: Date.now() }
    tasks.value.unshift(newTask)
    allocations[newTask.id] = newTask.cost
  }
  closeCreateTaskModal()
}

const updateTask = async (taskData) => {
  try {
    const res = await taskApi.updateTask(taskData.id, taskData)
    if (res.success) {
      const index = tasks.value.findIndex(t => t.id === taskData.id)
      if (index !== -1) {
        tasks.value[index] = res.data
      }
    }
  } catch (error) {
    console.error('更新任务失败:', error)
    const index = tasks.value.findIndex(t => t.id === taskData.id)
    if (index !== -1) {
      tasks.value[index] = taskData
    }
  }
  closeCreateTaskModal()
}

const savePoolSettings = async () => {
  try {
    const res = await poolApi.updateTodayPool({
      totalAttention: poolEditConfig.totalAttention,
      allowOverdraft: poolEditConfig.allowOverdraft
    })
    
    if (res.success) {
      poolConfig.totalAttention = res.data.totalAttention
      poolConfig.allowOverdraft = res.data.allowOverdraft
    }
  } catch (error) {
    console.error('保存设置失败:', error)
    poolConfig.totalAttention = poolEditConfig.totalAttention
    poolConfig.allowOverdraft = poolEditConfig.allowOverdraft
  }
  showPoolSettings.value = false
}

watch(showPoolSettings, (show) => {
  if (show) {
    poolEditConfig.totalAttention = poolConfig.totalAttention
    poolEditConfig.allowOverdraft = poolConfig.allowOverdraft
  }
})

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.home-view {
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
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

.page-subtitle {
  margin: 0;
  color: var(--text-secondary);
  font-size: 1.05rem;
}

.main-layout {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 2rem;
}

.left-section, .right-section {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin: 0;
  font-size: 1.15rem;
}

.section-icon {
  font-size: 1.3rem;
}

.btn-primary.small, .btn-secondary.small {
  padding: 0.5rem 1rem;
  font-size: 0.85rem;
}

.pool-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid var(--border-color);
}

.info-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.9rem;
}

.info-label {
  color: var(--text-secondary);
}

.info-value {
  color: var(--text-muted);
  font-weight: 500;
}

.info-value.enabled {
  color: var(--accent-green);
}

.overdraft-warning {
  padding: 0.5rem 0.75rem;
  background: rgba(255, 68, 68, 0.1);
  border-radius: 6px;
  border: 1px solid rgba(255, 68, 68, 0.3);
}

.warning-text {
  color: var(--accent-red);
  font-weight: 600;
}

.empty-state {
  text-align: center;
  padding: 3rem 1rem;
}

.empty-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
  opacity: 0.5;
}

.empty-text {
  color: var(--text-secondary);
  font-size: 1.1rem;
  margin: 0 0 0.5rem 0;
}

.empty-hint {
  color: var(--text-muted);
  font-size: 0.9rem;
  margin: 0;
}

.task-list {
  max-height: 500px;
  overflow-y: auto;
  padding-right: 0.5rem;
}

.result-card {
  transition: all 0.3s ease;
}

.result-card.calculating {
  box-shadow: 0 0 20px rgba(0, 255, 255, 0.1);
}

.calculating-indicator {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  margin-left: auto;
  font-size: 0.85rem;
  color: var(--accent-cyan);
  opacity: 0.8;
}

.pulse-dot {
  width: 8px;
  height: 8px;
  background: var(--accent-cyan);
  border-radius: 50%;
  animation: pulse 1s infinite;
}

.result-placeholder {
  text-align: center;
  padding: 3rem 1rem;
}

.placeholder-icon {
  font-size: 3.5rem;
  margin-bottom: 1rem;
  opacity: 0.4;
}

.placeholder-text {
  color: var(--text-secondary);
  font-size: 1.1rem;
  margin: 0 0 0.5rem 0;
}

.placeholder-hint {
  color: var(--text-muted);
  font-size: 0.85rem;
  margin: 0;
  line-height: 1.6;
}

.result-panel {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.metric-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.75rem 1rem;
  background: var(--bg-secondary);
  border-radius: 10px;
  border: 1px solid var(--border-color);
  transition: all 0.3s ease;
}

.metric-row:hover {
  border-color: rgba(0, 255, 255, 0.3);
}

.metric-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.metric-icon {
  font-size: 1.2rem;
}

.metric-label {
  font-weight: 600;
  color: var(--text-primary);
}

.metric-value-group {
  display: flex;
  align-items: baseline;
  gap: 0.25rem;
}

.metric-number {
  font-size: 1.4rem;
  font-weight: 700;
}

.metric-number.positive {
  color: var(--accent-red);
}

.metric-number.negative {
  color: var(--accent-green);
}

.metric-unit {
  font-size: 0.85rem;
  color: var(--text-muted);
}

.happiness-metric .metric-number {
  color: var(--accent-yellow);
}

.growth-metric .metric-number {
  color: var(--accent-green);
}

.burnout-metric .metric-number {
  color: var(--accent-orange);
}

.progress-bar-row {
  padding: 0 0.25rem;
}

.waste-rate-section {
  padding: 1rem;
  background: var(--bg-secondary);
  border-radius: 10px;
  border: 1px solid var(--border-color);
}

.waste-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
}

.waste-label {
  font-weight: 600;
  color: var(--text-primary);
}

.waste-value {
  font-size: 1.25rem;
  font-weight: 700;
}

.waste-value.waste-low {
  color: var(--accent-green);
}

.waste-value.waste-medium {
  color: var(--accent-yellow);
}

.waste-value.waste-high {
  color: var(--accent-red);
}

.waste-description p {
  margin: 0;
  font-size: 0.9rem;
}

.warnings-section {
  padding: 1rem;
  background: rgba(255, 136, 0, 0.08);
  border-radius: 10px;
  border: 1px solid rgba(255, 136, 0, 0.2);
}

.warnings-title {
  margin: 0 0 0.75rem 0;
  font-size: 0.95rem;
  color: var(--accent-orange);
}

.warning-list {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.warning-item {
  display: flex;
  align-items: flex-start;
  gap: 0.5rem;
  font-size: 0.85rem;
  color: var(--text-secondary);
  line-height: 1.5;
}

.action-buttons {
  display: flex;
  gap: 1rem;
  margin-top: 0.5rem;
}

.action-buttons .btn-primary,
.action-buttons .btn-secondary {
  flex: 1;
  text-align: center;
}

.tips-card {
  background: linear-gradient(135deg, rgba(0, 255, 255, 0.05), rgba(0, 170, 255, 0.05));
}

.tips-title {
  margin: 0 0 1rem 0;
  font-size: 1rem;
}

.tips-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.tips-list li {
  display: flex;
  align-items: flex-start;
  gap: 0.75rem;
  font-size: 0.85rem;
  color: var(--text-secondary);
  line-height: 1.5;
}

.tip-icon {
  font-size: 1.1rem;
  flex-shrink: 0;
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
  animation: fadeIn 0.2s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.modal-content {
  width: 100%;
  max-width: 450px;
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
  font-size: 1.2rem;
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

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  margin-bottom: 1.25rem;
}

.form-label {
  font-size: 0.9rem;
  font-weight: 600;
  color: var(--text-primary);
}

.form-input {
  padding: 0.75rem 1rem;
  font-size: 1rem;
}

.form-hint {
  font-size: 0.75rem;
  color: var(--text-muted);
}

.toggle-switch {
  width: 56px;
  height: 30px;
  background: var(--bg-secondary);
  border-radius: 15px;
  position: relative;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid var(--border-color);
}

.toggle-thumb {
  width: 24px;
  height: 24px;
  background: var(--text-muted);
  border-radius: 50%;
  position: absolute;
  top: 2px;
  left: 2px;
  transition: all 0.3s ease;
}

.toggle-thumb.active {
  left: 28px;
  background: var(--accent-cyan);
  box-shadow: 0 0 10px rgba(0, 255, 255, 0.5);
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid var(--border-color);
}

@media (max-width: 1024px) {
  .main-layout {
    grid-template-columns: 1fr;
  }
  
  .task-list {
    max-height: none;
    overflow: visible;
  }
}

@media (max-width: 600px) {
  .page-title {
    font-size: 1.5rem;
  }
  
  .title-icon {
    font-size: 2rem;
  }
  
  .action-buttons {
    flex-direction: column;
  }
}
</style>
