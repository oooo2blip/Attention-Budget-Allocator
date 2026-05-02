<template>
  <div class="persona-slider">
    <div class="slider-header">
      <span class="slider-label">{{ label }}</span>
      <span class="slider-value">{{ displayValue }}</span>
    </div>
    <div class="slider-container">
      <input
        type="range"
        :value="modelValue"
        :min="min"
        :max="max"
        :step="step"
        @input="handleInput"
        class="range-slider"
      />
      <div class="slider-marks">
        <span class="mark">{{ minLabel }}</span>
        <span class="mark">{{ maxLabel }}</span>
      </div>
    </div>
    <div class="slider-info">
      <span class="info-text" v-if="lowDescription && modelValue < 0.4">
        ⚠️ {{ lowDescription }}
      </span>
      <span class="info-text info-positive" v-else-if="highDescription && modelValue > 0.6">
        ✨ {{ highDescription }}
      </span>
      <span class="info-text info-neutral" v-else>
        {{ neutralDescription || '平衡状态' }}
      </span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  label: {
    type: String,
    required: true
  },
  modelValue: {
    type: Number,
    default: 0.5
  },
  min: {
    type: Number,
    default: 0
  },
  max: {
    type: Number,
    default: 1
  },
  step: {
    type: Number,
    default: 0.05
  },
  minLabel: {
    type: String,
    default: '低'
  },
  maxLabel: {
    type: String,
    default: '高'
  },
  lowDescription: {
    type: String,
    default: ''
  },
  highDescription: {
    type: String,
    default: ''
  },
  neutralDescription: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue'])

const displayValue = computed(() => {
  return Math.round(props.modelValue * 100) + '%'
})

const handleInput = (e) => {
  emit('update:modelValue', parseFloat(e.target.value))
}
</script>

<style scoped>
.persona-slider {
  margin-bottom: 1.5rem;
}

.slider-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
}

.slider-label {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 0.95rem;
}

.slider-value {
  font-weight: 700;
  color: var(--accent-cyan);
  font-size: 1.1rem;
}

.slider-container {
  margin-bottom: 0.5rem;
}

.range-slider {
  width: 100%;
  height: 8px;
  border-radius: 4px;
  background: var(--bg-secondary);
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
  transition: all 0.2s ease;
}

.range-slider::-webkit-slider-thumb:hover {
  transform: scale(1.1);
  box-shadow: 0 3px 12px rgba(0, 255, 255, 0.6);
}

.range-slider::-moz-range-thumb {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: var(--accent-cyan);
  cursor: pointer;
  border: none;
  box-shadow: 0 2px 8px rgba(0, 255, 255, 0.4);
}

.slider-marks {
  display: flex;
  justify-content: space-between;
  font-size: 0.75rem;
  color: var(--text-muted);
  margin-top: 0.25rem;
}

.slider-info {
  padding: 0.75rem 1rem;
  background: var(--bg-secondary);
  border-radius: 8px;
  font-size: 0.85rem;
  color: var(--text-secondary);
}

.info-text {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.info-positive {
  color: var(--accent-green);
}

.info-neutral {
  color: var(--text-secondary);
}
</style>
