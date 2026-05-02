import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import HistoryView from '../views/HistoryView.vue'
import TrendsView from '../views/TrendsView.vue'
import RecommendationsView from '../views/RecommendationsView.vue'
import PersonaView from '../views/PersonaView.vue'
import ComparisonView from '../views/ComparisonView.vue'

const routes = [
  {
    path: '/',
    name: 'home',
    component: HomeView,
    meta: { title: '注意力分配' }
  },
  {
    path: '/history',
    name: 'history',
    component: HistoryView,
    meta: { title: '历史记录' }
  },
  {
    path: '/trends',
    name: 'trends',
    component: TrendsView,
    meta: { title: '趋势分析' }
  },
  {
    path: '/recommendations',
    name: 'recommendations',
    component: RecommendationsView,
    meta: { title: '推荐建议' }
  },
  {
    path: '/personas',
    name: 'personas',
    component: PersonaView,
    meta: { title: 'Persona 配置' }
  },
  {
    path: '/comparison',
    name: 'comparison',
    component: ComparisonView,
    meta: { title: '多人对比' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 注意力预算分配器` : '注意力预算分配器'
  next()
})

export default router
