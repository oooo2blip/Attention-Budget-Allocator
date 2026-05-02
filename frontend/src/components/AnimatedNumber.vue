<template>
  <span class="animated-number" :class="{ 'animating': isAnimating }">
    <slot :value="displayValue">
      {{ displayValue }}
    </slot>
  </span>
</template>

<script setup>
import { ref, watch, computed, onUnmounted } from 'vue'

const props = defineProps({
  value: {
    type: Number,
    default: 0
  },
  decimals: {
    type: Number,
    default: 0
  },
  duration: {
    type: Number,
    default: 600
  }
})

const displayValue = ref(props.value)
const isAnimating = ref(false)

let animationFrame = null
let startTime = null
let startValue = 0
let targetValue = 0

const formatValue = (val) => {
  if (props.decimals > 0) {
    return val.toFixed(props.decimals)
  }
  return Math.round(val)
}

const animate = (currentTime) => {
  if (!startTime) {
    startTime = currentTime
    isAnimating.value = true
  }
  
  const elapsed = currentTime - startTime
  const progress = Math.min(elapsed / props.duration, 1)
  
  const easeOutCubic = 1 - Math.pow(1 - progress, 3)
  const currentValue = startValue + (targetValue - startValue) * easeOutCubic
  
  displayValue.value = currentValue
  
  if (progress < 1) {
    animationFrame = requestAnimationFrame(animate)
  } else {
    displayValue.value = targetValue
    isAnimating.value = false
    startTime = null
  }
}

const stopAnimation = () => {
  if (animationFrame) {
    cancelAnimationFrame(animationFrame)
    animationFrame = null
  }
  startTime = null
  isAnimating.value = false
}

watch(() => props.value, (newVal, oldVal) => {
  if (newVal === displayValue.value) return
  
  stopAnimation()
  
  if (oldVal === undefined || oldVal === null) {
    displayValue.value = newVal
    return
  }
  
  if (Math.abs(newVal - oldVal) < 0.01) {
    displayValue.value = newVal
    return
  }
  
  startValue = displayValue.value
  targetValue = newVal
  animationFrame = requestAnimationFrame(animate)
})

onUnmounted(() => {
  stopAnimation()
})
</script>

<style scoped>
.animated-number {
  display: inline-block;
  transition: color 0.2s ease;
}

.animated-number.animating {
  text-shadow: 0 0 10px rgba(0, 255, 255, 0.5);
}
</style>
