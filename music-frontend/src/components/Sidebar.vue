<template>
  <div class="sidebar">
    <div class="logo">
      <div class="logo-icon">🎵</div>
      <span class="logo-text">音乐平台</span>
    </div>
    
    <div class="nav-section">
      <div class="nav-title">发现音乐</div>
      <div 
        class="nav-item" 
        :class="{ active: isActive('/') }"
        @click="navigateTo('/')"
      >
        <span class="nav-icon">🏠</span>
        <span class="nav-text">首页</span>
      </div>
      <div 
        class="nav-item" 
        :class="{ active: isActive('/playlist') }"
        @click="navigateTo('/playlist')"
      >
        <span class="nav-icon">📋</span>
        <span class="nav-text">歌单</span>
      </div>
      <div 
        class="nav-item" 
        :class="{ active: isActive('/rank') }"
        @click="navigateTo('/rank')"
      >
        <span class="nav-icon">📊</span>
        <span class="nav-text">排行榜</span>
      </div>
    </div>
    
    <div class="nav-section" v-if="isLoggedIn">
      <div class="nav-title">我的音乐</div>
      <div 
        class="nav-item" 
        :class="{ active: isActive('/profile') }"
        @click="navigateTo('/profile')"
      >
        <span class="nav-icon">👤</span>
        <span class="nav-text">个人中心</span>
      </div>
      <div 
        class="nav-item" 
        :class="{ active: isActive('/liked') }"
        @click="navigateTo('/liked')"
      >
        <span class="nav-icon">❤️</span>
        <span class="nav-text">我喜欢的音乐</span>
      </div>
      <div 
        class="nav-item" 
        :class="{ active: isActive('/history') }"
        @click="navigateTo('/history')"
      >
        <span class="nav-icon">🕐</span>
        <span class="nav-text">播放历史</span>
      </div>
      <div 
        class="nav-item" 
        :class="{ active: isActive('/my-playlists') }"
        @click="navigateTo('/my-playlists')"
      >
        <span class="nav-icon">💾</span>
        <span class="nav-text">我的歌单</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

const isLoggedIn = computed(() => !!localStorage.getItem('token'))

const isActive = (path) => {
  return route.path === path
}

const navigateTo = (path) => {
  if (router.currentRoute.value.path !== path) {
    router.push(path)
  }
}
</script>

<style scoped>
.sidebar {
  width: 200px;
  height: 100vh;
  background-color: #191818;
  color: #9a9a9a;
  display: flex;
  flex-direction: column;
  position: fixed;
  left: 0;
  top: 0;
  z-index: 100;
}

.logo {
  display: flex;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #2a2a2a;
}

.logo-icon {
  font-size: 28px;
  margin-right: 10px;
}

.logo-text {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
}

.nav-section {
  padding: 10px 0;
  border-bottom: 1px solid #2a2a2a;
}

.nav-title {
  padding: 10px 20px;
  font-size: 12px;
  color: #666;
  text-transform: uppercase;
}

.nav-item {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.nav-item:hover {
  background-color: #2a2a2a;
  color: #fff;
}

.nav-item.active {
  background-color: #2a2a2a;
  color: #fff;
  border-left: 3px solid #c20c0c;
}

.nav-icon {
  font-size: 18px;
  margin-right: 12px;
}

.nav-text {
  font-size: 14px;
}
</style>
