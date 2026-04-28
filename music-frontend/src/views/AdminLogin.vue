<template>
  <div class="admin-login-container">
    <div class="admin-login-wrapper">
      <div class="admin-login-left">
        <div class="brand-section">
          <div class="logo" @click="goHome">
            <svg class="logo-icon" viewBox="0 0 32 32">
              <circle cx="16" cy="16" r="14" fill="#1a1a2e"/>
              <path d="M12 11c0-1.1.9-2 2-2h4c1.1 0 2 .9 2 2v10c0 1.1-.9 2-2 2h-4c-1.1 0-2-.9-2-2V11zm7.5 8c0 .83-.67 1.5-1.5 1.5s-1.5-.67-1.5-1.5.67-1.5 1.5-1.5 1.5.67 1.5 1.5z" fill="#4fc3f7"/>
            </svg>
            <span class="logo-text">后台管理系统</span>
          </div>
          <div class="brand-slogan">
            <h1>音乐平台管理中心</h1>
            <p>高效、安全、便捷的后台管理</p>
          </div>
          <div class="brand-features">
            <div class="feature-item">
              <svg class="feature-icon" viewBox="0 0 24 24">
                <path d="M12 1L3 5v6c0 5.55 3.84 10.74 9 12 5.16-1.26 9-6.45 9-12V5l-9-4zm0 10.99h7c-.53 4.12-3.28 7.79-7 8.94V12H5V6.3l7-3.11v8.8z" fill="currentColor"/>
              </svg>
              <span>安全认证</span>
            </div>
            <div class="feature-item">
              <svg class="feature-icon" viewBox="0 0 24 24">
                <path d="M3 13h2v-2H3v2zm0 4h2v-2H3v2zm0-8h2V7H3v2zm4 4h14v-2H7v2zm0 4h14v-2H7v2zM7 7v2h14V7H7z" fill="currentColor"/>
              </svg>
              <span>数据管理</span>
            </div>
            <div class="feature-item">
              <svg class="feature-icon" viewBox="0 0 24 24">
                <path d="M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-5 14H7v-2h7v2zm3-4H7v-2h10v2zm0-4H7V7h10v2z" fill="currentColor"/>
              </svg>
              <span>权限控制</span>
            </div>
          </div>
        </div>
      </div>
      
      <div class="admin-login-right">
        <div class="admin-login-card">
          <div class="card-header">
            <h2 class="card-title">管理员登录</h2>
            <p class="card-subtitle">请使用管理员账号登录</p>
          </div>
          
          <div class="login-form-wrapper">
            <el-form
              ref="loginFormRef"
              :model="loginForm"
              :rules="rules"
              class="login-form"
            >
              <el-form-item prop="username">
                <div class="input-wrapper">
                  <svg class="input-icon" viewBox="0 0 24 24">
                    <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z" fill="currentColor"/>
                  </svg>
                  <el-input
                    v-model="loginForm.username"
                    placeholder="请输入管理员用户名"
                    class="custom-input"
                    @keyup.enter="handleLogin"
                  />
                </div>
              </el-form-item>
              
              <el-form-item prop="password">
                <div class="input-wrapper">
                  <svg class="input-icon" viewBox="0 0 24 24">
                    <path d="M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z" fill="currentColor"/>
                  </svg>
                  <el-input
                    v-model="loginForm.password"
                    type="password"
                    placeholder="请输入密码"
                    show-password
                    class="custom-input"
                    @keyup.enter="handleLogin"
                  />
                </div>
              </el-form-item>
              
              <el-form-item>
                <el-button
                  type="primary"
                  class="login-btn"
                  :loading="loading"
                  @click="handleLogin"
                >
                  <span v-if="!loading">登录</span>
                  <span v-else>登录中...</span>
                </el-button>
              </el-form-item>
            </el-form>
          </div>
          
          <div class="card-footer">
            <div class="link-row">
              <router-link to="/login" class="go-user-login">返回普通用户登录</router-link>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { adminLogin } from '../api/admin'

const router = useRouter()
const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度为2-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ]
}

const goHome = () => {
  router.push('/')
}

const handleLogin = async () => {
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await adminLogin({
      username: loginForm.username.trim(),
      password: loginForm.password
    })
    
    if (res.data.role !== 1) {
      ElMessage.error('该账号不是管理员账号')
      loading.value = false
      return
    }
    
    localStorage.setItem('adminToken', res.data.token)
    localStorage.setItem('adminUsername', res.data.username)
    localStorage.setItem('adminRole', res.data.role)
    ElMessage.success('登录成功！')
    router.push('/admin')
  } catch (error) {
    console.error('登录失败:', error)
    ElMessage.error('登录失败，请检查用户名和密码')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.admin-login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #0f0c29 0%, #302b63 50%, #24243e 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.admin-login-wrapper {
  display: flex;
  width: 100%;
  max-width: 1000px;
  min-height: 580px;
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 25px 80px rgba(0, 0, 0, 0.3);
}

.admin-login-left {
  width: 45%;
  background: linear-gradient(180deg, #1a1a2e 0%, #16213e 100%);
  padding: 50px 40px;
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;
}

.admin-login-left::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -30%;
  width: 400px;
  height: 400px;
  background: rgba(79, 195, 247, 0.05);
  border-radius: 50%;
}

.admin-login-left::after {
  content: '';
  position: absolute;
  bottom: -20%;
  left: -20%;
  width: 300px;
  height: 300px;
  background: rgba(79, 195, 247, 0.03);
  border-radius: 50%;
}

.brand-section {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  margin-bottom: 60px;
}

.logo-icon {
  width: 48px;
  height: 48px;
}

.logo-text {
  font-size: 20px;
  font-weight: 600;
  color: #4fc3f7;
  letter-spacing: 1px;
}

.brand-slogan {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.brand-slogan h1 {
  font-size: 28px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 12px 0;
  line-height: 1.2;
}

.brand-slogan p {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
  margin: 0;
}

.brand-features {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-top: auto;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  color: rgba(255, 255, 255, 0.85);
  font-size: 14px;
}

.feature-icon {
  width: 22px;
  height: 22px;
  opacity: 0.9;
  color: #4fc3f7;
}

.admin-login-right {
  width: 55%;
  padding: 50px 60px;
  display: flex;
  align-items: center;
}

.admin-login-card {
  width: 100%;
}

.card-header {
  text-align: center;
  margin-bottom: 40px;
}

.card-title {
  font-size: 26px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0 0 8px 0;
}

.card-subtitle {
  font-size: 14px;
  color: #999;
  margin: 0;
}

.login-form-wrapper {
  margin-bottom: 30px;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 16px;
  width: 20px;
  height: 20px;
  color: #bbb;
  z-index: 1;
  transition: color 0.2s ease;
}

.input-wrapper:focus-within .input-icon {
  color: #1a1a2e;
}

.custom-input {
  padding-left: 48px !important;
}

:deep(.el-input__wrapper) {
  height: 50px;
  border-radius: 10px;
  background: #f5f5f5;
  border: 1px solid transparent;
  box-shadow: none;
  transition: all 0.2s ease;
}

:deep(.el-input__wrapper:hover) {
  background: #f0f0f0;
}

:deep(.el-input__wrapper.is-focus) {
  background: #fff;
  border-color: #1a1a2e;
  box-shadow: 0 0 0 3px rgba(26, 26, 46, 0.1);
}

:deep(.el-input__inner) {
  font-size: 15px;
  color: #333;
}

:deep(.el-input__inner::placeholder) {
  color: #bbb;
}

.login-btn {
  width: 100%;
  height: 50px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 10px;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  border: none;
  box-shadow: 0 4px 15px rgba(26, 26, 46, 0.3);
  transition: all 0.3s ease;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(26, 26, 46, 0.4);
}

.login-btn:active {
  transform: translateY(0);
}

.card-footer {
  text-align: center;
}

.link-row {
  margin-top: 20px;
}

.go-user-login {
  font-size: 14px;
  color: #666;
  text-decoration: none;
  transition: color 0.2s ease;
}

.go-user-login:hover {
  color: #1a1a2e;
}

@media (max-width: 768px) {
  .admin-login-wrapper {
    flex-direction: column;
    max-width: 400px;
  }
  
  .admin-login-left {
    width: 100%;
    padding: 30px;
    min-height: 150px;
  }
  
  .admin-login-right {
    width: 100%;
    padding: 40px 30px;
  }
  
  .brand-slogan {
    display: none;
  }
  
  .brand-features {
    display: none;
  }
  
  .logo {
    margin-bottom: 0;
    justify-content: center;
  }
}
</style>
