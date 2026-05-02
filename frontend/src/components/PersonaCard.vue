<template>
  <div class="persona-card" :class="{ selected: isSelected, 'card-mini': mini }">
    <div v-if="!mini" class="card-header">
      <div class="persona-avatar">
        <span class="avatar-icon">{{ personaIcon }}</span>
      </div>
      <div class="persona-info">
        <h3 class="persona-name">{{ persona.name }}</h3>
        <p class="persona-desc" v-if="persona.description">{{ persona.description }}</p>
      </div>
    </div>
    <div v-else class="mini-header">
      <span class="mini-icon">{{ personaIcon }}</span>
      <span class="mini-name">{{ persona.name }}</span>
    </div>
    
    <div v-if="!mini" class="persona-stats">
      <div class="stat-row">
        <span class="stat-label">⏱️ 长期偏好</span>
        <div class="stat-bar">
          <div class="stat-fill" :style="{ width: persona.delayRewardBias * 100 + '%' }"></div>
        </div>
        <span class="stat-value">{{ Math.round(persona.delayRewardBias * 100) }}%</span>
      </div>
      <div class="stat-row">
        <span class="stat-label">😰 压力敏感</span>
        <div class="stat-bar">
          <div class="stat-fill fill-red" :style="{ width: persona.stressSensitivity * 100 + '%' }"></div>
        </div>
        <span class="stat-value">{{ Math.round(persona.stressSensitivity * 100) }}%</span>
      </div>
      <div class="stat-row">
        <span class="stat-label">🔍 探索欲</span>
        <div class="stat-bar">
          <div class="stat-fill fill-purple" :style="{ width: persona.curiosity * 100 + '%' }"></div>
        </div>
        <span class="stat-value">{{ Math.round(persona.curiosity * 100) }}%</span>
      </div>
      <div class="stat-row">
        <span class="stat-label">💪 自控力</span>
        <div class="stat-bar">
          <div class="stat-fill fill-green" :style="{ width: persona.selfControl * 100 + '%' }"></div>
        </div>
        <span class="stat-value">{{ Math.round(persona.selfControl * 100) }}%</span>
      </div>
    </div>

    <div v-if="!mini" class="persona-effects">
      <div class="effect-item" v-if="persona.happinessWeight">
        <span class="effect-label">快乐权重</span>
        <span class="effect-value" :class="{ 'effect-positive': persona.happinessWeight > 1.2 }">
          ×{{ persona.happinessWeight.toFixed(2) }}
        </span>
      </div>
      <div class="effect-item" v-if="persona.growthWeight">
        <span class="effect-label">成长权重</span>
        <span class="effect-value" :class="{ 'effect-positive': persona.growthWeight > 1.2 }">
          ×{{ persona.growthWeight.toFixed(2) }}
        </span>
      </div>
      <div class="effect-item" v-if="persona.burnoutMultiplier">
        <span class="effect-label">倦怠系数</span>
        <span class="effect-value" :class="{ 'effect-negative': persona.burnoutMultiplier > 1.5 }">
          ×{{ persona.burnoutMultiplier.toFixed(2) }}
        </span>
      </div>
    </div>

    <div v-if="!mini" class="card-actions">
      <button class="btn-action btn-edit" @click="$emit('edit')">
        ✏️ 编辑
      </button>
      <button class="btn-action btn-delete" @click="$emit('delete')">
        🗑️ 删除
      </button>
      <button 
        class="btn-action btn-select" 
        :class="{ selected: isSelected }"
        @click="$emit('select')"
      >
        {{ isSelected ? '✓ 已选择' : '选择' }}
      </button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  persona: {
    type: Object,
    required: true
  },
  isSelected: {
    type: Boolean,
    default: false
  },
  mini: {
    type: Boolean,
    default: false
  }
})

const personaIcon = computed(() => {
  const name = props.persona.name || ''
  const bias = props.persona.delayRewardBias || 0.5
  const stress = props.persona.stressSensitivity || 0.5
  const curiosity = props.persona.curiosity || 0.5
  const control = props.persona.selfControl || 0.5
  
  if (name.includes('学术') || name.includes('学习')) return '🎓'
  if (name.includes('工作')) return '💼'
  if (name.includes('娱乐') || name.includes('享乐')) return '🎮'
  if (name.includes('平衡')) return '⚖️'
  if (name.includes('默认')) return '👤'
  
  if (bias > 0.6 && control > 0.6) return '🎯'
  if (bias < 0.4 && stress > 0.6) return '😌'
  if (curiosity > 0.6) return '🔭'
  
  return '👤'
})
</script>

<style scoped>
.persona-card {
  background: var(--bg-card);
  border: 2px solid var(--border-color);
  border-radius: 12px;
  padding: 1.25rem;
  transition: all 0.3s ease;
}

.persona-card:hover {
  border-color: var(--accent-cyan);
  box-shadow: 0 4px 16px rgba(0, 255, 255, 0.1);
}

.persona-card.selected {
  border-color: var(--accent-cyan);
  box-shadow: 0 0 0 2px rgba(0, 255, 255, 0.3);
}

.card-mini {
  padding: 0.75rem 1rem;
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.mini-header {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  flex: 1;
}

.mini-icon {
  font-size: 1.5rem;
}

.mini-name {
  font-weight: 600;
  color: var(--text-primary);
}

.card-header {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
  margin-bottom: 1rem;
}

.persona-avatar {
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
}

.persona-name {
  margin: 0 0 0.25rem 0;
  font-size: 1.15rem;
  color: var(--text-primary);
}

.persona-desc {
  margin: 0;
  font-size: 0.85rem;
  color: var(--text-secondary);
  line-height: 1.4;
}

.persona-stats {
  margin-bottom: 1rem;
  padding: 0.75rem;
  background: var(--bg-secondary);
  border-radius: 8px;
}

.stat-row {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 0.5rem;
}

.stat-row:last-child {
  margin-bottom: 0;
}

.stat-label {
  width: 80px;
  font-size: 0.8rem;
  color: var(--text-secondary);
  flex-shrink: 0;
}

.stat-bar {
  flex: 1;
  height: 8px;
  background: var(--bg-input);
  border-radius: 4px;
  overflow: hidden;
}

.stat-fill {
  height: 100%;
  background: var(--accent-cyan);
  border-radius: 4px;
  transition: width 0.3s ease;
}

.stat-fill.fill-red {
  background: var(--accent-red, #ff4444);
}

.stat-fill.fill-purple {
  background: var(--accent-purple, #a855f7);
}

.stat-fill.fill-green {
  background: var(--accent-green, #22c55e);
}

.stat-value {
  width: 40px;
  text-align: right;
  font-size: 0.8rem;
  font-weight: 600;
  color: var(--text-primary);
  flex-shrink: 0;
}

.persona-effects {
  display: flex;
  gap: 1rem;
  margin-bottom: 1rem;
  flex-wrap: wrap;
}

.effect-item {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  padding: 0.5rem 0.75rem;
  background: var(--bg-secondary);
  border-radius: 8px;
}

.effect-label {
  font-size: 0.7rem;
  color: var(--text-muted);
}

.effect-value {
  font-size: 0.95rem;
  font-weight: 700;
  color: var(--text-primary);
}

.effect-positive {
  color: var(--accent-green, #22c55e);
}

.effect-negative {
  color: var(--accent-red, #ff4444);
}

.card-actions {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.btn-action {
  padding: 0.5rem 1rem;
  border-radius: 6px;
  font-size: 0.85rem;
  cursor: pointer;
  border: 1px solid var(--border-color);
  background: var(--bg-secondary);
  color: var(--text-secondary);
  transition: all 0.2s ease;
}

.btn-action:hover {
  background: var(--bg-input);
  color: var(--text-primary);
}

.btn-edit:hover {
  border-color: var(--accent-cyan);
  color: var(--accent-cyan);
}

.btn-delete:hover {
  border-color: var(--accent-red, #ff4444);
  color: var(--accent-red, #ff4444);
}

.btn-select {
  margin-left: auto;
}

.btn-select.selected {
  background: var(--accent-cyan);
  border-color: var(--accent-cyan);
  color: white;
}

.btn-select.selected:hover {
  opacity: 0.9;
}
</style>
