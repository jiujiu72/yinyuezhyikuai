<template>
  <div class="home-container">
    <div class="home-card">
      <div class="welcome-section">
        <h2 class="welcome-title">🎵 欢迎来到音乐系统</h2>
        <p class="welcome-subtitle">登录成功！这是您的个人中心</p>
      </div>
      
      <div class="user-info-card">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>👤 用户信息</span>
              <el-button type="danger" size="small" @click="handleLogout">
                退出登录
              </el-button>
            </div>
          </template>
          <div class="user-info">
            <div class="info-item">
              <span class="info-label">用户名：</span>
              <span class="info-value">{{ username }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">登录状态：</span>
              <el-tag type="success">已登录</el-tag>
            </div>
          </div>
        </el-card>
      </div>

      <div class="feature-section">
        <h3 class="section-title">🚀 系统功能（可扩展）</h3>
        <div class="feature-grid">
          <div class="feature-item">
            <div class="feature-icon">🎧</div>
            <div class="feature-name">音乐播放</div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">📋</div>
            <div class="feature-name">播放列表</div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">❤️</div>
            <div class="feature-name">我的收藏</div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">⚙️</div>
            <div class="feature-name">个人设置</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const username = ref('')

onMounted(() => {
  const savedUsername = localStorage.getItem('username')
  if (savedUsername) {
    username.value = savedUsername
  }
})

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    ElMessage.success('已退出登录')
    router.push('/login')
  }).catch(() => {})
}
</script>

<style scoped>
.home-container {
  display: flex;
  justify-content: center;
  align-items: flex-start;
  padding: 20px;
  width: 100%;
  max-width: 900px;
}

.home-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  padding: 40px;
  width: 100%;
}

.welcome-section {
  text-align: center;
  margin-bottom: 40px;
}

.welcome-title {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 10px;
}

.welcome-subtitle {
  font-size: 16px;
  color: #909399;
}

.user-info-card {
  margin-bottom: 40px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  font-size: 16px;
}

.user-info {
  padding: 10px 0;
}

.info-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #ebeef5;
}

.info-item:last-child {
  border-bottom: none;
}

.info-label {
  color: #606266;
  font-size: 15px;
  width: 100px;
}

.info-value {
  color: #303133;
  font-size: 15px;
  font-weight: 500;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.feature-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px;
  background: #f5f7fa;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.feature-item:hover {
  background: #ecf5ff;
  transform: translateY(-2px);
}

.feature-icon {
  font-size: 36px;
  margin-bottom: 10px;
}

.feature-name {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}
</style>
