<template>
  <div class="header">
    <div class="header-left">
      <div class="search-box">
        <input 
          type="text" 
          class="search-input" 
          placeholder="搜索歌曲、歌手、歌单"
          v-model="searchKeyword"
          @keyup.enter="handleSearch"
        >
        <span class="search-icon" @click="handleSearch">🔍</span>
      </div>
    </div>
    
    <div class="header-right">
      <template v-if="isLoggedIn">
        <div class="user-info" @click="goToProfile">
          <img :src="userAvatar" class="user-avatar" alt="avatar">
          <span class="user-name">{{ userName }}</span>
        </div>
        <div class="logout-btn" @click="handleLogout">退出登录</div>
      </template>
      <template v-else>
        <div class="login-btn" @click="goToLogin">登录</div>
        <div class="register-btn" @click="goToRegister">注册</div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import store from '../store'

const router = useRouter()
const searchKeyword = ref('')

const isLoggedIn = computed(() => !!localStorage.getItem('token'))
const userAvatar = computed(() => {
  if (store.state.currentUser?.avatar) {
    return store.state.currentUser.avatar
  }
  return 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAiIGhlaWdodD0iNDAiIHZpZXdCb3g9IjAgMCA0MCA0MCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPGNpcmNsZSBjeD0iMjAiIGN5PSIyMCIgcj0iMjAiIGZpbGw9IiM2NjY2NjYiLz4KPGNpcmNsZSBjeD0iMjAiIGN5PSIxNSIgcj0iNyIgZmlsbD0iIzk5OTk5OSIvPgo8ZWxsaXBzZSBjeD0iMjAiIGN5PSIzMiIgcng9IjEyIiByeT0iMTAiIGZpbGw9IiM5OTk5OTkiLz4KPC9zdmc+'
})
const userName = computed(() => {
  return store.state.currentUser?.nickname || localStorage.getItem('username') || '用户'
})

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/search', query: { keyword: searchKeyword.value } })
  }
}

const goToProfile = () => {
  router.push('/profile')
}

const goToLogin = () => {
  router.push('/login')
}

const goToRegister = () => {
  router.push('/register')
}

const handleLogout = () => {
  store.clearCurrentUser()
  router.push('/login')
}
</script>

<style scoped>
.header {
  height: 60px;
  background-color: #242424;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 30px;
  position: fixed;
  top: 0;
  left: 200px;
  right: 0;
  z-index: 99;
  border-bottom: 1px solid #000;
}

.header-left {
  display: flex;
  align-items: center;
}

.search-box {
  position: relative;
  width: 280px;
}

.search-input {
  width: 100%;
  height: 32px;
  padding: 0 40px 0 20px;
  border: none;
  border-radius: 16px;
  background-color: #f5f5f5;
  font-size: 14px;
  outline: none;
  transition: all 0.2s ease;
}

.search-input:focus {
  background-color: #fff;
}

.search-icon {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  cursor: pointer;
  color: #999;
  font-size: 14px;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 4px;
  transition: background-color 0.2s ease;
}

.user-info:hover {
  background-color: #333;
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  margin-right: 10px;
}

.user-name {
  color: #ccc;
  font-size: 14px;
}

.logout-btn {
  margin-left: 20px;
  padding: 6px 16px;
  background-color: transparent;
  border: 1px solid #666;
  border-radius: 4px;
  color: #ccc;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.logout-btn:hover {
  border-color: #999;
  color: #fff;
}

.login-btn,
.register-btn {
  padding: 6px 20px;
  border-radius: 4px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.login-btn {
  background-color: transparent;
  border: 1px solid #666;
  color: #ccc;
  margin-right: 10px;
}

.login-btn:hover {
  border-color: #999;
  color: #fff;
}

.register-btn {
  background-color: #c20c0c;
  border: 1px solid #c20c0c;
  color: #fff;
}

.register-btn:hover {
  background-color: #a30a0a;
}
</style>
