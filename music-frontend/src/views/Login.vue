<template>
  <div class="login-container">
    <div class="login-wrapper">
      <div class="login-left">
        <div class="brand-section">
          <div class="logo" @click="goHome">
            <svg class="logo-icon" viewBox="0 0 32 32">
              <circle cx="16" cy="16" r="14" fill="#ec4141"/>
              <path d="M12 11c0-1.1.9-2 2-2h4c1.1 0 2 .9 2 2v10c0 1.1-.9 2-2 2h-4c-1.1 0-2-.9-2-2V11zm7.5 8c0 .83-.67 1.5-1.5 1.5s-1.5-.67-1.5-1.5.67-1.5 1.5-1.5 1.5.67 1.5 1.5z" fill="#fff"/>
            </svg>
            <span class="logo-text">网易云音乐</span>
          </div>
          <div class="brand-slogan">
            <h1>发现好音乐</h1>
            <p>发现更美好的音乐世界</p>
          </div>
          <div class="brand-features">
            <div class="feature-item">
              <svg class="feature-icon" viewBox="0 0 24 24">
                <path d="M12 3v10.55c-.59-.34-1.27-.55-2-.55-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4V7h4V3h-6z" fill="currentColor"/>
              </svg>
              <span>海量音乐库</span>
            </div>
            <div class="feature-item">
              <svg class="feature-icon" viewBox="0 0 24 24">
                <path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z" fill="currentColor"/>
              </svg>
              <span>个性化推荐</span>
            </div>
            <div class="feature-item">
              <svg class="feature-icon" viewBox="0 0 24 24">
                <path d="M3 13h2v-2H3v2zm0 4h2v-2H3v2zm0-8h2V7H3v2zm4 4h14v-2H7v2zm0 4h14v-2H7v2zM7 7v2h14V7H7z" fill="currentColor"/>
              </svg>
              <span>精选歌单</span>
            </div>
          </div>
        </div>
      </div>
      
      <div class="login-right">
        <div class="login-card">
          <div class="card-header">
            <h2 class="card-title">登录</h2>
            <p class="card-subtitle">登录后享受更多精彩</p>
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
                    placeholder="请输入用户名"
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
              
              <div class="form-options">
                <label class="remember-checkbox">
                  <input type="checkbox" v-model="rememberMe">
                  <span class="checkmark"></span>
                  <span class="remember-text">记住我</span>
                </label>
                <span class="forgot-link">忘记密码？</span>
              </div>
              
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
            <div class="divider">
              <span class="divider-text">其他登录方式</span>
            </div>
            
            <div class="other-login">
              <button class="login-method-btn" title="微信登录">
                <svg class="method-icon" viewBox="0 0 24 24">
                  <path d="M8.691 2.188C3.891 2.188 0 5.476 0 9.53c0 2.212 1.17 4.203 3.002 5.55a.59.59 0 0 1 .213.665l-.39 1.48c-.019.07-.048.141-.048.213 0 .163.13.295.29.295a.326.326 0 0 0 .167-.054l1.903-1.114a.864.864 0 0 1 .717-.098 10.16 10.16 0 0 0 2.837.403c.276 0 .543-.027.811-.05-.857-2.578.157-4.972 1.932-6.446 1.703-1.415 3.882-1.98 5.853-1.838-.576-3.583-4.196-6.348-8.596-6.348zM5.785 5.991c.642 0 1.162.529 1.162 1.18a1.17 1.17 0 0 1-1.162 1.178A1.17 1.17 0 0 1 4.623 7.17c0-.651.52-1.18 1.162-1.18zm5.813 0c.642 0 1.162.529 1.162 1.18a1.17 1.17 0 0 1-1.162 1.178 1.17 1.17 0 0 1-1.162-1.178c0-.651.52-1.18 1.162-1.18zm5.34 2.867c-1.797-.052-3.746.512-5.28 1.786-1.72 1.428-2.687 3.72-1.78 6.22.942 2.453 3.666 4.229 6.884 4.229.826 0 1.622-.12 2.361-.336a.722.722 0 0 1 .598.082l1.584.926a.272.272 0 0 0 .14.045c.134 0 .24-.111.24-.245 0-.06-.023-.12-.038-.177l-.327-1.233a.582.582 0 0 1-.023-.156.49.49 0 0 1 .201-.398C23.024 18.48 24 16.82 24 14.98c0-3.21-2.931-5.837-6.656-6.088V8.89c-.135-.01-.269-.03-.406-.03zm-2.53 3.274c.535 0 .969.44.969.982a.976.976 0 0 1-.969.983.976.976 0 0 1-.969-.983c0-.542.434-.982.97-.982zm4.844 0c.535 0 .969.44.969.982a.976.976 0 0 1-.969.983.976.976 0 0 1-.969-.983c0-.542.434-.982.969-.982z" fill="currentColor"/>
                </svg>
              </button>
              <button class="login-method-btn" title="QQ登录">
                <svg class="method-icon" viewBox="0 0 24 24">
                  <path d="M12.003 2.001c-2.265 0-6.29 1.364-6.29 7.325v1.195S3.55 14.96 3.55 17.474c0 .665.17 1.025.271 1.025.1 0 .902-.432 1.754-.832 0 0-.12 1.398.1 2.064.22.666 1.282 1.064 2.583 1.064 1.952 0 3.205-.798 3.205-.798s.361.199.902.199c.541 0 1.063-.332 1.063-.332s1.252.798 3.204.798c1.301 0 2.364-.398 2.584-1.064.22-.666.1-2.064.1-2.064.852.4 1.653.832 1.754.832.1 0 .27-.36.27-1.025 0-2.514-2.164-6.953-2.164-6.953V9.326c0-5.961-4.025-7.325-6.29-7.325z" fill="currentColor"/>
                </svg>
              </button>
              <button class="login-method-btn" title="微博登录">
                <svg class="method-icon" viewBox="0 0 24 24">
                  <path d="M10.098 20.323c-3.977.391-7.414-1.406-7.672-4.02-.259-2.609 2.759-5.047 6.74-5.441 3.979-.394 7.413 1.404 7.671 4.018.259 2.6-2.759 5.049-6.737 5.439l-.002.004zM9.05 17.219c-.384.616-1.208.884-1.829.602-.612-.279-.793-.991-.406-1.593.379-.595 1.176-.861 1.793-.601.622.263.82.972.442 1.592zm1.27-1.627c-.141.237-.449.353-.689.253-.236-.09-.313-.361-.177-.586.138-.227.436-.346.672-.24.239.09.315.36.18.573h.014zm.176-2.719c-1.893-.493-4.033.45-4.857 2.118-.836 1.704-.026 3.591 1.886 4.21 1.983.64 4.318-.341 5.132-2.179.8-1.793-.201-3.642-2.161-4.149zm7.563-1.224c-.346-.105-.579-.18-.401-.649.386-.998.426-1.86.003-2.474-.793-1.149-2.961-1.088-5.457-.034l.002-.002c0-.001-.666.296-.495-.245.352-1.12.267-2.075-.333-2.675-1.361-1.364-4.941.045-8.001 3.143C.964 11.58 0 14.177 0 16.404c0 4.29 5.502 6.901 10.887 6.901 7.059 0 12.153-4.099 12.153-7.329 0-1.955-1.652-3.065-2.981-3.327zm.964-5.438c-.181-.001-.362-.021-.538-.061-.555-.127-1.013-.494-1.286-.994-.272-.5-.435-1.083-.472-1.691-.037-.608.017-1.221.161-1.804.145-.584.378-1.129.687-1.609.309-.48.689-.887 1.113-1.192.424-.305.889-.505 1.373-.59.484-.085.978-.055 1.459.088.481.144.937.368 1.34.66.404.292.748.647 1.016 1.044.268.398.454.834.548 1.29.094.456.093.926-.002 1.381-.095.455-.288.891-.566 1.284-.278.393-.636.736-1.046 1.009-.41.273-.862.463-1.333.56-.47.097-.947.098-1.418.004l-.007-.002zm0-6.597c-.326.002-.65.038-.963.11-.314.072-.613.182-.888.33-.274.148-.519.335-.726.55-.208.215-.376.459-.497.721-.122.263-.196.54-.219.82-.023.281-.005.564.052.841.057.278.162.547.308.797.146.251.333.476.552.667.22.192.471.345.742.453.271.109.558.172.848.187.29.016.58-.019.863-.104.283-.085.555-.214.799-.383.244-.169.456-.377.623-.612.167-.235.286-.499.351-.775.065-.276.075-.56.029-.838-.046-.278-.139-.548-.273-.797-.133-.249-.307-.472-.513-.659-.206-.187-.442-.33-.692-.427-.25-.097-.509-.146-.77-.146l.002.001z" fill="currentColor"/>
                </svg>
              </button>
            </div>
            
            <div class="register-link">
              还没有账号？
              <router-link to="/register" class="register-text">立即注册</router-link>
            </div>
            
            <div class="admin-link">
              <router-link to="/admin/login" class="admin-text">管理员登录入口</router-link>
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
import { login } from '../api/user'

const router = useRouter()
const loginFormRef = ref(null)
const loading = ref(false)
const rememberMe = ref(false)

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
    const res = await login({
      username: loginForm.username.trim(),
      password: loginForm.password
    })
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('username', res.data.username)
    ElMessage.success('登录成功！')
    router.push('/')
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.login-wrapper {
  display: flex;
  width: 100%;
  max-width: 900px;
  min-height: 580px;
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 25px 80px rgba(0, 0, 0, 0.3);
}

.login-left {
  width: 40%;
  background: linear-gradient(180deg, #ec4141 0%, #c20c0c 100%);
  padding: 50px 40px;
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;
}

.login-left::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -30%;
  width: 400px;
  height: 400px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 50%;
}

.login-left::after {
  content: '';
  position: absolute;
  bottom: -20%;
  left: -20%;
  width: 300px;
  height: 300px;
  background: rgba(255, 255, 255, 0.03);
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
  font-size: 24px;
  font-weight: 600;
  color: #fff;
  letter-spacing: 1px;
}

.brand-slogan {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.brand-slogan h1 {
  font-size: 36px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 16px 0;
  line-height: 1.2;
}

.brand-slogan p {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.8);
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
  color: rgba(255, 255, 255, 0.9);
  font-size: 15px;
}

.feature-icon {
  width: 24px;
  height: 24px;
  opacity: 0.9;
}

.login-right {
  width: 60%;
  padding: 50px 60px;
  display: flex;
  align-items: center;
}

.login-card {
  width: 100%;
}

.card-header {
  text-align: center;
  margin-bottom: 40px;
}

.card-title {
  font-size: 28px;
  font-weight: 600;
  color: #333;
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
  color: #ec4141;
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
  border-color: #ec4141;
  box-shadow: 0 0 0 3px rgba(236, 65, 65, 0.1);
}

:deep(.el-input__inner) {
  font-size: 15px;
  color: #333;
}

:deep(.el-input__inner::placeholder) {
  color: #bbb;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.remember-checkbox {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  user-select: none;
}

.remember-checkbox input[type="checkbox"] {
  display: none;
}

.checkmark {
  width: 18px;
  height: 18px;
  border: 2px solid #ddd;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
  position: relative;
}

.remember-checkbox input[type="checkbox"]:checked + .checkmark {
  background: #ec4141;
  border-color: #ec4141;
}

.remember-checkbox input[type="checkbox"]:checked + .checkmark::after {
  content: '';
  width: 6px;
  height: 10px;
  border: solid #fff;
  border-width: 0 2px 2px 0;
  transform: rotate(45deg);
  margin-top: -2px;
}

.remember-text {
  font-size: 14px;
  color: #666;
}

.forgot-link {
  font-size: 14px;
  color: #999;
  cursor: pointer;
  transition: color 0.2s ease;
}

.forgot-link:hover {
  color: #ec4141;
}

.login-btn {
  width: 100%;
  height: 50px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 25px;
  background: linear-gradient(135deg, #ec4141 0%, #c20c0c 100%);
  border: none;
  box-shadow: 0 4px 15px rgba(236, 65, 65, 0.3);
  transition: all 0.3s ease;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(236, 65, 65, 0.4);
}

.login-btn:active {
  transform: translateY(0);
}

.card-footer {
  text-align: center;
}

.divider {
  position: relative;
  margin-bottom: 24px;
}

.divider::before {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  top: 50%;
  height: 1px;
  background: #eee;
}

.divider-text {
  position: relative;
  background: #fff;
  padding: 0 16px;
  font-size: 13px;
  color: #999;
}

.other-login {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-bottom: 24px;
}

.login-method-btn {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.login-method-btn:hover {
  background: #ec4141;
  transform: translateY(-3px);
}

.login-method-btn:hover .method-icon {
  color: #fff;
}

.method-icon {
  width: 22px;
  height: 22px;
  color: #666;
  transition: color 0.3s ease;
}

.register-link {
  font-size: 14px;
  color: #666;
}

.register-text {
  color: #ec4141;
  text-decoration: none;
  font-weight: 500;
  margin-left: 4px;
  transition: color 0.2s ease;
}

.register-text:hover {
  color: #c20c0c;
}

.admin-link {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #eee;
}

.admin-text {
  font-size: 13px;
  color: #999;
  text-decoration: none;
  padding: 8px 16px;
  border: 1px solid #ddd;
  border-radius: 20px;
  transition: all 0.3s ease;
}

.admin-text:hover {
  color: #1a1a2e;
  border-color: #1a1a2e;
  background: rgba(26, 26, 46, 0.05);
}

@media (max-width: 768px) {
  .login-wrapper {
    flex-direction: column;
    max-width: 400px;
  }
  
  .login-left {
    width: 100%;
    padding: 30px;
    min-height: 200px;
  }
  
  .login-right {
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
