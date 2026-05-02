<template>
  <div class="explanation-panel">
    <div class="panel-header">
      <h3 class="panel-title">
        <span class="title-icon">📖</span>
        结果解释
      </h3>
    </div>

    <div v-if="!explanations" class="empty-state">
      <p class="empty-text">暂无解释数据</p>
    </div>

    <div v-else class="explanation-content">
      <div v-if="explanations.overallSummary && explanations.overallSummary.length > 0" class="summary-section">
        <div class="section-label">
          <span class="label-icon">📊</span>
          总体评估
        </div>
        <div class="summary-cards">
          <div 
            v-for="(summary, index) in explanations.overallSummary" 
            :key="index"
            class="summary-card"
            :class="getSummaryCardClass(summary)"
          >
            <span class="summary-icon">{{ getSummaryIcon(summary) }}</span>
            <span class="summary-text">{{ summary }}</span>
          </div>
        </div>
      </div>

      <div class="metric-tabs">
        <button 
          v-for="tab in tabs" 
          :key="tab.key"
          :class="['tab-btn', { active: activeTab === tab.key }]"
          @click="activeTab = tab.key"
        >
          <span class="tab-icon">{{ tab.icon }}</span>
          <span class="tab-label">{{ tab.label }}</span>
          <span class="tab-value" v-if="getMetricValue(tab.key)">
            {{ formatValue(getMetricValue(tab.key)) }}
          </span>
        </button>
      </div>

      <div v-if="activeExplanation" class="metric-explanation">
        <div class="metric-header">
          <div class="metric-info">
            <span class="metric-icon">{{ getMetricIcon(activeTab) }}</span>
            <div>
              <div class="metric-name">{{ activeExplanation.metricDisplayName }}</div>
              <div class="metric-values">
                <span class="value-label">基准值:</span>
                <span class="value-number">{{ formatValue(activeExplanation.baseValue) }}</span>
                <span class="value-arrow">→</span>
                <span class="value-label">最终值:</span>
                <span class="value-number final">{{ formatValue(activeExplanation.finalValue) }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="summary-text" v-if="activeExplanation.summary">
          {{ activeExplanation.summary }}
        </div>

        <div v-if="activeExplanation.factors && activeExplanation.factors.length > 0" class="factors-section">
          <div class="factors-label">影响因素</div>
          <div class="factors-list">
            <div 
              v-for="(factor, index) in activeExplanation.factors" 
              :key="index"
              class="factor-card"
              :class="getFactorClass(factor.impactDirection)"
            >
              <div class="factor-header">
                <span class="factor-icon">{{ getFactorIcon(factor.impactDirection) }}</span>
                <span class="factor-name">{{ factor.factorName }}</span>
                <span class="factor-type" v-if="factor.factorType">
                  [{{ getFactorTypeName(factor.factorType) }}]
                </span>
              </div>
              <div class="factor-body">
                <p class="factor-desc">{{ factor.description }}</p>
                <div class="factor-meta" v-if="factor.source || factor.impactPercentage">
                  <span class="meta-item" v-if="factor.source">
                    📍 {{ factor.source }}
                  </span>
                  <span 
                    class="meta-item impact" 
                    :class="factor.impactDirection"
                    v-if="factor.impactPercentage != null"
                  >
                    {{ getImpactPrefix(factor.impactDirection) }}{{ factor.impactPercentage }}%
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div v-else class="no-factors">
          <p>暂无影响因素分析</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

const props = defineProps({
  explanations: {
    type: Object,
    default: null
  }
})

const tabs = [
  { key: 'HAPPINESS', label: '快乐值', icon: '😊' },
  { key: 'GROWTH', label: '成长值', icon: '📈' },
  { key: 'BURNOUT', label: '倦怠值', icon: '🔥' }
]

const activeTab = ref('HAPPINESS')

const activeExplanation = computed(() => {
  if (!props.explanations) return null
  const explanationMap = {
    HAPPINESS: props.explanations.happinessExplanation,
    GROWTH: props.explanations.growthExplanation,
    BURNOUT: props.explanations.burnoutExplanation
  }
  return explanationMap[activeTab.value]
})

const getMetricValue = (key) => {
  if (!props.explanations) return null
  const exp = activeExplanation.value
  return exp?.finalValue
}

const getMetricIcon = (key) => {
  const icons = {
    HAPPINESS: '😊',
    GROWTH: '📈',
    BURNOUT: '🔥'
  }
  return icons[key] || '📊'
}

const formatValue = (value) => {
  if (value == null) return '-'
  return value.toFixed(1)
}

const getSummaryCardClass = (summary) => {
  if (summary.includes('优秀') || summary.includes('很好') || summary.includes('很棒')) return 'positive'
  if (summary.includes('一般') || summary.includes('较低') || summary.includes('偏低')) return 'negative'
  return 'neutral'
}

const getSummaryIcon = (summary) => {
  if (summary.includes('✨') || summary.includes('💪') || summary.includes('🎯')) return ''
  if (summary.includes('优秀') || summary.includes('很好')) return '✨'
  if (summary.includes('⚠️') || summary.includes('建议')) return '💡'
  return '📋'
}

const getFactorClass = (direction) => {
  const classes = {
    positive: 'factor-positive',
    negative: 'factor-negative',
    neutral: 'factor-neutral'
  }
  return classes[direction] || 'factor-neutral'
}

const getFactorIcon = (direction) => {
  const icons = {
    positive: '⬆️',
    negative: '⬇️',
    neutral: '➖'
  }
  return icons[direction] || '➖'
}

const getImpactPrefix = (direction) => {
  if (direction === 'positive') return '+'
  if (direction === 'negative') return '-'
  return ''
}

const getFactorTypeName = (type) => {
  const names = {
    PERSONA: '人格特质',
    ENVIRONMENT: '环境因素',
    TASK_TYPE: '任务类型',
    REWARD_TYPE: '奖励类型',
    STATE: '当前状态',
    ALLOCATION: '分配策略',
    INERTIA: '行为惯性',
    DYNAMIC_VALUE: '动态价值'
  }
  return names[type] || type
}
</script>

<style scoped>
.explanation-panel {
  background: var(--bg-card);
  border-radius: 12px;
  padding: 1rem;
}

.panel-header {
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

.empty-state {
  text-align: center;
  padding: 2rem;
  color: var(--text-muted);
}

.empty-text {
  margin: 0;
  font-size: 0.9rem;
}

.summary-section {
  margin-bottom: 1rem;
}

.section-label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.85rem;
  font-weight: 600;
  color: var(--text-secondary);
  margin-bottom: 0.75rem;
}

.label-icon {
  font-size: 1rem;
}

.summary-cards {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.summary-card {
  display: flex;
  align-items: flex-start;
  gap: 0.75rem;
  padding: 0.75rem;
  background: var(--bg-secondary);
  border-radius: 8px;
  border-left: 3px solid var(--border-color);
}

.summary-card.positive {
  border-left-color: var(--accent-green, #22c55e);
  background: rgba(34, 197, 94, 0.1);
}

.summary-card.negative {
  border-left-color: var(--accent-orange, #ff8800);
  background: rgba(255, 136, 0, 0.08);
}

.summary-card.neutral {
  border-left-color: var(--accent-cyan);
}

.summary-icon {
  font-size: 1rem;
  flex-shrink: 0;
}

.summary-text {
  flex: 1;
  font-size: 0.85rem;
  color: var(--text-secondary);
  line-height: 1.5;
}

.metric-tabs {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 1rem;
  padding-bottom: 0.75rem;
  border-bottom: 1px solid var(--border-color);
}

.tab-btn {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.25rem;
  padding: 0.75rem;
  background: var(--bg-secondary);
  border: 2px solid transparent;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.tab-btn:hover {
  border-color: var(--accent-cyan);
}

.tab-btn.active {
  background: rgba(0, 255, 255, 0.1);
  border-color: var(--accent-cyan);
}

.tab-icon {
  font-size: 1.25rem;
}

.tab-label {
  font-size: 0.8rem;
  color: var(--text-secondary);
}

.tab-btn.active .tab-label {
  color: var(--accent-cyan);
  font-weight: 600;
}

.tab-value {
  font-size: 0.9rem;
  font-weight: 700;
  color: var(--text-primary);
}

.metric-explanation {
  padding: 0.5rem;
}

.metric-header {
  margin-bottom: 1rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid var(--border-color);
}

.metric-info {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.metric-icon {
  font-size: 2rem;
}

.metric-name {
  font-size: 1.1rem;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 0.5rem;
}

.metric-values {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.value-label {
  font-size: 0.75rem;
  color: var(--text-muted);
}

.value-number {
  font-size: 0.95rem;
  font-weight: 600;
  color: var(--text-primary);
}

.value-number.final {
  color: var(--accent-cyan);
  font-size: 1.1rem;
}

.value-arrow {
  color: var(--text-muted);
}

.summary-text {
  padding: 0.75rem;
  background: var(--bg-secondary);
  border-radius: 8px;
  font-size: 0.85rem;
  color: var(--text-secondary);
  line-height: 1.6;
  margin-bottom: 1rem;
  border-left: 3px solid var(--accent-cyan);
}

.factors-section {
  margin-top: 1rem;
}

.factors-label {
  font-size: 0.85rem;
  font-weight: 600;
  color: var(--text-secondary);
  margin-bottom: 0.75rem;
}

.factors-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.factor-card {
  padding: 0.75rem;
  background: var(--bg-secondary);
  border-radius: 8px;
  border-left: 3px solid var(--border-color);
}

.factor-card.factor-positive {
  border-left-color: var(--accent-green, #22c55e);
  background: rgba(34, 197, 94, 0.08);
}

.factor-card.factor-negative {
  border-left-color: var(--accent-red, #ff4444);
  background: rgba(255, 68, 68, 0.08);
}

.factor-card.factor-neutral {
  border-left-color: var(--accent-yellow, #ffcc00);
}

.factor-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 0.5rem;
}

.factor-icon {
  font-size: 1rem;
}

.factor-name {
  font-size: 0.9rem;
  font-weight: 600;
  color: var(--text-primary);
}

.factor-type {
  font-size: 0.7rem;
  color: var(--text-muted);
}

.factor-body {
  padding-left: 1.5rem;
}

.factor-desc {
  margin: 0 0 0.5rem 0;
  font-size: 0.8rem;
  color: var(--text-secondary);
  line-height: 1.5;
}

.factor-meta {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.meta-item {
  font-size: 0.7rem;
  color: var(--text-muted);
}

.meta-item.impact {
  font-weight: 600;
}

.meta-item.impact.positive {
  color: var(--accent-green, #22c55e);
}

.meta-item.impact.negative {
  color: var(--accent-red, #ff4444);
}

.meta-item.impact.neutral {
  color: var(--accent-yellow, #ffcc00);
}

.no-factors {
  text-align: center;
  padding: 2rem;
  color: var(--text-muted);
}

.no-factors p {
  margin: 0;
  font-size: 0.85rem;
}

@media (max-width: 600px) {
  .metric-tabs {
    flex-direction: column;
  }
  
  .metric-info {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .metric-values {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
