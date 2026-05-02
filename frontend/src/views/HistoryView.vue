<template>
  <div class="history-view">
    <div class="page-header">
      <h1 class="page-title">
        <span class="title-icon">📅</span>
        历史记录
      </h1>
      <p class="page-subtitle">查看过去的注意力分配记录</p>
    </div>

    <div class="controls-bar card">
      <div class="filter-group">
        <label class="filter-label">时间范围</label>
        <div class="filter-buttons">
          <button 
            v-for="range in timeRanges" 
            :key="range.value"
            :class="['filter-btn', { active: selectedRange === range.value }]"
            @click="selectRange(range.value)"
          >
            {{ range.label }}
          </button>
        </div>
      </div>
    </div>

    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
      <p class="loading-text">加载中...</p>
    </div>

    <div v-else-if="historyData.length === 0" class="empty-state card">
      <div class="empty-icon">📭</div>
      <h3 class="empty-title">暂无历史记录</h3>
      <p class="empty-text">
        开始使用注意力分配器后，你的每日分配记录将显示在这里。
      </p>
      <router-link to="/" class="btn-primary">
        开始分配注意力
      </router-link>
    </div>

    <div v-else class="timeline">
      <div class="timeline-line"></div>
      
      <div 
        v-for="(record, index) in historyData" 
        :key="record.date"
        class="timeline-item"
      >
        <div class="timeline-dot">
          <span class="dot-icon">{{ getDotIcon(record) }}</span>
        </div>
        
        <div class="timeline-content card">
          <div class="record-header">
            <div class="date-info">
              <h3 class="record-date">{{ formatDate(record.date) }}</h3>
              <span class="record-weekday">{{ formatWeekday(record.date) }}</span>
            </div>
            <div :class="['status-badge', record.isOverdraft ? 'overdraft' : 'normal']">
              {{ record.isOverdraft ? '⚠️ 透支' : '✓ 正常' }}
            </div>
          </div>
          
          <div class="record-stats">
            <div class="stat-item">
              <div class="stat-header">
                <span class="stat-icon">⚡</span>
                <span class="stat-label">注意力</span>
              </div>
              <div class="stat-value">
                {{ record.usedAttention }} / {{ record.totalAttention }}
              </div>
              <div class="stat-bar">
                <div 
                  class="stat-bar-fill"
                  :style="{ 
                    width: `${Math.min((record.usedAttention / record.totalAttention) * 100, 100)}%`,
                    background: record.isOverdraft ? 'linear-gradient(90deg, var(--accent-red), #ff6666)' : 'linear-gradient(90deg, var(--accent-cyan), var(--accent-blue))'
                  }"
                ></div>
              </div>
            </div>
            
            <div class="stat-item">
              <div class="stat-header">
                <span class="stat-icon">😊</span>
                <span class="stat-label">快乐值</span>
              </div>
              <div class="stat-value highlight-yellow">{{ record.happinessValue?.toFixed(1) || 0 }}</div>
            </div>
            
            <div class="stat-item">
              <div class="stat-header">
                <span class="stat-icon">📈</span>
                <span class="stat-label">成长值</span>
              </div>
              <div class="stat-value highlight-green">{{ record.growthValue?.toFixed(1) || 0 }}</div>
            </div>
            
            <div class="stat-item">
              <div class="stat-header">
                <span class="stat-icon">⚠️</span>
                <span class="stat-label">浪费率</span>
              </div>
              <div 
                :class="['stat-value', getWasteRateClass(record.wasteRate)]"
              >
                {{ record.wasteRate?.toFixed(1) || 0 }}%
              </div>
            </div>
          </div>
          
          <div class="record-insight" v-if="getInsightText(record)">
            <span class="insight-icon">💡</span>
            <span class="insight-text">{{ getInsightText(record) }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { historyApi } from '../services/api'

const loading = ref(false)
const historyData = ref([])
const selectedRange = ref(7)

const timeRanges = [
  { label: '近7天', value: 7 },
  { label: '近14天', value: 14 },
  { label: '近30天', value: 30 }
]

const selectRange = (days) => {
  selectedRange.value = days
  loadHistory()
}

const loadHistory = async () => {
  loading.value = true
  
  try {
    const res = await historyApi.getRecentHistory(selectedRange.value)
    if (res.success && res.data) {
      historyData.value = res.data.sort((a, b) => 
        new Date(b.date) - new Date(a.date)
      )
    }
  } catch (error) {
    console.error('加载历史记录失败:', error)
    generateMockData()
  } finally {
    loading.value = false
  }
}

const generateMockData = () => {
  const today = new Date()
  const mockData = []
  
  for (let i = 0; i < Math.min(selectedRange.value, 10); i++) {
    const date = new Date(today)
    date.setDate(date.getDate() - i)
    
    const usedAttention = Math.floor(Math.random() * 60) + 50
    const happinessValue = Math.random() * 60 + 20
    const growthValue = Math.random() * 50 + 15
    const wasteRate = Math.random() * 50 + 10
    
    mockData.push({
      date: date.toISOString().split('T')[0],
      totalAttention: 100,
      usedAttention: usedAttention,
      isOverdraft: usedAttention > 100,
      happinessValue: happinessValue,
      growthValue: growthValue,
      wasteRate: wasteRate
    })
  }
  
  historyData.value = mockData
}

const formatDate = (dateStr) => {
  const date = new Date(dateStr)
  const today = new Date()
  const yesterday = new Date(today)
  yesterday.setDate(yesterday.getDate() - 1)
  
  const dateOnly = date.toDateString()
  if (dateOnly === today.toDateString()) {
    return '今天'
  }
  if (dateOnly === yesterday.toDateString()) {
    return '昨天'
  }
  
  return date.toLocaleDateString('zh-CN', {
    month: 'long',
    day: 'numeric'
  })
}

const formatWeekday = (dateStr) => {
  const date = new Date(dateStr)
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return weekdays[date.getDay()]
}

const getDotIcon = (record) => {
  if (record.isOverdraft) return '🔴'
  if (record.growthValue > 50) return '🟢'
  if (record.happinessValue > 60) return '🟡'
  return '🔵'
}

const getWasteRateClass = (rate) => {
  if (rate < 20) return 'highlight-green'
  if (rate < 40) return 'highlight-yellow'
  return 'highlight-red'
}

const getInsightText = (record) => {
  const insights = []
  
  if (record.growthValue > 60) {
    insights.push('成长值表现优秀，继续保持学习和工作的投入！')
  } else if (record.growthValue < 20) {
    insights.push('成长值较低，建议增加学习类任务的时间。')
  }
  
  if (record.wasteRate > 40) {
    insights.push('注意力浪费率较高，考虑减少娱乐活动。')
  }
  
  if (record.isOverdraft) {
    insights.push('当日注意力已透支，注意控制消耗。')
  }
  
  if (record.happinessValue > 70 && record.growthValue > 40) {
    insights.push('快乐和成长平衡得很好！')
  }
  
  return insights[0] || ''
}

onMounted(() => {
  loadHistory()
})
</script>

<style scoped>
.history-view {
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

.controls-bar {
  margin-bottom: 2rem;
  display: flex;
  align-items: center;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.filter-label {
  font-weight: 600;
  color: var(--text-secondary);
}

.filter-buttons {
  display: flex;
  gap: 0.5rem;
}

.filter-btn {
  padding: 0.5rem 1rem;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  color: var(--text-secondary);
  font-size: 0.9rem;
  transition: all 0.2s ease;
}

.filter-btn:hover {
  border-color: var(--accent-cyan);
  color: var(--accent-cyan);
}

.filter-btn.active {
  background: linear-gradient(135deg, var(--accent-cyan), var(--accent-blue));
  color: var(--bg-primary);
  border-color: transparent;
  font-weight: 600;
}

.loading-state {
  text-align: center;
  padding: 4rem 1rem;
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 3px solid var(--border-color);
  border-top-color: var(--accent-cyan);
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1.5rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-text {
  color: var(--text-secondary);
  font-size: 1rem;
}

.empty-state {
  text-align: center;
  padding: 4rem 2rem;
}

.empty-icon {
  font-size: 4rem;
  margin-bottom: 1.5rem;
  opacity: 0.5;
}

.empty-title {
  margin: 0 0 1rem 0;
  font-size: 1.3rem;
  color: var(--text-primary);
}

.empty-text {
  margin: 0 0 2rem 0;
  color: var(--text-secondary);
  line-height: 1.6;
  max-width: 400px;
  margin-left: auto;
  margin-right: auto;
}

.timeline {
  position: relative;
  padding-left: 2rem;
}

.timeline-line {
  position: absolute;
  left: 0.75rem;
  top: 0;
  bottom: 0;
  width: 2px;
  background: linear-gradient(180deg, var(--accent-cyan), var(--accent-blue), transparent);
  opacity: 0.3;
}

.timeline-item {
  position: relative;
  margin-bottom: 2rem;
}

.timeline-dot {
  position: absolute;
  left: -2rem;
  top: 1.5rem;
  width: 1.5rem;
  height: 1.5rem;
  background: var(--bg-card);
  border: 2px solid var(--accent-cyan);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 0 15px rgba(0, 255, 255, 0.3);
  z-index: 1;
}

.dot-icon {
  font-size: 0.9rem;
}

.timeline-content {
  position: relative;
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1.25rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid var(--border-color);
}

.date-info {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.record-date {
  margin: 0;
  font-size: 1.2rem;
  color: var(--text-primary);
}

.record-weekday {
  font-size: 0.85rem;
  color: var(--text-muted);
}

.status-badge {
  padding: 0.35rem 0.85rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 600;
}

.status-badge.normal {
  background: rgba(0, 255, 136, 0.15);
  color: var(--accent-green);
  border: 1px solid rgba(0, 255, 136, 0.3);
}

.status-badge.overdraft {
  background: rgba(255, 68, 68, 0.15);
  color: var(--accent-red);
  border: 1px solid rgba(255, 68, 68, 0.3);
}

.record-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1rem;
  margin-bottom: 1rem;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.stat-header {
  display: flex;
  align-items: center;
  gap: 0.4rem;
}

.stat-icon {
  font-size: 1rem;
}

.stat-label {
  font-size: 0.8rem;
  color: var(--text-secondary);
}

.stat-value {
  font-size: 1.2rem;
  font-weight: 700;
  color: var(--text-primary);
}

.stat-value.highlight-green {
  color: var(--accent-green);
}

.stat-value.highlight-yellow {
  color: var(--accent-yellow);
}

.stat-value.highlight-red {
  color: var(--accent-red);
}

.stat-bar {
  width: 100%;
  height: 6px;
  background: var(--bg-secondary);
  border-radius: 3px;
  overflow: hidden;
}

.stat-bar-fill {
  height: 100%;
  border-radius: 3px;
  transition: width 0.5s ease;
}

.record-insight {
  display: flex;
  align-items: flex-start;
  gap: 0.5rem;
  padding: 0.75rem 1rem;
  background: rgba(0, 255, 255, 0.05);
  border-radius: 8px;
  border: 1px solid rgba(0, 255, 255, 0.1);
}

.insight-icon {
  font-size: 1rem;
  flex-shrink: 0;
}

.insight-text {
  font-size: 0.85rem;
  color: var(--text-secondary);
  line-height: 1.5;
}

@media (max-width: 768px) {
  .timeline {
    padding-left: 1.5rem;
  }
  
  .timeline-dot {
    left: -1.5rem;
    width: 1.25rem;
    height: 1.25rem;
  }
  
  .record-stats {
    grid-template-columns: repeat(2, 1fr);
    gap: 1rem;
  }
  
  .controls-bar {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }
  
  .filter-group {
    flex-direction: column;
    align-items: flex-start;
    width: 100%;
  }
  
  .filter-buttons {
    width: 100%;
    flex-wrap: wrap;
  }
  
  .filter-btn {
    flex: 1;
    min-width: 80px;
    text-align: center;
  }
}

@media (max-width: 480px) {
  .record-stats {
    grid-template-columns: 1fr;
  }
  
  .record-header {
    flex-direction: column;
    gap: 0.75rem;
  }
}
</style>
