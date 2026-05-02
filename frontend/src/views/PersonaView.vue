<template>
  <div class="persona-view">
    <div class="page-header">
      <h1 class="page-title">
        <span class="title-icon">👤</span>
        Persona 配置
      </h1>
      <p class="page-subtitle">
        管理和配置人格特质，不同的 Persona 会产生不同的分配结果
      </p>
    </div>

    <div class="action-bar">
      <button class="btn-primary" @click="openCreateModal">
        ➕ 创建新 Persona
      </button>
      <button class="btn-secondary" @click="loadPresets">
        📋 加载预设
      </button>
    </div>

    <div v-if="personas.length === 0" class="empty-state">
      <div class="empty-icon">👤</div>
      <p class="empty-text">暂无 Persona</p>
      <p class="empty-hint">点击上方按钮创建新的 Persona 或加载预设</p>
    </div>

    <div v-else class="persona-grid">
      <PersonaCard
        v-for="persona in personas"
        :key="persona.id"
        :persona="persona"
        :is-selected="selectedPersonaId === persona.id"
        @edit="editPersona(persona)"
        @delete="deletePersona(persona.id)"
        @select="selectPersona(persona)"
      />
    </div>

    <div v-if="showCreateModal" class="modal-overlay" @click.self="showCreateModal = false">
      <div class="modal-content card">
        <div class="modal-header">
          <h2 class="modal-title">
            <span class="title-icon">{{ editingPersona ? '✏️' : '➕' }}</span>
            {{ editingPersona ? '编辑 Persona' : '创建新 Persona' }}
          </h2>
          <button class="close-btn" @click="showCreateModal = false">✕</button>
        </div>

        <div class="form-section">
          <div class="form-group">
            <label class="form-label">Persona 名称</label>
            <input 
              v-model="createForm.name"
              type="text"
              placeholder="例如：学术追求者"
              class="form-input"
            />
          </div>

          <div class="form-divider"></div>

          <PersonaSlider
            v-model="createForm.delayRewardBias"
            label="⏱️ 长期偏好 (Delay Reward Bias)"
            :min="0"
            :max="1"
            :step="0.05"
            minLabel="即时享受"
            maxLabel="延迟满足"
            lowDescription="更倾向于即时快乐，对短期奖励更敏感"
            highDescription="更关注长期收益，愿意为未来目标牺牲眼前快乐"
            neutralDescription="在即时和延迟奖励之间保持平衡"
          />

          <PersonaSlider
            v-model="createForm.stressSensitivity"
            label="😰 压力敏感 (Stress Sensitivity)"
            :min="0"
            :max="1"
            :step="0.05"
            minLabel="抗压能力强"
            maxLabel="压力敏感"
            lowDescription="在高压环境下仍能保持良好状态，倦怠增长较慢"
            highDescription="对压力更敏感，倦怠值会更快累积"
            neutralDescription="对压力的敏感度适中"
          />

          <PersonaSlider
            v-model="createForm.curiosity"
            label="🔍 探索欲 (Curiosity)"
            :min="0"
            :max="1"
            :step="0.05"
            minLabel="偏好稳定"
            maxLabel="探索欲强"
            lowDescription="更喜欢熟悉的模式，对新事物的适应较慢"
            highDescription="好奇心旺盛，学习新知识效率更高，更愿意尝试新事物"
            neutralDescription="在稳定和探索之间保持平衡"
          />

          <PersonaSlider
            v-model="createForm.selfControl"
            label="💪 自控力 (Self Control)"
            :min="0"
            :max="1"
            :step="0.05"
            minLabel="自控力弱"
            maxLabel="自控力强"
            lowDescription="更容易受到即时诱惑影响，难以坚持长期目标"
            highDescription="意志力强，更容易坚持学习和工作，倦怠恢复更快"
            neutralDescription="自控力处于正常水平"
          />

          <div class="form-divider"></div>

          <div class="preview-section">
            <h4 class="preview-title">📊 效果预览</h4>
            <div class="preview-grid">
              <div class="preview-item">
                <span class="preview-label">快乐权重</span>
                <span class="preview-value">{{ calculatedHappinessWeight.toFixed(2) }}x</span>
                <div class="preview-bar">
                  <div class="preview-fill" :style="{ width: Math.min(100, calculatedHappinessWeight * 60) + '%' }"></div>
                </div>
              </div>
              <div class="preview-item">
                <span class="preview-label">成长权重</span>
                <span class="preview-value">{{ calculatedGrowthWeight.toFixed(2) }}x</span>
                <div class="preview-bar">
                  <div class="preview-fill fill-green" :style="{ width: Math.min(100, calculatedGrowthWeight * 60) + '%' }"></div>
                </div>
              </div>
              <div class="preview-item">
                <span class="preview-label">倦怠系数</span>
                <span class="preview-value">{{ calculatedBurnoutMultiplier.toFixed(2) }}x</span>
                <div class="preview-bar">
                  <div class="preview-fill fill-red" :style="{ width: Math.min(100, calculatedBurnoutMultiplier * 50) + '%' }"></div>
                </div>
              </div>
            </div>
            <p class="preview-desc">{{ generatedDescription }}</p>
          </div>
        </div>

        <div class="modal-footer">
          <button class="btn-secondary" @click="showCreateModal = false">取消</button>
          <button class="btn-primary" @click="savePersona" :disabled="isSaving">
            {{ isSaving ? '保存中...' : '💾 保存' }}
          </button>
        </div>
      </div>
    </div>

    <div v-if="showDeleteConfirm" class="modal-overlay" @click.self="showDeleteConfirm = false">
      <div class="modal-content card modal-small">
        <div class="modal-header">
          <h2 class="modal-title">
            <span class="title-icon">⚠️</span>
            确认删除
          </h2>
        </div>
        <p class="delete-message">
          确定要删除 Persona "<strong>{{ personaToDelete?.name }}</strong>" 吗？此操作不可撤销。
        </p>
        <div class="modal-footer">
          <button class="btn-secondary" @click="showDeleteConfirm = false">取消</button>
          <button class="btn-action btn-delete" @click="confirmDelete">🗑️ 删除</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { personaApi } from '../services/api'
import PersonaSlider from '../components/PersonaSlider.vue'
import PersonaCard from '../components/PersonaCard.vue'

const personas = ref([])
const selectedPersonaId = ref(null)
const showCreateModal = ref(false)
const showDeleteConfirm = ref(false)
const isSaving = ref(false)
const editingPersona = ref(null)
const personaToDelete = ref(null)

const createForm = reactive({
  name: '',
  delayRewardBias: 0.5,
  stressSensitivity: 0.5,
  curiosity: 0.5,
  selfControl: 0.5
})

const calculatedHappinessWeight = computed(() => {
  let base = 1.0
  base += (1.0 - createForm.delayRewardBias) * 0.5
  base += (1.0 - createForm.stressSensitivity) * 0.3
  base += createForm.curiosity * 0.2
  return base
})

const calculatedGrowthWeight = computed(() => {
  let base = 1.0
  base += createForm.delayRewardBias * 0.5
  base += createForm.selfControl * 0.4
  base += createForm.curiosity * 0.3
  return base
})

const calculatedBurnoutMultiplier = computed(() => {
  return 1.0 + createForm.stressSensitivity * 1.5
})

const generatedDescription = computed(() => {
  const parts = []
  
  if (createForm.delayRewardBias > 0.7) {
    parts.push('长期导向型')
  } else if (createForm.delayRewardBias < 0.3) {
    parts.push('即时享受型')
  } else {
    parts.push('平衡型')
  }
  
  if (createForm.stressSensitivity > 0.7) {
    parts.push('压力敏感')
  } else if (createForm.stressSensitivity < 0.3) {
    parts.push('抗压能力强')
  }
  
  if (createForm.curiosity > 0.7) {
    parts.push('探索欲强')
  }
  
  if (createForm.selfControl > 0.7) {
    parts.push('自控力强')
  } else if (createForm.selfControl < 0.3) {
    parts.push('需要提升意志力')
  }
  
  return parts.join('，')
})

const loadPersonas = async () => {
  try {
    const res = await personaApi.getAllPersonas()
    if (res.success) {
      personas.value = res.data || []
    }
  } catch (error) {
    console.error('加载 Persona 失败:', error)
  }
}

const loadPresets = async () => {
  try {
    const res = await personaApi.createPresets()
    if (res.success) {
      personas.value = res.data || []
    }
  } catch (error) {
    console.error('加载预设失败:', error)
  }
}

const openCreateModal = () => {
  editingPersona.value = null
  createForm.name = ''
  createForm.delayRewardBias = 0.5
  createForm.stressSensitivity = 0.5
  createForm.curiosity = 0.5
  createForm.selfControl = 0.5
  showCreateModal.value = true
}

const editPersona = (persona) => {
  editingPersona.value = persona
  createForm.name = persona.name
  createForm.delayRewardBias = persona.delayRewardBias
  createForm.stressSensitivity = persona.stressSensitivity
  createForm.curiosity = persona.curiosity
  createForm.selfControl = persona.selfControl
  showCreateModal.value = true
}

const deletePersona = (id) => {
  personaToDelete.value = personas.value.find(p => p.id === id)
  showDeleteConfirm.value = true
}

const confirmDelete = async () => {
  if (!personaToDelete.value) return
  
  try {
    await personaApi.deletePersona(personaToDelete.value.id)
    personas.value = personas.value.filter(p => p.id !== personaToDelete.value.id)
    if (selectedPersonaId.value === personaToDelete.value.id) {
      selectedPersonaId.value = null
    }
  } catch (error) {
    console.error('删除失败:', error)
    alert('删除失败，请重试')
  } finally {
    showDeleteConfirm.value = false
    personaToDelete.value = null
  }
}

const selectPersona = (persona) => {
  if (selectedPersonaId.value === persona.id) {
    selectedPersonaId.value = null
  } else {
    selectedPersonaId.value = persona.id
  }
}

const savePersona = async () => {
  if (!createForm.name.trim()) {
    alert('请输入 Persona 名称')
    return
  }
  
  isSaving.value = true
  
  try {
    let res
    if (editingPersona.value) {
      res = await personaApi.updatePersona(editingPersona.value.id, {
        name: createForm.name,
        delayRewardBias: createForm.delayRewardBias,
        stressSensitivity: createForm.stressSensitivity,
        curiosity: createForm.curiosity,
        selfControl: createForm.selfControl
      })
    } else {
      res = await personaApi.createPersona({
        name: createForm.name,
        delayRewardBias: createForm.delayRewardBias,
        stressSensitivity: createForm.stressSensitivity,
        curiosity: createForm.curiosity,
        selfControl: createForm.selfControl
      })
    }
    
    if (res.success) {
      if (editingPersona.value) {
        const index = personas.value.findIndex(p => p.id === editingPersona.value.id)
        if (index !== -1) {
          personas.value[index] = res.data
        }
      } else {
        personas.value.push(res.data)
      }
      showCreateModal.value = false
    }
  } catch (error) {
    console.error('保存失败:', error)
    alert('保存失败，请重试')
  } finally {
    isSaving.value = false
  }
}

onMounted(() => {
  loadPersonas()
})
</script>

<style scoped>
.persona-view {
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

.action-bar {
  display: flex;
  justify-content: center;
  gap: 1rem;
  margin-bottom: 2rem;
}

.empty-state {
  text-align: center;
  padding: 4rem 1rem;
}

.empty-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
  opacity: 0.5;
}

.empty-text {
  color: var(--text-secondary);
  font-size: 1.2rem;
  margin: 0 0 0.5rem 0;
}

.empty-hint {
  color: var(--text-muted);
  font-size: 0.95rem;
  margin: 0;
}

.persona-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 1.5rem;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 1rem;
  overflow-y: auto;
}

.modal-content {
  width: 100%;
  max-width: 550px;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-small {
  max-width: 400px;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid var(--border-color);
}

.modal-title {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin: 0;
  font-size: 1.2rem;
}

.close-btn {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  color: var(--text-secondary);
  font-size: 1rem;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
}

.close-btn:hover {
  background: var(--accent-red, #ff4444);
  color: white;
  border-color: var(--accent-red, #ff4444);
}

.form-section {
  margin-bottom: 1.5rem;
}

.form-group {
  margin-bottom: 1.25rem;
}

.form-label {
  display: block;
  margin-bottom: 0.5rem;
  font-size: 0.9rem;
  font-weight: 600;
  color: var(--text-primary);
}

.form-input {
  width: 100%;
  padding: 0.75rem 1rem;
  font-size: 1rem;
  border-radius: 8px;
  border: 1px solid var(--border-color);
  background: var(--bg-input);
  color: var(--text-primary);
  transition: border-color 0.2s ease;
}

.form-input:focus {
  outline: none;
  border-color: var(--accent-cyan);
}

.form-divider {
  height: 1px;
  background: var(--border-color);
  margin: 1.5rem 0;
}

.preview-section {
  padding: 1rem;
  background: var(--bg-secondary);
  border-radius: 10px;
  border: 1px solid var(--border-color);
}

.preview-title {
  margin: 0 0 1rem 0;
  font-size: 0.95rem;
  color: var(--text-primary);
}

.preview-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
  margin-bottom: 1rem;
}

.preview-item {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.preview-label {
  font-size: 0.75rem;
  color: var(--text-secondary);
}

.preview-value {
  font-size: 1rem;
  font-weight: 700;
  color: var(--text-primary);
}

.preview-bar {
  height: 6px;
  background: var(--bg-input);
  border-radius: 3px;
  overflow: hidden;
}

.preview-fill {
  height: 100%;
  background: var(--accent-cyan);
  border-radius: 3px;
  transition: width 0.3s ease;
}

.preview-fill.fill-green {
  background: var(--accent-green, #22c55e);
}

.preview-fill.fill-red {
  background: var(--accent-red, #ff4444);
}

.preview-desc {
  margin: 0;
  font-size: 0.85rem;
  color: var(--text-secondary);
  padding: 0.75rem;
  background: var(--bg-card);
  border-radius: 6px;
  border-left: 3px solid var(--accent-cyan);
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid var(--border-color);
}

.delete-message {
  color: var(--text-secondary);
  font-size: 0.95rem;
  line-height: 1.6;
}

.delete-message strong {
  color: var(--text-primary);
}

.btn-action.btn-delete {
  background: var(--accent-red, #ff4444);
  border-color: var(--accent-red, #ff4444);
  color: white;
}

.btn-action.btn-delete:hover {
  opacity: 0.9;
}

@media (max-width: 768px) {
  .persona-grid {
    grid-template-columns: 1fr;
  }
  
  .preview-grid {
    grid-template-columns: 1fr;
  }
  
  .action-bar {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
