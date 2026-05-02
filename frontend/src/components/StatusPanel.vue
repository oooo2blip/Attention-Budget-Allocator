<template>
  <div class="status-panel">
    <div class="section-header">
      <h2 class="section-title">
        <span class="section-icon">🧠</span>
        状态概览
      </h2>
    </div>

    <div v-if="!state" class="loading-state">
      <div class="loading-text">加载中...</div>
    </div>

    <div v-else class="status-grid">
      <div class="status-item">
        <div class="status-header">
          <span class="status-icon">⚡</span>
          <span class="status-label">精力值</span>
          <span class="status-badge" :class="getEnergyBadgeClass()">
            {{ getEnergyStatusText() }}
          </span>
        </div>
        <ProgressBar
          :label="''"
          :current="state.energy"
          :max="100"
          :color="getEnergyColor()"
          :show-details="false"
        />
        <div class="status-meta">
          <span class="meta-label">收益系数</span>
          <span class="meta-value" :class="{ negative: state.energyMultiplier < 1 }">
            ×{{ state.energyMultiplier.toFixed(2) }}
          </span>
        </div>
      </div>

      <div class="status-item">
        <div class="status-header">
          <span class="status-icon">🎯</span>
          <span class="status-label">专注度</span>
          <span class="status-badge" :class="getFocusBadgeClass()">
            {{ getFocusStatusText() }}
          </span>
        </div>
        <ProgressBar
          :label="''"
          :current="state.focus"
          :max="100"
          :color="getFocusColor()"
          :show-details="false"
        />
        <div class="status-meta">
          <span class="meta-label">学习加成</span>
          <span class="meta-value" :class="{ positive: state.focusMultiplier > 1 }">
            ×{{ state.focusMultiplier.toFixed(2) }}
          </span>
        </div>
      </div>

      <div class="status-item">
        <div class="status-header">
          <span class="status-icon">😰</span>
          <span class="status-label">倦怠值</span>
          <span class="status-badge" :class="getBurnoutBadgeClass()">
            {{ getBurnoutStatusText() }}
          </span>
        </div>
        <ProgressBar
          :label="''"
          :current="state.burnout"
          :max="100"
          :color="getBurnoutColor()"
          :show-details="false"
        />
        <div class="status-meta">
          <span class="meta-label">衰减系数</span>
          <span class="meta-value" :class="{ negative: state.burnoutMultiplier < 1 }">
            ×{{ state.burnoutMultiplier.toFixed(2) }}
          </span>
        </div>
      </div>

      <div class="status-item">
        <div class="status-header">
          <span class="status-icon">💪</span>
          <span class="status-label">自律惯性</span>
          <span class="status-badge" :class="getDisciplineBadgeClass()">
            {{ getDisciplineStatusText() }}
          </span>
        </div>
        <ProgressBar
          :label="''"
          :current="state.discipline"
          :max="100"
          :color="getDisciplineColor()"
          :show-details="false"
        />
        <div class="status-meta">
          <span class="meta-label">浪费惩罚</span>
          <span class="meta-value" :class="{ negative: state.disciplinePenaltyMultiplier > 1 }">
            ×{{ state.disciplinePenaltyMultiplier.toFixed(2) }}
          </span>
        </div>
      </div>
    </div>

    <div v-if="state?.isOverloaded" class="overload-warning">
      <div class="overload-icon">🚨</div>
      <div class="overload-text">
        <strong>系统检测到过载状态</strong>
        <p>建议立即调整分配策略，增加休息时间</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import ProgressBar from './ProgressBar.vue'

const props = defineProps({
  state: {
    type: Object,
    default: null
  }
})

const getEnergyColor = computed(() => {
  if (!props.state) return 'cyan'
  if (props.state.energy >= 80) return 'green'
  if (props.state.energy >= 60) return 'cyan'
  if (props.state.energy >= 40) return 'yellow'
  return 'red'
})

const getFocusColor = computed(() => {
  if (!props.state) return 'cyan'
  if (props.state.focus >= 80) return 'green'
  if (props.state.focus >= 60) return 'cyan'
  if (props.state.focus >= 40) return 'yellow'
  return 'red'
})

const getBurnoutColor = computed(() => {
  if (!props.state) return 'cyan'
  if (props.state.burnout >= 80) return 'red'
  if (props.state.burnout >= 60) return 'orange'
  if (props.state.burnout >= 40) return 'yellow'
  return 'green'
})

const getDisciplineColor = computed(() => {
  if (!props.state) return 'cyan'
  if (props.state.discipline >= 80) return 'green'
  if (props.state.discipline >= 60) return 'cyan'
  if (props.state.discipline >= 40) return 'yellow'
  return 'red'
})

const getEnergyStatusText = () => {
  if (!props.state) return ''
  if (props.state.energy >= 80) return '充沛'
  if (props.state.energy >= 60) return '良好'
  if (props.state.energy >= 40) return '一般'
  if (props.state.energy >= 20) return '偏低'
  return '危险'
}

const getFocusStatusText = () => {
  if (!props.state) return ''
  if (props.state.focus >= 80) return '高度集中'
  if (props.state.focus >= 60) return '良好'
  if (props.state.focus >= 40) return '一般'
  if (props.state.focus >= 20) return '分散'
  return '难以集中'
}

const getBurnoutStatusText = () => {
  if (!props.state) return ''
  if (props.state.burnout >= 80) return '严重'
  if (props.state.burnout >= 60) return '偏高'
  if (props.state.burnout >= 40) return '一般'
  if (props.state.burnout >= 20) return '较低'
  return '状态极佳'
}

const getDisciplineStatusText = () => {
  if (!props.state) return ''
  if (props.state.discipline >= 80) return '极强'
  if (props.state.discipline >= 60) return '较强'
  if (props.state.discipline >= 40) return '一般'
  if (props.state.discipline >= 20) return '较弱'
  return '很弱'
}

const getEnergyBadgeClass = () => {
  if (!props.state) return ''
  if (props.state.energy >= 60) return 'badge-success'
  if (props.state.energy >= 40) return 'badge-warning'
  return 'badge-danger'
}

const getFocusBadgeClass = () => {
  if (!props.state) return ''
  if (props.state.focus >= 60) return 'badge-success'
  if (props.state.focus >= 40) return 'badge-warning'
  return 'badge-danger'
}

const getBurnoutBadgeClass = () => {
  if (!props.state) return ''
  if (props.state.burnout >= 60) return 'badge-danger'
  if (props.state.burnout >= 40) return 'badge-warning'
  return 'badge-success'
}

const getDisciplineBadgeClass = () => {
  if (!props.state) return ''
  if (props.state.discipline >= 60) return 'badge-success'
  if (props.state.discipline >= 40) return 'badge-warning'
  return 'badge-danger'
}
</script>

<style scoped>
.status-panel {
  padding: 0;
}

.status-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
}

.status-item {
  background: var(--bg-secondary);
  border-radius: 10px;
  padding: 1rem;
  border: 1px solid var(--border-color);
}

.status-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 0.75rem;
}

.status-icon {
  font-size: 1.2rem;
}

.status-label {
  font-weight: 600;
  color: var(--text-primary);
}

.status-badge {
  margin-left: auto;
  padding: 0.25rem 0.5rem;
  border-radius: 4px;
  font-size: 0.75rem;
  font-weight: 600;
}

.badge-success {
  background: rgba(46, 204, 113, 0.2);
  color: #2ecc71;
}

.badge-warning {
  background: rgba(241, 196, 15, 0.2);
  color: #f1c40f;
}

.badge-danger {
  background: rgba(255, 68, 68, 0.2);
  color: var(--accent-red);
}

.status-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 0.5rem;
  font-size: 0.85rem;
}

.meta-label {
  color: var(--text-secondary);
}

.meta-value {
  font-weight: 600;
  color: var(--text-primary);
}

.meta-value.positive {
  color: var(--accent-green);
}

.meta-value.negative {
  color: var(--accent-red);
}

.loading-state {
  text-align: center;
  padding: 2rem;
  color: var(--text-muted);
}

.overload-warning {
  display: flex;
  align-items: flex-start;
  gap: 0.75rem;
  margin-top: 1rem;
  padding: 1rem;
  background: rgba(255, 68, 68, 0.1);
  border-radius: 10px;
  border: 1px solid rgba(255, 68, 68, 0.3);
}

.overload-icon {
  font-size: 1.5rem;
}

.overload-text {
  flex: 1;
}

.overload-text strong {
  color: var(--accent-red);
  display: block;
  margin-bottom: 0.25rem;
}

.overload-text p {
  margin: 0;
  font-size: 0.85rem;
  color: var(--text-secondary);
}

@media (max-width: 600px) {
  .status-grid {
    grid-template-columns: 1fr;
  }
}
</style>
