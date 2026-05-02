<template>
  <div class="app-container">
    <nav class="nav-bar">
      <div class="logo">
        <span class="logo-icon">⚡</span>
        <span class="logo-text">注意力预算分配器</span>
      </div>
      <div class="nav-links">
        <router-link to="/" class="nav-link" :class="{ active: $route.path === '/' }">
          <span class="nav-icon">📊</span> 分配
        </router-link>
        <router-link to="/personas" class="nav-link" :class="{ active: $route.path === '/personas' }">
          <span class="nav-icon">👤</span> Persona
        </router-link>
        <router-link to="/comparison" class="nav-link" :class="{ active: $route.path === '/comparison' }">
          <span class="nav-icon">🔄</span> 对比
        </router-link>
        <router-link to="/history" class="nav-link" :class="{ active: $route.path === '/history' }">
          <span class="nav-icon">📅</span> 历史
        </router-link>
        <router-link to="/trends" class="nav-link" :class="{ active: $route.path === '/trends' }">
          <span class="nav-icon">📈</span> 趋势
        </router-link>
        <router-link to="/recommendations" class="nav-link" :class="{ active: $route.path === '/recommendations' }">
          <span class="nav-icon">💡</span> 建议
        </router-link>
      </div>
    </nav>
    <main class="main-content">
      <router-view />
    </main>
  </div>
</template>

<script setup>
</script>

<style scoped>
.app-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #0a0a1a 0%, #1a1a3a 50%, #0a0a1a 100%);
}

.nav-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 2rem;
  background: rgba(10, 10, 30, 0.95);
  border-bottom: 1px solid rgba(0, 255, 255, 0.2);
  box-shadow: 0 2px 20px rgba(0, 255, 255, 0.1);
  backdrop-filter: blur(10px);
}

.logo {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.logo-icon {
  font-size: 2rem;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.6; }
}

.logo-text {
  font-size: 1.5rem;
  font-weight: 700;
  background: linear-gradient(90deg, #00ffff, #00aaff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  text-shadow: 0 0 10px rgba(0, 255, 255, 0.3);
}

.nav-links {
  display: flex;
  gap: 0.5rem;
}

.nav-link {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 1.25rem;
  color: #8888aa;
  text-decoration: none;
  border-radius: 8px;
  transition: all 0.3s ease;
  font-weight: 500;
}

.nav-link:hover {
  color: #00ffff;
  background: rgba(0, 255, 255, 0.1);
}

.nav-link.active {
  color: #00ffff;
  background: rgba(0, 255, 255, 0.15);
  box-shadow: 0 0 15px rgba(0, 255, 255, 0.2), inset 0 0 10px rgba(0, 255, 255, 0.05);
}

.nav-icon {
  font-size: 1.1rem;
}

.main-content {
  padding: 2rem;
  max-width: 1400px;
  margin: 0 auto;
}

@media (max-width: 768px) {
  .nav-bar {
    flex-direction: column;
    gap: 1rem;
    padding: 1rem;
  }
  
  .nav-links {
    flex-wrap: wrap;
    justify-content: center;
  }
  
  .nav-link {
    padding: 0.5rem 1rem;
    font-size: 0.9rem;
  }
  
  .main-content {
    padding: 1rem;
  }
}
</style>
