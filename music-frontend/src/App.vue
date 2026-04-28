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
const isAuthPage = computed(() => authPages.includes(route.path))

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

body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
  background-color: #f5f5f5;
  min-height: 100vh;
}

.app-container {
  min-height: 100vh;
  position: relative;
}

.app-main {
  margin-left: 200px;
  margin-top: 60px;
  padding: 20px;
  min-height: calc(100vh - 60px - 53px);
  overflow-y: auto;
}

.app-main.auth-page {
  margin: 0;
  padding: 0;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: #1a1a1a;
}

::-webkit-scrollbar-thumb {
  background: #444;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: #555;
}
</style>
