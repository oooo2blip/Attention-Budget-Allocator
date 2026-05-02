<template>
  <div class="progress-bar-wrapper">
    <div class="progress-bar-header">
      <span class="progress-label">{{ label }}</span>
      <span class="progress-value">{{ displayValue }}</span>
    </div>
    <div :class="['progress-bar', `progress-${color}`]">
      <div 
        class="progress-bar-fill"
        :style="{ width: `${progressPercent}%` }"
      ></div>
      <span class="progress-bar-text">{{ progressText }}</span>
    </div>
    <div v-if="showDetails" class="progress-details">
      <span class="detail-item">
        <span class="detail-icon">📊</span>
        已用: {{ current }} / {{ max }}
      </span>
      <span v-if="remaining !== undefined" class="detail-item">
        <span class="detail-icon">💫</span>
        剩余: {{ remaining }}
      </span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  label: {
    type: String,
    default: '进度'
  },
  current: {
    type: [Number, String],
    default: 0
  },
  max: {
    type: [Number, String],
    default: 100
  },
  remaining: {
    type: [Number, String],
    default: undefined
  },
  color: {
    type: String,
    default: 'cyan',
    validator: (value) => ['cyan', 'green', 'yellow', 'red'].includes(value)
  },
  showDetails: {
    type: Boolean,
    default: true
  }
})

const progressPercent = computed(() => {
  const currentNum = parseFloat(props.current) || 0
  const maxNum = parseFloat(props.max) || 100
  return Math.min((currentNum / maxNum) * 100, 100)
})

const displayValue = computed(() => {
  const currentNum = parseFloat(props.current) || 0
  const maxNum = parseFloat(props.max) || 100
  return `${currentNum.toFixed(1)} / ${maxNum}`
})

const progressText = computed(() => {
  return `${progressPercent.value.toFixed(1)}%`
})
</script>

<style scoped>
.progress-bar-wrapper {
  margin-bottom: 1.5rem;
}

.progress-bar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
}

.progress-label {
  color: var(--text-primary);
  font-weight: 600;
  font-size: 0.95rem;
}

.progress-value {
  color: var(--accent-cyan);
  font-weight: 600;
  font-size: 0.9rem;
}

.progress-bar {
  position: relative;
  width: 100%;
  height: 24px;
  background: var(--bg-secondary);
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid var(--border-color);
}

.progress-bar-fill {
  height: 100%;
  border-radius: 12px;
  transition: width 0.5s ease;
  position: relative;
}

.progress-bar-fill::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 50%;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.25), transparent);
  border-radius: 12px 12px 0 0;
}

.progress-cyan .progress-bar-fill {
  background: linear-gradient(90deg, var(--accent-cyan), var(--accent-blue));
  box-shadow: 0 0 12px rgba(0, 255, 255, 0.5);
}

.progress-green .progress-bar-fill {
  background: linear-gradient(90deg, var(--accent-green), #00cc66);
  box-shadow: 0 0 12px rgba(0, 255, 136, 0.5);
}

.progress-yellow .progress-bar-fill {
  background: linear-gradient(90deg, var(--accent-yellow), var(--accent-orange));
  box-shadow: 0 0 12px rgba(255, 255, 0, 0.5);
}

.progress-red .progress-bar-fill {
  background: linear-gradient(90deg, var(--accent-red), #ff6666);
  box-shadow: 0 0 12px rgba(255, 68, 68, 0.5);
}

.progress-bar-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 0.85rem;
  font-weight: 700;
  color: #ffffff;
  text-shadow: 0 0 4px rgba(0, 0, 0, 0.8), 0 1px 2px rgba(0, 0, 0, 0.5);
  z-index: 1;
}

.progress-details {
  display: flex;
  gap: 1.5rem;
  margin-top: 0.5rem;
  font-size: 0.85rem;
  color: var(--text-secondary);
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 0.35rem;
}

.detail-icon {
  font-size: 0.9rem;
}
</style>
