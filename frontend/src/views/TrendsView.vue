<template>
  <div class="trends-view">
    <div class="page-header">
      <h1 class="page-title">
        <span class="title-icon">📈</span>
        趋势分析
      </h1>
      <p class="page-subtitle">了解你的注意力分配长期变化趋势</p>
    </div>

    <div class="controls-bar card">
      <div class="filter-group">
        <label class="filter-label">分析周期</label>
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
      <p class="loading-text">分析数据中...</p>
    </div>

    <div v-else-if="!hasData" class="empty-state card">
      <div class="empty-icon">📊</div>
      <h3 class="empty-title">数据不足</h3>
      <p class="empty-text">
        需要至少3天的历史数据才能生成趋势分析。请继续记录你的注意力分配。
      </p>
      <router-link to="/" class="btn-primary">
        开始记录
      </router-link>
    </div>

    <div v-else class="trends-content">
      <div class="summary-cards">
        <div class="summary-card card">
          <div class="summary-icon avg">📊</div>
          <div class="summary-content">
            <div class="summary-label">平均快乐值</div>
            <div class="summary-value">{{ trends.avgHappiness?.toFixed(1) || 0 }}</div>
            <div :class="['trend-indicator', trends.happinessTrend]">
              <span class="trend-arrow">{{ getTrendArrow(trends.happinessTrend) }}</span>
              <span class="trend-text">{{ getTrendText(trends.happinessTrend) }}</span>
            </div>
          </div>
        </div>

        <div class="summary-card card">
          <div class="summary-icon growth">📈</div>
          <div class="summary-content">
            <div class="summary-label">平均成长值</div>
            <div class="summary-value">{{ trends.avgGrowth?.toFixed(1) || 0 }}</div>
            <div :class="['trend-indicator', trends.growthTrend]">
              <span class="trend-arrow">{{ getTrendArrow(trends.growthTrend) }}</span>
              <span class="trend-text">{{ getTrendText(trends.growthTrend) }}</span>
            </div>
          </div>
        </div>

        <div class="summary-card card">
          <div class="summary-icon waste">⚠️</div>
          <div class="summary-content">
            <div class="summary-label">平均浪费率</div>
            <div class="summary-value">{{ trends.avgWasteRate?.toFixed(1) || 0 }}%</div>
            <div :class="['trend-indicator', trends.wasteTrend === 'UP' ? 'DOWN' : (trends.wasteTrend === 'DOWN' ? 'UP' : trends.wasteTrend)]">
              <span class="trend-arrow">{{ trends.wasteTrend === 'UP' ? '↓' : (trends.wasteTrend === 'DOWN' ? '↑' : '→') }}</span>
              <span class="trend-text">{{ trends.wasteTrend === 'UP' ? '恶化' : (trends.wasteTrend === 'DOWN' ? '改善' : '稳定') }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="charts-section">
        <div class="chart-card card">
          <h3 class="chart-title">
            <span class="chart-icon">😊</span>
            快乐值趋势
          </h3>
          <div class="chart-container">
            <svg :viewBox="`0 0 ${chartWidth} ${chartHeight}`" class="line-chart">
              <defs>
                <linearGradient id="happinessGradient" x1="0%" y1="0%" x2="0%" y2="100%">
                  <stop offset="0%" style="stop-color:rgba(255, 255, 0, 0.3)" />
                  <stop offset="100%" style="stop-color:rgba(255, 255, 0, 0.02)" />
                </linearGradient>
              </defs>
              
              <g class="grid-lines">
                <line v-for="i in 5" :key="i"
                  :x1="paddingLeft"
                  :y1="paddingTop + (i - 1) * gridHeight"
                  :x2="chartWidth - paddingRight"
                  :y2="paddingTop + (i - 1) * gridHeight"
                  class="grid-line"
                />
              </g>
              
              <polygon
                v-if="happinessAreaPath"
                :points="happinessAreaPath"
                fill="url(#happinessGradient)"
              />
              
              <polyline
                :points="happinessLinePath"
                fill="none"
                stroke="var(--accent-yellow)"
                stroke-width="3"
                stroke-linecap="round"
                stroke-linejoin="round"
                class="chart-line"
              />
              
              <g class="data-points">
                <circle
                  v-for="(point, index) in chartData"
                  :key="index"
                  :cx="getX(index)"
                  :cy="getY(point.happinessValue, 100)"
                  r="5"
                  fill="var(--accent-yellow)"
                  class="data-point"
                />
              </g>
              
              <g class="y-axis-labels">
                <text v-for="i in 5" :key="i"
                  :x="paddingLeft - 10"
                  :y="paddingTop + (i - 1) * gridHeight + 4"
                  class="axis-label"
                  text-anchor="end"
                >{{ 100 - (i - 1) * 25 }}</text>
              </g>
            </svg>
            
            <div class="chart-labels">
              <div 
                v-for="(point, index) in chartData" 
                :key="index"
                class="x-label"
                :style="{ left: `${getLabelX(index)}%` }"
              >
                <span class="label-date">{{ formatShortDate(point.date) }}</span>
                <span class="label-value">{{ point.happinessValue?.toFixed(0) }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="chart-card card">
          <h3 class="chart-title">
            <span class="chart-icon">📈</span>
            成长值趋势
          </h3>
          <div class="chart-container">
            <svg :viewBox="`0 0 ${chartWidth} ${chartHeight}`" class="line-chart">
              <defs>
                <linearGradient id="growthGradient" x1="0%" y1="0%" x2="0%" y2="100%">
                  <stop offset="0%" style="stop-color:rgba(0, 255, 136, 0.3)" />
                  <stop offset="100%" style="stop-color:rgba(0, 255, 136, 0.02)" />
                </linearGradient>
              </defs>
              
              <g class="grid-lines">
                <line v-for="i in 5" :key="i"
                  :x1="paddingLeft"
                  :y1="paddingTop + (i - 1) * gridHeight"
                  :x2="chartWidth - paddingRight"
                  :y2="paddingTop + (i - 1) * gridHeight"
                  class="grid-line"
                />
              </g>
              
              <polygon
                v-if="growthAreaPath"
                :points="growthAreaPath"
                fill="url(#growthGradient)"
              />
              
              <polyline
                :points="growthLinePath"
                fill="none"
                stroke="var(--accent-green)"
                stroke-width="3"
                stroke-linecap="round"
                stroke-linejoin="round"
                class="chart-line"
              />
              
              <g class="data-points">
                <circle
                  v-for="(point, index) in chartData"
                  :key="index"
                  :cx="getX(index)"
                  :cy="getY(point.growthValue, 100)"
                  r="5"
                  fill="var(--accent-green)"
                  class="data-point"
                />
              </g>
              
              <g class="y-axis-labels">
                <text v-for="i in 5" :key="i"
                  :x="paddingLeft - 10"
                  :y="paddingTop + (i - 1) * gridHeight + 4"
                  class="axis-label"
                  text-anchor="end"
                >{{ 100 - (i - 1) * 25 }}</text>
              </g>
            </svg>
            
            <div class="chart-labels">
              <div 
                v-for="(point, index) in chartData" 
                :key="index"
                class="x-label"
                :style="{ left: `${getLabelX(index)}%` }"
              >
                <span class="label-date">{{ formatShortDate(point.date) }}</span>
                <span class="label-value">{{ point.growthValue?.toFixed(0) }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="chart-card card">
          <h3 class="chart-title">
            <span class="chart-icon">⚠️</span>
            浪费率趋势
          </h3>
          <div class="chart-container">
            <svg :viewBox="`0 0 ${chartWidth} ${chartHeight}`" class="line-chart">
              <defs>
                <linearGradient id="wasteGradient" x1="0%" y1="0%" x2="0%" y2="100%">
                  <stop offset="0%" style="stop-color:rgba(255, 68, 68, 0.3)" />
                  <stop offset="100%" style="stop-color:rgba(255, 68, 68, 0.02)" />
                </linearGradient>
              </defs>
              
              <g class="grid-lines">
                <line v-for="i in 5" :key="i"
                  :x1="paddingLeft"
                  :y1="paddingTop + (i - 1) * gridHeight"
                  :x2="chartWidth - paddingRight"
                  :y2="paddingTop + (i - 1) * gridHeight"
                  class="grid-line"
                />
              </g>
              
              <polygon
                v-if="wasteAreaPath"
                :points="wasteAreaPath"
                fill="url(#wasteGradient)"
              />
              
              <polyline
                :points="wasteLinePath"
                fill="none"
                stroke="var(--accent-red)"
                stroke-width="3"
                stroke-linecap="round"
                stroke-linejoin="round"
                class="chart-line"
              />
              
              <g class="data-points">
                <circle
                  v-for="(point, index) in chartData"
                  :key="index"
                  :cx="getX(index)"
                  :cy="getY(point.wasteRate, 100)"
                  r="5"
                  fill="var(--accent-red)"
                  class="data-point"
                />
              </g>
              
              <g class="y-axis-labels">
                <text v-for="i in 5" :key="i"
                  :x="paddingLeft - 10"
                  :y="paddingTop + (i - 1) * gridHeight + 4"
                  class="axis-label"
                  text-anchor="end"
                >{{ 100 - (i - 1) * 25 }}%</text>
              </g>
            </svg>
            
            <div class="chart-labels">
              <div 
                v-for="(point, index) in chartData" 
                :key="index"
                class="x-label"
                :style="{ left: `${getLabelX(index)}%` }"
              >
                <span class="label-date">{{ formatShortDate(point.date) }}</span>
                <span class="label-value">{{ point.wasteRate?.toFixed(0) }}%</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="insights-card card">
        <h3 class="insights-title">💡 趋势洞察</h3>
        <div class="insights-list">
          <div v-if="trends.growthTrend === 'UP'" class="insight-item positive">
            <span class="insight-icon">📈</span>
            <div class="insight-content">
              <h4 class="insight-heading">成长值呈上升趋势</h4>
              <p class="insight-text">你的学习和工作投入正在增加，长期收益将逐步显现。继续保持！</p>
            </div>
          </div>
          
          <div v-if="trends.growthTrend === 'DOWN'" class="insight-item warning">
            <span class="insight-icon">📉</span>
            <div class="insight-content">
              <h4 class="insight-heading">成长值呈下降趋势</h4>
              <p class="insight-text">近期学习和工作投入减少，建议重新关注长期目标。</p>
            </div>
          </div>
          
          <div v-if="trends.wasteTrend === 'UP'" class="insight-item warning">
            <span class="insight-icon">⚠️</span>
            <div class="insight-content">
              <h4 class="insight-heading">浪费率呈上升趋势</h4>
              <p class="insight-text">低价值活动逐渐增多，建议适当控制娱乐时间。</p>
            </div>
          </div>
          
          <div v-if="trends.wasteTrend === 'DOWN'" class="insight-item positive">
            <span class="insight-icon">✨</span>
            <div class="insight-content">
              <h4 class="insight-heading">浪费率持续改善</h4>
              <p class="insight-text">注意力使用效率正在提升，你越来越善于管理自己的时间！</p>
            </div>
          </div>
          
          <div v-if="trends.happinessTrend === 'DOWN' && trends.growthTrend === 'DOWN'" class="insight-item warning">
            <span class="insight-icon">⚖️</span>
            <div class="insight-content">
              <h4 class="insight-heading">平衡需要调整</h4>
              <p class="insight-text">快乐和成长同时下降，建议重新审视当前的生活方式。</p>
            </div>
          </div>
          
          <div v-if="trends.happinessTrend === 'STABLE' && trends.growthTrend === 'STABLE' && trends.wasteTrend === 'STABLE'" class="insight-item positive">
            <span class="insight-icon">⚖️</span>
            <div class="insight-content">
              <h4 class="insight-heading">状态稳定</h4>
              <p class="insight-text">你的注意力分配模式保持稳定，这是一种健康的平衡状态。</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { trendsApi } from '../services/api'

const loading = ref(false)
const selectedRange = ref(14)
const trends = ref({
  avgHappiness: 0,
  avgGrowth: 0,
  avgWasteRate: 0,
  happinessTrend: 'STABLE',
  growthTrend: 'STABLE',
  wasteTrend: 'STABLE',
  dataPoints: []
})

const timeRanges = [
  { label: '近7天', value: 7 },
  { label: '近14天', value: 14 },
  { label: '近30天', value: 30 }
]

const chartWidth = 600
const chartHeight = 250
const paddingTop = 20
const paddingBottom = 20
const paddingLeft = 40
const paddingRight = 20
const gridHeight = (chartHeight - paddingTop - paddingBottom) / 4

const hasData = computed(() => {
  return chartData.value && chartData.value.length >= 3
})

const chartData = computed(() => {
  if (!trends.value.dataPoints) return []
  return trends.value.dataPoints.slice(-7)
})

const happinessLinePath = computed(() => {
  return chartData.value.map((point, index) => 
    `${getX(index)},${getY(point.happinessValue || 0, 100)}`
  ).join(' ')
})

const growthLinePath = computed(() => {
  return chartData.value.map((point, index) => 
    `${getX(index)},${getY(point.growthValue || 0, 100)}`
  ).join(' ')
})

const wasteLinePath = computed(() => {
  return chartData.value.map((point, index) => 
    `${getX(index)},${getY(point.wasteRate || 0, 100)}`
  ).join(' ')
})

const happinessAreaPath = computed(() => {
  if (chartData.value.length < 2) return null
  const points = chartData.value.map((point, index) => 
    `${getX(index)},${getY(point.happinessValue || 0, 100)}`
  )
  const lastIndex = chartData.value.length - 1
  points.unshift(`${getX(0)},${paddingTop + (chartHeight - paddingTop - paddingBottom)}`)
  points.push(`${getX(lastIndex)},${paddingTop + (chartHeight - paddingTop - paddingBottom)}`)
  return points.join(' ')
})

const growthAreaPath = computed(() => {
  if (chartData.value.length < 2) return null
  const points = chartData.value.map((point, index) => 
    `${getX(index)},${getY(point.growthValue || 0, 100)}`
  )
  const lastIndex = chartData.value.length - 1
  points.unshift(`${getX(0)},${paddingTop + (chartHeight - paddingTop - paddingBottom)}`)
  points.push(`${getX(lastIndex)},${paddingTop + (chartHeight - paddingTop - paddingBottom)}`)
  return points.join(' ')
})

const wasteAreaPath = computed(() => {
  if (chartData.value.length < 2) return null
  const points = chartData.value.map((point, index) => 
    `${getX(index)},${getY(point.wasteRate || 0, 100)}`
  )
  const lastIndex = chartData.value.length - 1
  points.unshift(`${getX(0)},${paddingTop + (chartHeight - paddingTop - paddingBottom)}`)
  points.push(`${getX(lastIndex)},${paddingTop + (chartHeight - paddingTop - paddingBottom)}`)
  return points.join(' ')
})

const getX = (index) => {
  const dataLength = chartData.value.length
  if (dataLength <= 1) return paddingLeft
  const usableWidth = chartWidth - paddingLeft - paddingRight
  return paddingLeft + (index / (dataLength - 1)) * usableWidth
}

const getY = (value, maxValue) => {
  const usableHeight = chartHeight - paddingTop - paddingBottom
  return paddingTop + usableHeight - (value / maxValue) * usableHeight
}

const getLabelX = (index) => {
  const dataLength = chartData.value.length
  if (dataLength <= 1) return 50
  const startPercent = (paddingLeft / chartWidth) * 100
  const endPercent = ((chartWidth - paddingRight) / chartWidth) * 100
  return startPercent + (index / (dataLength - 1)) * (endPercent - startPercent)
}

const getTrendArrow = (trend) => {
  switch (trend) {
    case 'UP': return '↑'
    case 'DOWN': return '↓'
    default: return '→'
  }
}

const getTrendText = (trend) => {
  switch (trend) {
    case 'UP': return '上升'
    case 'DOWN': return '下降'
    default: return '稳定'
  }
}

const formatShortDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}/${date.getDate()}`
}

const selectRange = (days) => {
  selectedRange.value = days
  loadTrends()
}

const loadTrends = async () => {
  loading.value = true
  
  try {
    const res = await trendsApi.getTrendsByDays(selectedRange.value)
    if (res.success && res.data) {
      trends.value = res.data
    }
  } catch (error) {
    console.error('加载趋势数据失败:', error)
    generateMockTrends()
  } finally {
    loading.value = false
  }
}

const generateMockTrends = () => {
  const today = new Date()
  const dataPoints = []
  
  for (let i = Math.min(selectedRange.value - 1, 13); i >= 0; i--) {
    const date = new Date(today)
    date.setDate(date.getDate() - i)
    
    const baseHappiness = 45 + Math.sin(i * 0.5) * 15
    const baseGrowth = 35 + Math.cos(i * 0.3) * 10
    const baseWaste = 30 - Math.sin(i * 0.4) * 10
    
    dataPoints.push({
      date: date.toISOString().split('T')[0],
      happinessValue: Math.max(10, Math.min(95, baseHappiness + (Math.random() - 0.5) * 10)),
      growthValue: Math.max(5, Math.min(90, baseGrowth + (Math.random() - 0.5) * 8)),
      wasteRate: Math.max(5, Math.min(80, baseWaste + (Math.random() - 0.5) * 15)),
      usedAttention: 85 + Math.floor(Math.random() * 20),
      totalAttention: 100
    })
  }
  
  trends.value = {
    hasData: true,
    avgHappiness: dataPoints.reduce((sum, p) => sum + p.happinessValue, 0) / dataPoints.length,
    avgGrowth: dataPoints.reduce((sum, p) => sum + p.growthValue, 0) / dataPoints.length,
    avgWasteRate: dataPoints.reduce((sum, p) => sum + p.wasteRate, 0) / dataPoints.length,
    happinessTrend: Math.random() > 0.5 ? 'UP' : 'STABLE',
    growthTrend: Math.random() > 0.5 ? 'STABLE' : 'DOWN',
    wasteTrend: Math.random() > 0.5 ? 'DOWN' : 'STABLE',
    dataPoints: dataPoints
  }
}

onMounted(() => {
  loadTrends()
})
</script>

<style scoped>
.trends-view {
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

.summary-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.summary-card {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.summary-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
}

.summary-icon.avg {
  background: linear-gradient(135deg, rgba(255, 255, 0, 0.15), rgba(255, 136, 0, 0.1));
  border: 1px solid rgba(255, 255, 0, 0.3);
}

.summary-icon.growth {
  background: linear-gradient(135deg, rgba(0, 255, 136, 0.15), rgba(0, 204, 102, 0.1));
  border: 1px solid rgba(0, 255, 136, 0.3);
}

.summary-icon.waste {
  background: linear-gradient(135deg, rgba(255, 68, 68, 0.15), rgba(255, 102, 102, 0.1));
  border: 1px solid rgba(255, 68, 68, 0.3);
}

.summary-content {
  flex: 1;
}

.summary-label {
  font-size: 0.85rem;
  color: var(--text-secondary);
  margin-bottom: 0.25rem;
}

.summary-value {
  font-size: 1.75rem;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 0.25rem;
}

.trend-indicator {
  display: inline-flex;
  align-items: center;
  gap: 0.25rem;
  padding: 0.15rem 0.5rem;
  border-radius: 12px;
  font-size: 0.75rem;
  font-weight: 600;
}

.trend-indicator.UP {
  background: rgba(0, 255, 136, 0.15);
  color: var(--accent-green);
}

.trend-indicator.DOWN {
  background: rgba(255, 68, 68, 0.15);
  color: var(--accent-red);
}

.trend-indicator.STABLE {
  background: rgba(136, 136, 136, 0.15);
  color: var(--text-secondary);
}

.trend-arrow {
  font-size: 1rem;
}

.charts-section {
  display: flex;
  flex-direction: column;
  gap: 2rem;
  margin-bottom: 2rem;
}

.chart-card {
  display: flex;
  flex-direction: column;
}

.chart-title {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin: 0 0 1rem 0;
  font-size: 1.1rem;
}

.chart-icon {
  font-size: 1.3rem;
}

.chart-container {
  position: relative;
  width: 100%;
}

.line-chart {
  width: 100%;
  height: auto;
  min-height: 200px;
}

.grid-line {
  stroke: var(--border-color);
  stroke-width: 1;
  stroke-dasharray: 4, 4;
}

.chart-line {
  filter: drop-shadow(0 0 4px currentColor);
}

.data-point {
  filter: drop-shadow(0 0 3px currentColor);
  transition: r 0.2s ease;
}

.data-point:hover {
  r: 8;
}

.axis-label {
  fill: var(--text-muted);
  font-size: 10px;
}

.chart-labels {
  position: relative;
  width: 100%;
  height: 40px;
  margin-top: 0.5rem;
}

.x-label {
  position: absolute;
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.1rem;
}

.label-date {
  font-size: 0.7rem;
  color: var(--text-muted);
}

.label-value {
  font-size: 0.75rem;
  font-weight: 600;
  color: var(--text-secondary);
}

.insights-card {
  margin-top: 1rem;
}

.insights-title {
  margin: 0 0 1rem 0;
  font-size: 1.1rem;
}

.insights-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.insight-item {
  display: flex;
  gap: 1rem;
  padding: 1rem;
  border-radius: 10px;
  border: 1px solid var(--border-color);
}

.insight-item.positive {
  background: rgba(0, 255, 136, 0.05);
  border-color: rgba(0, 255, 136, 0.2);
}

.insight-item.warning {
  background: rgba(255, 136, 0, 0.05);
  border-color: rgba(255, 136, 0, 0.2);
}

.insight-icon {
  font-size: 1.5rem;
  flex-shrink: 0;
}

.insight-content {
  flex: 1;
}

.insight-heading {
  margin: 0 0 0.35rem 0;
  font-size: 0.95rem;
  color: var(--text-primary);
}

.insight-text {
  margin: 0;
  font-size: 0.85rem;
  color: var(--text-secondary);
  line-height: 1.5;
}

@media (max-width: 900px) {
  .summary-cards {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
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
</style>
