<template>
  <div class="app-container">
    <Sidebar v-if="!isAuthPage" />
    <Header v-if="!isAuthPage" />
    
    <main class="app-main" :class="{ 'auth-page': isAuthPage }">
      <router-view />
    </main>
    
    <Player v-if="!isAuthPage" />
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import Sidebar from './components/Sidebar.vue'
import Header from './components/Header.vue'
import Player from './components/Player.vue'
import store from './store'
import { getUserInfo } from './api/user'

const route = useRoute()

const authPages = ['/login', '/register']
const adminPages = ['/admin/login', '/admin', '/admin/dashboard', '/admin/user', '/admin/song', '/admin/rank']
const isAuthPage = computed(() => {
  return authPages.includes(route.path) || 
         adminPages.some(page => route.path.startsWith(page))
})

const loadUserInfo = async () => {
  if (localStorage.getItem('token')) {
    try {
      const res = await getUserInfo()
      store.setCurrentUser(res.data)
    } catch (error) {
      console.error('加载用户信息失败:', error)
    }
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  height: 100%;
}

body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
  background-color: #f5f5f5;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #333;
  font-size: 14px;
}

a {
  color: inherit;
  text-decoration: none;
}

button {
  border: none;
  outline: none;
  cursor: pointer;
  background: none;
  font-family: inherit;
}

input, textarea, select {
  font-family: inherit;
  outline: none;
}

.app-container {
  min-height: 100vh;
  position: relative;
}

.app-main {
  margin-left: 200px;
  margin-top: 54px;
  padding: 20px;
  min-height: calc(100vh - 54px - 70px);
  overflow-y: auto;
  background-color: #f5f5f5;
}

.app-main.auth-page {
  margin: 0;
  padding: 0;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
}

::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: #f0f0f0;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

::-webkit-scrollbar-corner {
  background: transparent;
}
</style>
