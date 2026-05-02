import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

api.interceptors.response.use(
  (response) => {
    return response.data
  },
  (error) => {
    console.error('API Error:', error)
    return Promise.reject(error)
  }
)

export const poolApi = {
  getTodayPool: () => api.get('/pool/today'),
  getPoolByDate: (date) => api.get(`/pool/date/${date}`),
  updateTodayPool: (config) => api.put('/pool/today', config),
  updatePoolByDate: (date, config) => api.put(`/pool/date/${date}`, config)
}

export const taskApi = {
  getAllTasks: () => api.get('/tasks'),
  getTasksByType: (type) => api.get(`/tasks/type/${type}`),
  getTaskById: (id) => api.get(`/tasks/${id}`),
  createTask: (task) => api.post('/tasks', task),
  updateTask: (id, task) => api.put(`/tasks/${id}`, task),
  deleteTask: (id) => api.delete(`/tasks/${id}`)
}

export const allocationApi = {
  simulate: (request) => api.post('/allocation/simulate', request),
  save: (request) => api.post('/allocation/save', request)
}

export const historyApi = {
  getAllHistory: () => api.get('/history'),
  getRecentHistory: (days) => api.get(`/history/recent/${days}`),
  getByDate: (date) => api.get(`/history/date/${date}`),
  getByDateRange: (startDate, endDate) => 
    api.get(`/history/range?startDate=${startDate}&endDate=${endDate}`),
  deleteByDate: (date) => api.delete(`/history/date/${date}`)
}

export const trendsApi = {
  getTrends: () => api.get('/trends'),
  getTrendsByDays: (days) => api.get(`/trends/days/${days}`)
}

export const recommendationApi = {
  getRecommendations: () => api.get('/recommendations')
}

export const stateApi = {
  getCurrentState: () => api.get('/states/current'),
  getStateByDate: (date) => api.get(`/states/date/${date}`),
  getStateTrends: (days) => api.get(`/states/trends?days=${days}`),
  getStateTrendAnalysis: (days) => api.get(`/states/trends/analysis?days=${days}`)
}

export const simulationApi = {
  simulateDays: (request) => api.post('/simulation/days', request),
  simulateDaysSimple: (days, useInertia) => 
    api.get(`/simulation/days/${days}?useInertia=${useInertia !== false}`)
}

export const inertiaApi = {
  getInertiaAnalysis: () => api.get('/inertia/analysis')
}

export const advancedRecommendationApi = {
  getAdvancedRecommendations: () => api.get('/recommendations/advanced')
}

export const personaApi = {
  getAllPersonas: () => api.get('/personas'),
  getPersonaById: (id) => api.get(`/personas/${id}`),
  getDefaultPersona: () => api.get('/personas/default'),
  createPersona: (persona) => api.post('/personas', persona),
  updatePersona: (id, persona) => api.put(`/personas/${id}`, persona),
  deletePersona: (id) => api.delete(`/personas/${id}`),
  createPresets: () => api.post('/personas/presets')
}

export const environmentApi = {
  getTodayEnvironment: () => api.get('/environments/today'),
  getEnvironmentByDate: (date) => api.get(`/environments/date/${date}`),
  getEnvironmentsInRange: (startDate, endDate) => 
    api.get(`/environments/range?startDate=${startDate}&endDate=${endDate}`),
  createOrUpdate: (config) => api.post('/environments', config),
  generateWeekly: () => api.post('/environments/generate-weekly')
}

export const comparisonApi = {
  comparePersonas: (request) => api.post('/comparison/compare', request)
}

export default api
