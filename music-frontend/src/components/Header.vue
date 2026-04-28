<template>
  <div class="header">
    <div class="header-left">
      <div class="search-wrapper">
        <svg class="search-icon" viewBox="0 0 24 24">
          <path d="M15.5 14h-.79l-.28-.27C15.41 12.59 16 11.11 16 9.5 16 5.91 13.09 3 9.5 3S3 5.91 3 9.5 5.91 16 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z" fill="currentColor"/>
        </svg>
        <input 
          type="text" 
          class="search-input" 
          placeholder="搜索歌曲、歌手、歌单"
          v-model="searchKeyword"
          @keyup.enter="handleSearch"
        >
      </div>
    </div>
    
    <div class="header-right">
      <template v-if="isLoggedIn">
        <div class="user-dropdown" @mouseenter="showDropdown = true" @mouseleave="showDropdown = false">
          <div class="user-info">
            <img :src="userAvatar" class="user-avatar" alt="avatar">
            <span class="user-name">{{ userName }}</span>
            <svg class="dropdown-arrow" viewBox="0 0 24 24">
              <path d="M7 10l5 5 5-5z" fill="currentColor"/>
            </svg>
          </div>
          <div class="dropdown-menu" v-show="showDropdown">
            <div class="dropdown-item" @click="goToProfile">
              <svg class="item-icon" viewBox="0 0 24 24">
                <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z" fill="currentColor"/>
              </svg>
              <span>个人中心</span>
            </div>
            <div class="dropdown-item" @click="goToLiked">
              <svg class="item-icon" viewBox="0 0 24 24">
                <path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z" fill="currentColor"/>
              </svg>
              <span>我喜欢的音乐</span>
            </div>
            <div class="dropdown-divider"></div>
            <div class="dropdown-item logout" @click="handleLogout">
              <svg class="item-icon" viewBox="0 0 24 24">
                <path d="M17 7l-1.41 1.41L18.17 11H8v2h10.17l-2.58 2.58L17 17l5-5zM4 5h8V3H4c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h8v-2H4V5z" fill="currentColor"/>
              </svg>
              <span>退出登录</span>
            </div>
          </div>
        </div>
      </template>
      <template v-else>
        <div class="auth-btn creator-btn" @click="goToLogin">创作者中心</div>
        <div class="auth-btn login-btn" @click="goToLogin">登录</div>
        <div class="auth-btn register-btn" @click="goToRegister">注册</div>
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
const showDropdown = ref(false)

const isLoggedIn = computed(() => !!localStorage.getItem('token'))

const userAvatar = computed(() => {
  if (store.state.currentUser?.avatar) {
    return store.state.currentUser.avatar
  }
  return 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAiIGhlaWdodD0iNDAiIHZpZXdCb3g9IjAgMCA0MCA0MCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPGNpcmNsZSBjeD0iMjAiIGN5PSIyMCIgcj0iMjAiIGZpbGw9IiMzMzMzMzMiLz4KPGNpcmNsZSBjeD0iMjAiIGN5PSIxNSIgcj0iNyIgZmlsbD0iIzY2NjY2NiIvPgo8ZWxsaXBzZSBjeD0iMjAiIGN5PSIzMiIgcng9IjEyIiByeT0iMTAiIGZpbGw9IiM2NjY2NjYiLz4KPC9zdmc+'
})

const userName = computed(() => {
  return store.state.currentUser?.nickname || localStorage.getItem('username') || '用户'
})

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    console.log('搜索:', searchKeyword.value)
  }
}

const goToProfile = () => {
  router.push('/profile')
  showDropdown.value = false
}

const goToLiked = () => {
  router.push('/liked')
  showDropdown.value = false
}

const goToLogin = () => {
  router.push('/login')
}

const goToRegister = () => {
  router.push('/register')
}

const handleLogout = () => {
  store.clearCurrentUser()
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  router.push('/login')
  showDropdown.value = false
}
</script>

<style scoped>
.header {
  height: 54px;
  background: #242424;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 40px;
  position: fixed;
  top: 0;
  left: 200px;
  right: 0;
  z-index: 999;
  border-bottom: 1px solid #000;
}

.header-left {
  display: flex;
  align-items: center;
}

.search-wrapper {
  position: relative;
  width: 250px;
  height: 32px;
}

.search-icon {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  width: 16px;
  height: 16px;
  color: #999;
  z-index: 1;
}

.search-input {
  width: 100%;
  height: 100%;
  padding: 0 20px 0 36px;
  border: none;
  border-radius: 16px;
  background: #f5f5f5;
  font-size: 13px;
  color: #333;
  transition: all 0.2s ease;
}

.search-input::placeholder {
  color: #999;
}

.search-input:focus {
  background: #fff;
  box-shadow: 0 0 0 2px rgba(236, 65, 65, 0.2);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-dropdown {
  position: relative;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 12px;
  border-radius: 4px;
  cursor: pointer;
  transition: background 0.2s ease;
}

.user-info:hover {
  background: rgba(255, 255, 255, 0.1);
}

.user-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid rgba(255, 255, 255, 0.1);
}

.user-name {
  font-size: 13px;
  color: #ccc;
  max-width: 80px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.dropdown-arrow {
  width: 12px;
  height: 12px;
  color: #999;
  transition: transform 0.2s ease;
}

.user-info:hover .dropdown-arrow {
  transform: rotate(180deg);
}

.dropdown-menu {
  position: absolute;
  top: 100%;
  right: 0;
  margin-top: 5px;
  min-width: 160px;
  background: #2b2b2b;
  border-radius: 4px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.4);
  padding: 4px 0;
  z-index: 1000;
}

.dropdown-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  font-size: 13px;
  color: #ccc;
  cursor: pointer;
  transition: all 0.15s ease;
}

.dropdown-item:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.item-icon {
  width: 16px;
  height: 16px;
  flex-shrink: 0;
}

.dropdown-divider {
  height: 1px;
  background: #3a3a3a;
  margin: 4px 0;
}

.dropdown-item.logout {
  color: #999;
}

.auth-btn {
  padding: 6px 16px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s ease;
  border-radius: 4px;
}

.creator-btn {
  color: #ccc;
  border: 1px solid #4c4c4c;
  border-radius: 16px;
  padding: 6px 20px;
}

.creator-btn:hover {
  border-color: #666;
  color: #fff;
}

.login-btn {
  color: #ccc;
}

.login-btn:hover {
  color: #fff;
}

.register-btn {
  background: #ec4141;
  color: #fff;
  border-radius: 16px;
  padding: 6px 20px;
}

.register-btn:hover {
  background: #d93636;
}
</style>
