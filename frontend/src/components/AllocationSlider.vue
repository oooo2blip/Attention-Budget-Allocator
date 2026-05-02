<template>
  <div class="allocation-slider">
    <div class="slider-header">
      <div class="value-display" :class="{ 'has-value: displayValue > 0 }">
      <span class="value-number">{{ displayValue }}</span>
      <span class="value-unit">点</span>
    </div>
    </div>
    <div class="slider-wrapper" ref="sliderWrapper">
      <div class="slider-track">
        <div class="slider-fill" :style="{ width: fillPercentage + '%' }"></div>
        <input
          type="range"
          ref="sliderInput"
          :value="localValue"
          :min="min"
          :max="max"
          :step="step"
          @input="onInput"
          @change="onChange"
          @mousedown="onStartDrag"
          @touchstart="onStartDrag"
        />
        <div 
          class="slider-thumb" :style="{ left: fillPercentage + '%' }">
          <span class="thumb-value" :class="{ 'dragging: isDragging }">{{ displayValue }}</span>
        </div>
      </div>
    </div>
    <div class="slider-controls">
      <button class="control-btn" @click="adjustValue(-1)" :disabled="localValue <= min">
        −
      </button>
      <input
        type="number"
        class="number-input"
        :value="localValue"
        @input="onNumberInput"
        @change="onChange"
        :min="min"
        :max="max"
      />
      <button class="control-btn" @click="adjustValue(1)" :disabled="localValue >= max">
        +
      </button>
      <button 
        class="reset-btn" 
        @click="$emit('use-default')"
        v-if="showDefault"
        :disabled="localValue === defaultValue"
      >
        重置
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, nextTick } from 'vue'

const props = defineProps({
  modelValue: {
    type: Number,
    default: 0
  },
  min: {
    type: Number,
    default: 0
  },
  max: {
    type: Number,
    default: 100
  },
  step: {
    type: Number,
    default: 1
  },
  showDefault: {
    type: Boolean,
    default: false
  },
  defaultValue: {
    type: Number,
    default: 0
  }
})

const emit = defineEmits(['update:modelValue', 'change', 'drag-start', 'drag-end'])

const localValue = ref(props.modelValue)
const displayValue = ref(props.modelValue)
const isDragging = ref(false)

const sliderInput = ref(null)
const sliderWrapper = ref(null)

const fillPercentage = computed(() => {
  const clamped = Math.max(props.min, Math.min(props.max, localValue.value))
  return ((clamped - props.min) / (props.max - props.min)) * 100
})

watch(() => props.modelValue, (newVal) => {
  const clamped = Math.max(props.min, Math.min(props.max, newVal))
  localValue.value = clamped
  if (!isDragging.value) {
    displayValue.value = clamped
  }
})

let animationFrame = null
const smoothUpdateDisplay = (target) => {
  if (animationFrame) {
    cancelAnimationFrame(animationFrame)
  }
  
  const start = displayValue.value
  const diff = target - start
  const duration = 200
  const startTime = performance.now()
  
  const animate = (currentTime) => {
    const elapsed = currentTime - startTime
    const progress = Math.min(elapsed / duration, 1)
    const eased = 1 - Math.pow(1 - progress, 3)
    
    displayValue.value = Math.round(start + diff * eased)
    
    if (progress < 1) {
      animationFrame = requestAnimationFrame(animate)
    }
  }
  
  animationFrame = requestAnimationFrame(animate)
}

const onInput = (e) => {
  const value = parseInt(e.target.value) || 0
  const clamped = Math.max(props.min, Math.min(props.max, value))
  localValue.value = clamped
  displayValue.value = clamped
  emit('update:modelValue', clamped)
}

const onNumberInput = (e) => {
  const value = parseInt(e.target.value) || 0
  const clamped = Math.max(props.min, Math.min(props.max, value))
  localValue.value = clamped
  displayValue.value = clamped
  emit('update:modelValue', clamped)
}

const onChange = () => {
  emit('change', localValue.value)
}

const onStartDrag = () => {
  isDragging.value = true
  emit('drag-start')
}

const adjustValue = (delta) => {
  const newValue = Math.max(props.min, Math.min(props.max, localValue.value + delta * props.step))
  localValue.value = newValue
  smoothUpdateDisplay(newValue)
  emit('update:modelValue', newValue)
  emit('change', newValue)
}

const endDrag = () => {
  if (isDragging.value) {
    isDragging.value = false
    emit('drag-end')
    emit('change', localValue.value)
  }
}

if (typeof window !== 'undefined') {
  window.addEventListener('mouseup', endDrag)
  window.addEventListener('touchend', endDrag)
}
</script>

<style scoped>
.allocation-slider {
  width: 100%;
}

.slider-header {
  display: flex;
  justify-content: center;
  margin-bottom: 0.75rem;
}

.value-display {
  display: flex;
  align-items: baseline;
  gap: 0.25rem;
  background: var(--bg-secondary);
  padding: 0.5rem 1rem;
  border-radius: 8px;
  border: 1px solid var(--border-color);
  transition: all 0.3s ease;
}

.value-display.has-value {
  background: rgba(0, 255, 255, 0.08);
  border-color: rgba(0, 255, 255, 0.3);
}

.value-number {
  font-size: 1.5rem;
  font-weight: 700;
  color: var(--accent-cyan);
  min-width: 2rem;
  text-align: center;
}

.value-unit {
  font-size: 0.85rem;
  color: var(--text-muted);
}

.slider-wrapper {
  position: relative;
  padding: 1rem 0;
}

.slider-track {
  position: relative;
  height: 8px;
  background: var(--bg-secondary);
  border-radius: 4px;
  cursor: pointer;
}

.slider-fill {
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
  background: linear-gradient(90deg, var(--accent-cyan), var(--accent-blue));
  border-radius: 4px;
  transition: width 0.05s linear;
  pointer-events: none;
}

.slider-track input[type="range"] {
  position: absolute;
  top: 50%;
  left: 0;
  right: 0;
  transform: translateY(-50%);
  width: 100%;
  height: 24px;
  margin: 0;
  padding: 0;
  -webkit-appearance: none;
  appearance: none;
  background: transparent;
  cursor: pointer;
  opacity: 0;
  z-index: 10;
}

.slider-track input[type="range"]::-webkit-slider-thumb {
  -webkit-appearance: none;
  width: 24px;
  height: 24px;
}

.slider-thumb {
  position: absolute;
  top: 50%;
  transform: translate(-50%, -50%);
  pointer-events: none;
  z-index: 5;
}

.thumb-value {
  background: var(--bg-card);
  border: 2px solid var(--accent-cyan);
  color: var(--accent-cyan);
  font-size: 0.75rem;
  font-weight: 600;
  padding: 0.25rem 0.5rem;
  border-radius: 12px;
  white-space: nowrap;
  box-shadow: 0 0 10px rgba(0, 255, 255, 0.3);
  transition: all 0.2s ease;
}

.thumb-value.dragging {
  background: var(--accent-cyan);
  color: var(--bg-primary);
  transform: scale(1.15);
  box-shadow: 0 0 20px rgba(0, 255, 255, 0.5);
}

.slider-controls {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  margin-top: 0.5rem;
}

.control-btn {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  font-size: 1.25rem;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  color: var(--text-primary);
  transition: all 0.2s ease;
  padding: 0;
  cursor: pointer;
}

.control-btn:hover:not(:disabled) {
  background: var(--accent-cyan);
  color: var(--bg-primary);
  border-color: var(--accent-cyan);
}

.control-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.number-input {
  width: 60px;
  height: 32px;
  text-align: center;
  font-size: 1rem;
  font-weight: 600;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  color: var(--text-primary);
  transition: all 0.2s ease;
}

.number-input:focus {
  outline: none;
  border-color: var(--accent-cyan);
  box-shadow: 0 0 10px rgba(0, 255, 255, 0.2);
}

.number-input::-webkit-inner-spin-button,
.number-input::-webkit-outer-spin-button {
  -webkit-appearance: none;
  margin: 0;
}

.reset-btn {
  margin-left: 0.5rem;
  padding: 0.35rem 0.75rem;
  font-size: 0.75rem;
  background: linear-gradient(135deg, rgba(0, 255, 255, 0.15), rgba(0, 170, 255, 0.1));
  border: 1px solid rgba(0, 255, 255, 0.3);
  border-radius: 6px;
  color: var(--accent-cyan);
  transition: all 0.2s ease;
  cursor: pointer;
}

.reset-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, var(--accent-cyan), var(--accent-blue));
  color: var(--bg-primary);
  box-shadow: 0 0 10px rgba(0, 255, 255, 0.4);
}

.reset-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  background: var(--bg-secondary);
  border-color: var(--border-color);
  color: var(--text-muted);
}

.slider-wrapper:hover .slider-fill {
  box-shadow: 0 0 10px rgba(0, 255, 255, 0.3);
}
</style>
