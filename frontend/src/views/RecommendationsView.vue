<template>
  <div class="recommendations-view">
    <div class="page-header">
      <h1 class="page-title">
        <span class="title-icon">💡</span>
        系统建议
      </h1>
      <p class="page-subtitle">基于你的历史数据和状态，智能优化建议</p>
    </div>

    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
      <p class="loading-text">分析中...</p>
    </div>

    <div v-else class="recommendations-container">
      <div class="summary-card card" v-if="advancedRecommendations?.summary">
        <h3 class="summary-title">📋 建议概览</h3>
        <p class="summary-text">{{ advancedRecommendations.summary }}</p>
        <div class="summary-stats">
          <div class="stat-item warning-stat" v-if="advancedRecommendations.urgentCount > 0">
            <span class="stat-icon">🚨</span>
            <span class="stat-value">{{ advancedRecommendations.urgentCount }}</span>
            <span class="stat-label">紧急</span>
          </div>
          <div class="stat-item info-stat" v-if="advancedRecommendations.warningCount > 0">
            <span class="stat-icon">⚠️</span>
            <span class="stat-value">{{ advancedRecommendations.warningCount }}</span>
            <span class="stat-label">建议</span>
          </div>
          <div class="stat-item success-stat" v-if="advancedRecommendations.infoCount > 0">
            <span class="stat-icon">✅</span>
            <span class="stat-value">{{ advancedRecommendations.infoCount }}</span>
            <span class="stat-label">良好</span>
          </div>
        </div>
      </div>

      <div class="recommendations-section" v-if="hasShortTermRecommendations">
        <h2 class="section-header-title">
          <span class="section-header-icon">🔴</span>
          短期建议
          <span class="section-subtitle">需要立即关注的问题</span>
        </h2>
        <div class="recommendations-list">
          <div class="recommendation-card card" 
               v-for="(rec, index) in shortTermRecommendations" 
               :key="'short-' + index"
               :class="`severity-${rec.severity}`">
            <div class="rec-header">
              <div class="rec-icon-wrapper">
                <span class="rec-icon">{{ rec.icon || '💡' }}</span>
              </div>
              <div class="rec-title-group">
                <div class="rec-category">{{ rec.category }}</div>
                <h3 class="rec-title">{{ rec.title }}</h3>
              </div>
              <div :class="['severity-badge', rec.severity]">
                {{ getSeverityLabel(rec.severity) }}
              </div>
            </div>

            <p class="rec-description">{{ rec.description }}</p>

            <div v-if="rec.currentValue !== undefined && rec.threshold !== undefined" class="rec-metrics">
              <div class="metric-item">
                <span class="metric-label">当前值</span>
                <span :class="['metric-value', rec.currentValue > rec.threshold ? 'warning' : 'normal']">
                  {{ rec.currentValue.toFixed(1) }}
                </span>
              </div>
              <div class="metric-divider">→</div>
              <div class="metric-item">
                <span class="metric-label">建议阈值</span>
                <span class="metric-value target">{{ rec.threshold.toFixed(1) }}</span>
              </div>
            </div>

            <div v-if="rec.suggestions?.length > 0" class="rec-suggestions">
              <h4 class="suggestions-title">📝 具体建议</h4>
              <ul class="suggestions-list">
                <li v-for="(suggestion, sIndex) in rec.suggestions" :key="sIndex">
                  <span class="suggestion-number">{{ sIndex + 1 }}</span>
                  <span class="suggestion-text">{{ suggestion }}</span>
                </li>
              </ul>
            </div>
          </div>
        </div>
      </div>

      <div class="recommendations-section" v-if="hasLongTermRecommendations">
        <h2 class="section-header-title">
          <span class="section-header-icon">🔵</span>
          长期建议
          <span class="section-subtitle">需要持续关注的趋势</span>
        </h2>
        <div class="recommendations-list">
          <div class="recommendation-card card" 
               v-for="(rec, index) in longTermRecommendations" 
               :key="'long-' + index"
               :class="`severity-${rec.severity}`">
            <div class="rec-header">
              <div class="rec-icon-wrapper">
                <span class="rec-icon">{{ rec.icon || '💡' }}</span>
              </div>
              <div class="rec-title-group">
                <div class="rec-category">{{ rec.category }}</div>
                <h3 class="rec-title">{{ rec.title }}</h3>
              </div>
              <div :class="['severity-badge', rec.severity]">
                {{ getSeverityLabel(rec.severity) }}
              </div>
            </div>

            <p class="rec-description">{{ rec.description }}</p>

            <div v-if="rec.currentValue !== undefined && rec.threshold !== undefined" class="rec-metrics">
              <div class="metric-item">
                <span class="metric-label">当前值</span>
                <span :class="['metric-value', rec.currentValue > rec.threshold ? 'warning' : 'normal']">
                  {{ rec.currentValue.toFixed(1) }}
                </span>
              </div>
              <div class="metric-divider">→</div>
              <div class="metric-item">
                <span class="metric-label">建议阈值</span>
                <span class="metric-value target">{{ rec.threshold.toFixed(1) }}</span>
              </div>
            </div>

            <div v-if="rec.suggestions?.length > 0" class="rec-suggestions">
              <h4 class="suggestions-title">📝 具体建议</h4>
              <ul class="suggestions-list">
                <li v-for="(suggestion, sIndex) in rec.suggestions" :key="sIndex">
                  <span class="suggestion-number">{{ sIndex + 1 }}</span>
                  <span class="suggestion-text">{{ suggestion }}</span>
                </li>
              </ul>
            </div>
          </div>
        </div>
      </div>

      <div v-if="!hasShortTermRecommendations && !hasLongTermRecommendations" class="empty-state card">
        <div class="empty-icon">✅</div>
        <h3 class="empty-title">状态良好</h3>
        <p class="empty-text">
          你的注意力分配和状态都处于良好水平！继续保持当前的平衡模式。
        </p>
        <div class="tips-section">
          <h4 class="tips-title">好习惯保持建议</h4>
          <ul class="tips-list">
            <li>
              <span class="tip-icon">📊</span>
              <span class="tip-text">定期查看趋势分析，了解长期变化</span>
            </li>
            <li>
              <span class="tip-icon">⚖️</span>
              <span class="tip-text">继续平衡短期快乐和长期成长</span>
            </li>
            <li>
              <span class="tip-icon">🎯</span>
              <span class="tip-text">设定明确的长期目标并坚持执行</span>
            </li>
          </ul>
        </div>
      </div>
    </div>

    <div class="info-card card">
      <h3 class="info-title">📖 建议系统说明</h3>
      <div class="info-content">
        <div class="info-section">
          <h4 class="info-section-title">分析依据</h4>
          <p class="info-section-text">
            系统基于你最近14天的注意力分配数据和状态进行分析，综合考虑以下维度：
          </p>
          <ul class="info-list">
            <li>
              <span class="info-icon">⚡</span>
              <strong>精力值</strong>：影响所有任务的收益
            </li>
            <li>
              <span class="info-icon">😰</span>
              <strong>倦怠值</strong>：过高会导致快乐和成长衰减
            </li>
            <li>
              <span class="info-icon">🎯</span>
              <strong>专注度</strong>：学习类任务的加成
            </li>
            <li>
              <span class="info-icon">💪</span>
              <strong>自律惯性</strong>：高自律会放大浪费的负面影响
            </li>
            <li>
              <span class="info-icon">📈</span>
              <strong>趋势变化</strong>：各指标的上升或下降趋势
            </li>
          </ul>
        </div>

        <div class="info-section">
          <h4 class="info-section-title">建议类型</h4>
          <div class="type-legend">
            <div class="legend-item">
              <span class="legend-badge short">短期</span>
              <span class="legend-text">需要立即调整的问题（近3天数据）</span>
            </div>
            <div class="legend-item">
              <span class="legend-badge long">长期</span>
              <span class="legend-text">需要持续关注的趋势（近14天数据）</span>
            </div>
          </div>
        </div>

        <div class="info-section">
          <h4 class="info-section-title">优先级说明</h4>
          <div class="priority-legend">
            <div class="legend-item">
              <span class="legend-badge warning">警告</span>
              <span class="legend-text">需要立即关注的问题</span>
            </div>
            <div class="legend-item">
              <span class="legend-badge info">建议</span>
              <span class="legend-text">可以优化改进的方向</span>
            </div>
            <div class="legend-item">
              <span class="legend-badge success">良好</span>
              <span class="legend-text">状态良好，继续保持</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { advancedRecommendationApi } from '../services/api'

const loading = ref(false)
const advancedRecommendations = ref(null)

const shortTermRecommendations = computed(() => {
  return advancedRecommendations.value?.shortTermRecommendations || []
})

const longTermRecommendations = computed(() => {
  return advancedRecommendations.value?.longTermRecommendations || []
})

const hasShortTermRecommendations = computed(() => {
  return shortTermRecommendations.value.length > 0
})

const hasLongTermRecommendations = computed(() => {
  return longTermRecommendations.value.length > 0
})

const getSeverityLabel = (severity) => {
  const labels = {
    'warning': '警告',
    'info': '建议',
    'success': '良好'
  }
  return labels[severity] || '建议'
}

const loadRecommendations = async () => {
  loading.value = true
  
  try {
    const res = await advancedRecommendationApi.getAdvancedRecommendations()
    if (res.success && res.data) {
      advancedRecommendations.value = res.data
    }
  } catch (error) {
    console.error('加载推荐失败:', error)
    generateMockRecommendations()
  } finally {
    loading.value = false
  }
}

const generateMockRecommendations = () => {
  advancedRecommendations.value = {
    summary: '【状态概览】精力：80.0，专注：60.0，倦怠：10.0，自律：30.0。短期建议：1条。长期建议：1条。',
    urgentCount: 0,
    warningCount: 1,
    infoCount: 1,
    shortTermRecommendations: [
      {
        type: 'short_term',
        category: '注意力浪费',
        title: '娱乐占比偏高',
        description: '过去3天平均浪费率为45.0%，建议适当减少低价值活动。',
        severity: 'info',
        suggestions: [
          '设定每天的娱乐时间上限',
          '尝试用更有价值的活动替代部分娱乐',
          '考虑将娱乐作为完成目标后的奖励'
        ],
        currentValue: 45.0,
        threshold: 30,
        icon: '⚠️'
      }
    ],
    longTermRecommendations: [
      {
        type: 'long_term',
        category: '成长趋势',
        title: '长期成长呈下降趋势',
        description: '近两周成长值持续下降，长期发展可能受到影响。',
        severity: 'info',
        suggestions: [
          '重新评估长期目标和优先级',
          '增加学习和工作的时间占比',
          '选择权重更高的任务优先完成'
        ],
        currentValue: 25.0,
        threshold: 30,
        icon: '📉'
      }
    ]
  }
}

onMounted(() => {
  loadRecommendations()
})
</script>

<style scoped>
.recommendations-view {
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
  padding: 3rem 2rem;
}

.empty-icon {
  font-size: 4rem;
  margin-bottom: 1.5rem;
}

.empty-title {
  margin: 0 0 1rem 0;
  font-size: 1.3rem;
  color: var(--accent-green);
}

.empty-text {
  margin: 0 0 2rem 0;
  color: var(--text-secondary);
  line-height: 1.6;
  max-width: 400px;
  margin-left: auto;
  margin-right: auto;
}

.tips-section {
  text-align: left;
  padding: 1.5rem;
  background: rgba(0, 255, 136, 0.05);
  border-radius: 10px;
  border: 1px solid rgba(0, 255, 136, 0.15);
  max-width: 500px;
  margin: 0 auto;
}

.tips-title {
  margin: 0 0 1rem 0;
  font-size: 1rem;
  color: var(--accent-green);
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
  font-size: 0.9rem;
  color: var(--text-secondary);
  line-height: 1.5;
}

.tip-icon {
  font-size: 1.1rem;
  flex-shrink: 0;
}

.recommendations-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.recommendation-card {
  position: relative;
  overflow: hidden;
}

.recommendation-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
}

.recommendation-card.severity-warning::before {
  background: linear-gradient(180deg, var(--accent-red), #ff6666);
}

.recommendation-card.severity-info::before {
  background: linear-gradient(180deg, var(--accent-cyan), var(--accent-blue));
}

.recommendation-card.severity-success::before {
  background: linear-gradient(180deg, var(--accent-green), #00cc66);
}

.rec-header {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
  margin-bottom: 1rem;
  padding-left: 0.5rem;
}

.rec-icon-wrapper {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.severity-warning .rec-icon-wrapper {
  background: rgba(255, 68, 68, 0.15);
  border: 1px solid rgba(255, 68, 68, 0.3);
}

.severity-info .rec-icon-wrapper {
  background: rgba(0, 255, 255, 0.15);
  border: 1px solid rgba(0, 255, 255, 0.3);
}

.severity-success .rec-icon-wrapper {
  background: rgba(0, 255, 136, 0.15);
  border: 1px solid rgba(0, 255, 136, 0.3);
}

.rec-icon {
  font-size: 1.5rem;
}

.rec-title-group {
  flex: 1;
}

.rec-category {
  font-size: 0.75rem;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin-bottom: 0.25rem;
}

.rec-title {
  margin: 0;
  font-size: 1.1rem;
  color: var(--text-primary);
}

.severity-badge {
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.75rem;
  font-weight: 600;
  flex-shrink: 0;
}

.severity-badge.warning {
  background: rgba(255, 68, 68, 0.15);
  color: var(--accent-red);
  border: 1px solid rgba(255, 68, 68, 0.3);
}

.severity-badge.info {
  background: rgba(0, 255, 255, 0.15);
  color: var(--accent-cyan);
  border: 1px solid rgba(0, 255, 255, 0.3);
}

.severity-badge.success {
  background: rgba(0, 255, 136, 0.15);
  color: var(--accent-green);
  border: 1px solid rgba(0, 255, 136, 0.3);
}

.rec-description {
  margin: 0 0 1rem 0;
  padding-left: 0.5rem;
  font-size: 0.95rem;
  color: var(--text-secondary);
  line-height: 1.6;
}

.rec-metrics {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1.5rem;
  padding: 1rem;
  margin-bottom: 1rem;
  background: var(--bg-secondary);
  border-radius: 10px;
}

.metric-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.25rem;
}

.metric-label {
  font-size: 0.75rem;
  color: var(--text-muted);
}

.metric-value {
  font-size: 1.25rem;
  font-weight: 700;
}

.metric-value.warning {
  color: var(--accent-red);
}

.metric-value.normal {
  color: var(--text-primary);
}

.metric-value.target {
  color: var(--accent-green);
}

.metric-divider {
  font-size: 1.25rem;
  color: var(--text-muted);
}

.rec-suggestions {
  margin-bottom: 1rem;
  padding-left: 0.5rem;
}

.suggestions-title {
  margin: 0 0 0.75rem 0;
  font-size: 0.9rem;
  color: var(--text-primary);
}

.suggestions-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.suggestions-list li {
  display: flex;
  align-items: flex-start;
  gap: 0.75rem;
  font-size: 0.9rem;
  color: var(--text-secondary);
  line-height: 1.5;
}

.suggestion-number {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: var(--bg-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.75rem;
  font-weight: 600;
  color: var(--accent-cyan);
  flex-shrink: 0;
}

.rec-footer {
  padding-top: 1rem;
  padding-left: 0.5rem;
  border-top: 1px solid var(--border-color);
  margin-top: 1rem;
}

.rec-tip {
  font-size: 0.75rem;
  color: var(--text-muted);
}

.info-card {
  margin-top: 2rem;
}

.info-title {
  margin: 0 0 1.5rem 0;
  font-size: 1.1rem;
}

.info-content {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.info-section {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.info-section-title {
  margin: 0;
  font-size: 0.95rem;
  color: var(--text-primary);
}

.info-section-text {
  margin: 0;
  font-size: 0.9rem;
  color: var(--text-secondary);
  line-height: 1.5;
}

.info-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.info-list li {
  display: flex;
  align-items: flex-start;
  gap: 0.5rem;
  font-size: 0.85rem;
  color: var(--text-secondary);
}

.info-icon {
  font-size: 0.95rem;
  flex-shrink: 0;
}

.priority-legend {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.85rem;
  color: var(--text-secondary);
}

.legend-badge {
  padding: 0.25rem 0.6rem;
  border-radius: 12px;
  font-size: 0.7rem;
  font-weight: 600;
}

.legend-badge.warning {
  background: rgba(255, 68, 68, 0.15);
  color: var(--accent-red);
}

.legend-badge.info {
  background: rgba(0, 255, 255, 0.15);
  color: var(--accent-cyan);
}

.legend-badge.success {
  background: rgba(0, 255, 136, 0.15);
  color: var(--accent-green);
}

.threshold-table {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 0.75rem;
}

.threshold-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.75rem 1rem;
  background: var(--bg-secondary);
  border-radius: 8px;
}

.threshold-label {
  font-size: 0.85rem;
  color: var(--text-secondary);
}

.threshold-value {
  font-size: 0.85rem;
  font-weight: 600;
  color: var(--accent-cyan);
}

.summary-card {
  margin-bottom: 2rem;
}

.summary-title {
  margin: 0 0 0.75rem 0;
  font-size: 1rem;
}

.summary-text {
  margin: 0 0 1rem 0;
  font-size: 0.95rem;
  color: var(--text-secondary);
  line-height: 1.6;
}

.summary-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 1rem;
  border-radius: 8px;
}

.warning-stat {
  background: rgba(255, 68, 68, 0.1);
  border: 1px solid rgba(255, 68, 68, 0.2);
}

.info-stat {
  background: rgba(0, 255, 255, 0.1);
  border: 1px solid rgba(0, 255, 255, 0.2);
}

.success-stat {
  background: rgba(0, 255, 136, 0.1);
  border: 1px solid rgba(0, 255, 136, 0.2);
}

.stat-icon {
  font-size: 1.2rem;
}

.stat-value {
  font-size: 1.25rem;
  font-weight: 700;
}

.warning-stat .stat-value {
  color: var(--accent-red);
}

.info-stat .stat-value {
  color: var(--accent-cyan);
}

.success-stat .stat-value {
  color: var(--accent-green);
}

.stat-label {
  font-size: 0.85rem;
  color: var(--text-secondary);
}

.recommendations-section {
  margin-bottom: 2rem;
}

.section-header-title {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin: 0 0 1.5rem 0;
  font-size: 1.25rem;
}

.section-header-icon {
  font-size: 1.5rem;
}

.section-subtitle {
  margin-left: auto;
  font-size: 0.85rem;
  font-weight: 400;
  color: var(--text-muted);
}

.type-legend {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
}

.legend-badge.short {
  background: rgba(255, 68, 68, 0.15);
  color: var(--accent-red);
}

.legend-badge.long {
  background: rgba(0, 170, 255, 0.15);
  color: var(--accent-blue);
}

@media (max-width: 600px) {
  .rec-header {
    flex-wrap: wrap;
  }
  
  .severity-badge {
    order: -1;
    width: 100%;
    text-align: center;
  }
  
  .rec-metrics {
    flex-direction: column;
    gap: 0.75rem;
  }
  
  .threshold-table {
    grid-template-columns: 1fr;
  }
}
</style>
