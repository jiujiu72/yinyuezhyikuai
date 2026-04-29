<template>
  <div class="sidebar">
    <div class="sidebar-logo" @click="navigateTo('/')">
      <svg class="logo-icon" viewBox="0 0 32 32">
        <circle cx="16" cy="16" r="14" fill="#ec4141"/>
        <path d="M12 11c0-1.1.9-2 2-2h4c1.1 0 2 .9 2 2v10c0 1.1-.9 2-2 2h-4c-1.1 0-2-.9-2-2V11zm7.5 8c0 .83-.67 1.5-1.5 1.5s-1.5-.67-1.5-1.5.67-1.5 1.5-1.5 1.5.67 1.5 1.5z" fill="#fff"/>
      </svg>
      <span class="logo-text">网易云音乐</span>
    </div>
    
    <div class="sidebar-nav">
      <div class="nav-section">
        <div class="nav-group">
          <div 
            class="nav-item" 
            :class="{ active: isActive('/') }"
            @click="navigateTo('/')"
          >
            <svg class="nav-icon" viewBox="0 0 24 24">
              <path d="M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z" fill="currentColor"/>
            </svg>
            <span class="nav-text">发现音乐</span>
          </div>
        </div>
      </div>
      
      <div class="nav-section" v-if="isLoggedIn">
        <div class="nav-section-title">我的音乐</div>
        <div class="nav-group">
          <div 
            class="nav-item" 
            :class="{ active: isActive('/daily-recommend') }"
            @click="navigateTo('/daily-recommend')"
          >
            <svg class="nav-icon" viewBox="0 0 24 24">
              <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z" fill="currentColor"/>
            </svg>
            <span class="nav-text">每日推荐</span>
          </div>
          <div 
            class="nav-item" 
            :class="{ active: isActive('/profile') }"
            @click="navigateTo('/profile')"
          >
            <svg class="nav-icon" viewBox="0 0 24 24">
              <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z" fill="currentColor"/>
            </svg>
            <span class="nav-text">个人中心</span>
          </div>
          <div 
            class="nav-item" 
            :class="{ active: isActive('/liked') }"
            @click="navigateTo('/liked')"
          >
            <svg class="nav-icon" viewBox="0 0 24 24">
              <path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z" fill="currentColor"/>
            </svg>
            <span class="nav-text">我喜欢的音乐</span>
          </div>
          <div 
            class="nav-item" 
            :class="{ active: isActive('/history') }"
            @click="navigateTo('/history')"
          >
            <svg class="nav-icon" viewBox="0 0 24 24">
              <path d="M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10S22 17.52 22 12 17.52 2 11.99 2zM12 20c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm.5-13H11v6l5.25 3.15.75-1.23-4.5-2.67z" fill="currentColor"/>
            </svg>
            <span class="nav-text">最近播放</span>
          </div>
          <div 
            class="nav-item" 
            :class="{ active: isActive('/my-playlists') }"
            @click="navigateTo('/my-playlists')"
          >
            <svg class="nav-icon" viewBox="0 0 24 24">
              <path d="M3 13h2v-2H3v2zm0 4h2v-2H3v2zm0-8h2V7H3v2zm4 4h14v-2H7v2zm0 4h14v-2H7v2zM7 7v2h14V7H7z" fill="currentColor"/>
            </svg>
            <span class="nav-text">我的歌单</span>
          </div>
        </div>
      </div>
      
      <div class="nav-section">
        <div class="nav-section-title">排行榜单</div>
        <div class="nav-group">
          <div 
            class="nav-item" 
            :class="{ active: isActive('/playlist') }"
            @click="navigateTo('/playlist')"
          >
            <svg class="nav-icon" viewBox="0 0 24 24">
              <path d="M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-1 14H6c-.55 0-1-.45-1-1V6c0-.55.45-1 1-1h12c.55 0 1 .45 1 1v10c0 .55-.45 1-1 1zm-1-7h-4c-.55 0-1-.45-1-1s.45-1 1-1h4c.55 0 1 .45 1 1s-.45 1-1 1zm0 4h-4c-.55 0-1-.45-1-1s.45-1 1-1h4c.55 0 1 .45 1 1s-.45 1-1 1z" fill="currentColor"/>
            </svg>
            <span class="nav-text">歌单广场</span>
          </div>
          <div 
            class="nav-item" 
            :class="{ active: isActive('/rank') }"
            @click="navigateTo('/rank')"
          >
            <svg class="nav-icon" viewBox="0 0 24 24">
              <path d="M7.5 21H2V9h5.5v12zm7.25-18h-5.5v18h5.5V3zM22 11h-5.5v10H22V11z" fill="currentColor"/>
            </svg>
            <span class="nav-text">排行榜</span>
          </div>
        </div>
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
  if (path === '/') {
    return route.path === path
  }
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
  background: #191818;
  position: fixed;
  left: 0;
  top: 0;
  z-index: 1000;
  display: flex;
  flex-direction: column;
}

.sidebar-logo {
  height: 54px;
  padding: 0 20px;
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  border-bottom: 1px solid #2a2a2a;
  background: linear-gradient(180deg, #242424 0%, #1a1a1a 100%);
}

.logo-icon {
  width: 32px;
  height: 32px;
  flex-shrink: 0;
}

.logo-text {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  letter-spacing: 1px;
}

.sidebar-nav {
  flex: 1;
  overflow-y: auto;
  padding: 15px 0;
}

.nav-section {
  margin-bottom: 10px;
}

.nav-section-title {
  height: 30px;
  padding: 0 20px;
  font-size: 12px;
  color: #666;
  display: flex;
  align-items: center;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.nav-group {
  display: flex;
  flex-direction: column;
}

.nav-item {
  height: 40px;
  padding: 0 20px;
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: all 0.15s ease;
  position: relative;
  color: #999;
}

.nav-item:hover {
  background: rgba(255, 255, 255, 0.05);
  color: #ccc;
}

.nav-item.active {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.nav-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
  background: #ec4141;
}

.nav-icon {
  width: 20px;
  height: 20px;
  flex-shrink: 0;
}

.nav-text {
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.sidebar-nav::-webkit-scrollbar {
  width: 4px;
}

.sidebar-nav::-webkit-scrollbar-track {
  background: transparent;
}

.sidebar-nav::-webkit-scrollbar-thumb {
  background: #444;
  border-radius: 2px;
}

.sidebar-nav::-webkit-scrollbar-thumb:hover {
  background: #555;
}
</style>
