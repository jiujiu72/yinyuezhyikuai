<template>
  <div class="admin-layout">
    <aside class="admin-sidebar">
      <div class="sidebar-header">
        <svg class="sidebar-logo" viewBox="0 0 32 32">
          <circle cx="16" cy="16" r="14" fill="#4fc3f7"/>
          <path d="M12 11c0-1.1.9-2 2-2h4c1.1 0 2 .9 2 2v10c0 1.1-.9 2-2 2h-4c-1.1 0-2-.9-2-2V11zm7.5 8c0 .83-.67 1.5-1.5 1.5s-1.5-.67-1.5-1.5.67-1.5 1.5-1.5 1.5.67 1.5 1.5z" fill="#1a1a2e"/>
        </svg>
        <span class="sidebar-title">后台管理</span>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        background-color="#1a1a2e"
        text-color="#b0b0b0"
        active-text-color="#4fc3f7"
        router
      >
        <el-menu-item index="/admin/dashboard">
          <svg class="menu-icon" viewBox="0 0 24 24">
            <path d="M3 13h8V3H3v10zm0 8h8v-6H3v6zm10 0h8V11h-8v10zm0-18v6h8V3h-8z" fill="currentColor"/>
          </svg>
          <span>控制台</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/user">
          <svg class="menu-icon" viewBox="0 0 24 24">
            <path d="M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z" fill="currentColor"/>
          </svg>
          <span>用户管理</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/song">
          <svg class="menu-icon" viewBox="0 0 24 24">
            <path d="M12 3v10.55c-.59-.34-1.27-.55-2-.55-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4V7h4V3h-6z" fill="currentColor"/>
          </svg>
          <span>歌曲管理</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/rank">
          <svg class="menu-icon" viewBox="0 0 24 24">
            <path d="M7.5 21H2V9h5.5v12zm7.25-18h-5.5v18h5.5V3zM22 11h-5.5v10H22V11z" fill="currentColor"/>
          </svg>
          <span>排行榜管理</span>
        </el-menu-item>
      </el-menu>
    </aside>
    
    <div class="admin-main">
      <header class="admin-header">
        <div class="header-left">
          <span class="page-title">{{ pageTitle }}</span>
        </div>
        <div class="header-right">
          <div class="admin-info">
            <el-avatar :size="32" class="admin-avatar">
              {{ adminUsername.charAt(0).toUpperCase() }}
            </el-avatar>
            <span class="admin-name">{{ adminUsername }}</span>
            <el-dropdown @command="handleCommand">
              <span class="dropdown-trigger">
                <svg class="dropdown-icon" viewBox="0 0 24 24">
                  <path d="M7 10l5 5 5-5z" fill="currentColor"/>
                </svg>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="goFront">返回前台</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </header>
      
      <main class="admin-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()

const adminUsername = computed(() => localStorage.getItem('adminUsername') || 'Admin')

const activeMenu = computed(() => {
  return route.path
})

const pageTitle = computed(() => {
  const path = route.path
  if (path === '/admin' || path === '/admin/dashboard') {
    return '控制台'
  } else if (path === '/admin/user') {
    return '用户管理'
  } else if (path === '/admin/song') {
    return '歌曲管理'
  } else if (path === '/admin/rank') {
    return '排行榜管理'
  }
  return '控制台'
})

const handleCommand = async (command) => {
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      localStorage.removeItem('adminToken')
      localStorage.removeItem('adminUsername')
      localStorage.removeItem('adminRole')
      ElMessage.success('已退出登录')
      router.push('/admin/login')
    } catch {
      // 用户取消
    }
  } else if (command === 'goFront') {
    router.push('/')
  }
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background-color: #f5f5f5;
}

.admin-sidebar {
  width: 220px;
  background-color: #1a1a2e;
  display: flex;
  flex-direction: column;
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 100;
}

.sidebar-header {
  height: 60px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  border-bottom: 1px solid rgba(79, 195, 247, 0.1);
}

.sidebar-logo {
  width: 32px;
  height: 32px;
  margin-right: 12px;
}

.sidebar-title {
  font-size: 16px;
  font-weight: 600;
  color: #4fc3f7;
}

.sidebar-menu {
  border-right: none;
  flex: 1;
}

.menu-icon {
  width: 18px;
  height: 18px;
  margin-right: 10px;
}

.admin-main {
  flex: 1;
  margin-left: 220px;
  display: flex;
  flex-direction: column;
}

.admin-header {
  height: 60px;
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  position: fixed;
  top: 0;
  right: 0;
  left: 220px;
  z-index: 99;
}

.header-left {
  display: flex;
  align-items: center;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a2e;
}

.header-right {
  display: flex;
  align-items: center;
}

.admin-info {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
}

.admin-avatar {
  background-color: #1a1a2e;
  color: #4fc3f7;
  font-weight: 600;
}

.admin-name {
  font-size: 14px;
  color: #333;
}

.dropdown-trigger {
  display: flex;
  align-items: center;
}

.dropdown-icon {
  width: 16px;
  height: 16px;
  color: #999;
}

.admin-content {
  flex: 1;
  margin-top: 60px;
  padding: 24px;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

:deep(.el-menu-item) {
  height: 50px;
  line-height: 50px;
}

:deep(.el-menu-item.is-active) {
  background-color: rgba(79, 195, 247, 0.1);
}
</style>
