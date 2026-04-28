<template>
  <div class="profile-container">
    <div class="profile-header" v-if="!loading">
      <div class="header-bg"></div>
      <div class="header-content">
        <div class="avatar-section">
          <div class="avatar-wrapper" @click="triggerAvatarUpload">
            <img :src="userInfo?.avatar || defaultAvatar" class="avatar" alt="avatar">
            <div class="avatar-overlay">
              <svg class="camera-icon" viewBox="0 0 24 24">
                <path d="M12 9c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3zm0-7c-2.21 0-4.17.9-5.61 2.34L5 7l-.59-.34A8.953 8.953 0 003 12c0 2.12.74 4.07 1.97 5.61L5 17l.59.34C7.03 18.79 9.4 20 12 20s4.97-1.21 6.41-2.66L19 17l.59.34A8.953 8.953 0 0021 12c0-2.6-1.21-4.97-3.12-6.41L19 7l-.61-.34A8.953 8.953 0 0012 2zm0 16c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm1-9h-2V9h2v2zm-4 0H9V9h2v2z" fill="currentColor"/>
              </svg>
              <span class="overlay-text">更换头像</span>
            </div>
          </div>
          <input type="file" ref="avatarInput" accept="image/*" class="avatar-input" @change="handleAvatarChange">
        </div>
        <div class="info-section">
          <div class="user-name-row">
            <h2 class="user-name">{{ userInfo?.nickname || userInfo?.username || '用户' }}</h2>
            <span class="user-level" v-if="userInfo?.level">Lv.{{ userInfo.level }}</span>
          </div>
          <div class="user-signature" v-if="userInfo?.signature">
            <svg class="sign-icon" viewBox="0 0 24 24">
              <path d="M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34c-.39-.39-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z" fill="currentColor"/>
            </svg>
            {{ userInfo.signature }}
          </div>
          <div class="user-stats">
            <div class="stat-item" @click="goToLiked">
              <span class="stat-value">{{ userStats?.likeCount || 0 }}</span>
              <span class="stat-label">收藏</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ userInfo?.followerCount || 0 }}</span>
              <span class="stat-label">粉丝</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ userInfo?.followingCount || 0 }}</span>
              <span class="stat-label">关注</span>
            </div>
            <div class="stat-item" @click="goToHistory">
              <span class="stat-value">{{ userStats?.historyCount || 0 }}</span>
              <span class="stat-label">播放</span>
            </div>
          </div>
          <div class="user-info-row" v-if="userInfo?.createTime">
            <svg class="info-icon" viewBox="0 0 24 24">
              <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm.5-13H11v6l5.25 3.15.75-1.23-4.5-2.67z" fill="currentColor"/>
            </svg>
            <span class="info-text">注册于 {{ formatDate(userInfo.createTime) }}</span>
          </div>
        </div>
      </div>
    </div>

    <div class="profile-content" v-if="!loading">
      <div class="tabs-wrapper">
        <div class="tabs-header">
          <div 
            class="tab-item" 
            :class="{ active: activeTab === 'basic' }"
            @click="activeTab = 'basic'"
          >
            <svg class="tab-icon" viewBox="0 0 24 24">
              <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z" fill="currentColor"/>
            </svg>
            <span class="tab-text">基本信息</span>
          </div>
          <div 
            class="tab-item" 
            :class="{ active: activeTab === 'password' }"
            @click="activeTab = 'password'"
          >
            <svg class="tab-icon" viewBox="0 0 24 24">
              <path d="M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z" fill="currentColor"/>
            </svg>
            <span class="tab-text">修改密码</span>
          </div>
        </div>
        <div class="tabs-indicator">
          <div class="indicator-bar" :style="{ left: activeTab === 'basic' ? '20px' : '160px' }"></div>
        </div>
      </div>

      <div class="tab-content" v-if="activeTab === 'basic'">
        <div class="form-card">
          <div class="form-header">
            <h3 class="form-title">编辑资料</h3>
          </div>
          <el-form :model="editForm" :rules="rules" ref="formRef" class="edit-form">
            <div class="form-row">
              <div class="form-group">
                <label class="form-label">昵称</label>
                <el-input 
                  v-model="editForm.nickname" 
                  placeholder="请输入昵称" 
                  maxlength="50"
                  class="form-input"
                >
                  <template #prefix>
                    <svg class="prefix-icon" viewBox="0 0 24 24">
                      <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z" fill="currentColor"/>
                    </svg>
                  </template>
                </el-input>
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label class="form-label">个性签名</label>
                <el-input
                  v-model="editForm.signature"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入个性签名"
                  maxlength="200"
                  show-word-limit
                  class="form-textarea"
                />
              </div>
            </div>
            <div class="form-row two-col">
              <div class="form-group">
                <label class="form-label">邮箱</label>
                <el-input 
                  v-model="editForm.email" 
                  placeholder="请输入邮箱"
                  class="form-input"
                >
                  <template #prefix>
                    <svg class="prefix-icon" viewBox="0 0 24 24">
                      <path d="M20 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 4l-8 5-8-5V6l8 5 8-5v2z" fill="currentColor"/>
                    </svg>
                  </template>
                </el-input>
              </div>
              <div class="form-group">
                <label class="form-label">手机号</label>
                <el-input 
                  v-model="editForm.phone" 
                  placeholder="请输入手机号" 
                  maxlength="11"
                  class="form-input"
                >
                  <template #prefix>
                    <svg class="prefix-icon" viewBox="0 0 24 24">
                      <path d="M6.62 10.79c1.44 2.83 3.76 5.14 6.59 6.59l2.2-2.2c.27-.27.67-.36 1.02-.24 1.12.37 2.33.57 3.57.57.55 0 1 .45 1 1V20c0 .55-.45 1-1 1-9.39 0-17-7.61-17-17 0-.55.45-1 1-1h3.5c.55 0 1 .45 1 1 0 1.25.2 2.45.57 3.57.11.35.03.74-.25 1.02l-2.2 2.2z" fill="currentColor"/>
                    </svg>
                  </template>
                </el-input>
              </div>
            </div>
            <div class="form-actions">
              <el-button type="primary" :loading="saving" @click="handleSaveInfo" class="save-btn">
                <svg class="btn-icon" viewBox="0 0 24 24">
                  <path d="M17 3H5c-1.11 0-2 .9-2 2v14c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V7l-4-4zm-5 16c-1.66 0-3-1.34-3-3s1.34-3 3-3 3 1.34 3 3-1.34 3-3 3zm3-10H5V5h10v4z" fill="currentColor"/>
                </svg>
                <span>{{ saving ? '保存中...' : '保存修改' }}</span>
              </el-button>
            </div>
          </el-form>
        </div>
      </div>

      <div class="tab-content" v-if="activeTab === 'password'">
        <div class="form-card">
          <div class="form-header">
            <h3 class="form-title">修改密码</h3>
            <p class="form-desc">为了您的账号安全，请定期修改密码</p>
          </div>
          <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" class="edit-form">
            <div class="form-row">
              <div class="form-group">
                <label class="form-label">原密码</label>
                <el-input
                  v-model="passwordForm.oldPassword"
                  type="password"
                  placeholder="请输入原密码"
                  show-password
                  class="form-input"
                >
                  <template #prefix>
                    <svg class="prefix-icon" viewBox="0 0 24 24">
                      <path d="M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z" fill="currentColor"/>
                    </svg>
                  </template>
                </el-input>
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label class="form-label">新密码</label>
                <el-input
                  v-model="passwordForm.newPassword"
                  type="password"
                  placeholder="请输入新密码（至少6位）"
                  show-password
                  class="form-input"
                >
                  <template #prefix>
                    <svg class="prefix-icon" viewBox="0 0 24 24">
                      <path d="M12.5 2C9.46 2 7 4.46 7 7.5V9h-.5C5.12 9 3 11.12 3 13.5S5.12 18 6.5 18h6c1.38 0 3.5-2.12 3.5-4.5S13.88 9 12.5 9H12V7.5c0-1.38 1.12-2.5 2.5-2.5s2.5 1.12 2.5 2.5V9h1V7.5C18 4.46 15.54 2 12.5 2z" fill="currentColor"/>
                    </svg>
                  </template>
                </el-input>
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label class="form-label">确认新密码</label>
                <el-input
                  v-model="passwordForm.confirmPassword"
                  type="password"
                  placeholder="请再次输入新密码"
                  show-password
                  class="form-input"
                >
                  <template #prefix>
                    <svg class="prefix-icon" viewBox="0 0 24 24">
                      <path d="M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z" fill="currentColor"/>
                    </svg>
                  </template>
                </el-input>
              </div>
            </div>
            <div class="form-actions">
              <el-button type="primary" :loading="changingPassword" @click="handleChangePassword" class="save-btn">
                <svg class="btn-icon" viewBox="0 0 24 24">
                  <path d="M15 14l-5-5v4H5v2h5v4l5-5z" fill="currentColor"/>
                </svg>
                <span>{{ changingPassword ? '修改中...' : '确认修改' }}</span>
              </el-button>
            </div>
          </el-form>
        </div>
      </div>
    </div>

    <div class="loading-state" v-if="loading">
      <div class="loading-wrapper">
        <svg class="loading-spinner" viewBox="0 0 24 24">
          <path d="M12 4V1L8 5l4 4V6c3.31 0 6 2.69 6 6 0 1.01-.25 1.97-.7 2.8l1.46 1.46C19.54 15.03 20 13.57 20 12c0-4.42-3.58-8-8-8z" fill="currentColor"/>
        </svg>
        <span class="loading-text">加载中...</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getUserInfo, updateUserInfo, updatePassword, uploadAvatar, getUserStats } from '../api/user'
import store from '../store'

const router = useRouter()
const activeTab = ref('basic')
const loading = ref(true)
const saving = ref(false)
const changingPassword = ref(false)

const formRef = ref(null)
const passwordFormRef = ref(null)
const avatarInput = ref(null)

const userInfo = ref(null)
const userStats = ref(null)

const defaultAvatar = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgdmlld0JveD0iMCAwIDIwMCAyMDAiIGZpbGw9Im5vbmUiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+CjxyZWN0IHdpZHRoPSIyMDAiIGhlaWdodD0iMjAwIiBmaWxsPSIjNjY2Ii8+CjxjaXJjbGUgY3g9IjEwMCIgY3k9Ijc1IiByPSI0MCIgZmlsbD0iIzk5OSIvPgo8ZWxsaXBzZSBjeD0iMTAwIiBjeT0iMTcwIiByeD0iNjAiIHJ5PSI1MCIgZmlsbD0iIzk5OSIvPgo8L3N2Zz4='

const editForm = reactive({
  nickname: '',
  signature: '',
  email: '',
  phone: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入新密码'))
  } else if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const validateEmail = (rule, value, callback) => {
  if (!value) {
    callback()
  } else {
    const emailReg = /^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\.[a-zA-Z0-9_-]+)+$/
    if (!emailReg.test(value)) {
      callback(new Error('请输入正确的邮箱地址'))
    } else {
      callback()
    }
  }
}

const validatePhone = (rule, value, callback) => {
  if (!value) {
    callback()
  } else {
    const phoneReg = /^1[3-9]\d{9}$/
    if (!phoneReg.test(value)) {
      callback(new Error('请输入正确的手机号'))
    } else {
      callback()
    }
  }
}

const rules = {
  nickname: [
    { max: 50, message: '昵称长度不能超过50个字符', trigger: 'blur' }
  ],
  signature: [
    { max: 200, message: '个性签名长度不能超过200个字符', trigger: 'blur' }
  ],
  email: [
    { validator: validateEmail, trigger: 'blur' }
  ],
  phone: [
    { validator: validatePhone, trigger: 'blur' }
  ]
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

const goToLiked = () => {
  router.push('/liked')
}

const goToHistory = () => {
  router.push('/history')
}

const triggerAvatarUpload = () => {
  avatarInput.value?.click()
}

const handleAvatarChange = async (e) => {
  const file = e.target.files?.[0]
  if (!file) return

  if (!file.type.startsWith('image/')) {
    ElMessage.error('请选择图片文件')
    return
  }

  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过5MB')
    return
  }

  try {
    saving.value = true
    const res = await uploadAvatar(file)
    if (userInfo.value) {
      userInfo.value.avatar = res.data
    }
    if (store.state.currentUser) {
      store.state.currentUser.avatar = res.data
    }
    ElMessage.success('头像上传成功')
  } catch (error) {
    console.error('上传头像失败:', error)
  } finally {
    saving.value = false
    if (avatarInput.value) {
      avatarInput.value.value = ''
    }
  }
}

const handleSaveInfo = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const res = await updateUserInfo(editForm)
    Object.assign(userInfo.value, res.data)
    if (store.state.currentUser) {
      Object.assign(store.state.currentUser, res.data)
    }
    ElMessage.success('保存成功')
  } catch (error) {
    console.error('保存用户信息失败:', error)
  } finally {
    saving.value = false
  }
}

const handleChangePassword = async () => {
  const valid = await passwordFormRef.value?.validate().catch(() => false)
  if (!valid) return

  changingPassword.value = true
  try {
    await updatePassword(passwordForm)
    ElMessage.success('密码修改成功')
    passwordFormRef.value?.resetFields()
  } catch (error) {
    console.error('修改密码失败:', error)
  } finally {
    changingPassword.value = false
  }
}

const loadUserInfo = async () => {
  loading.value = true
  try {
    const [userInfoRes, statsRes] = await Promise.all([
      getUserInfo(),
      getUserStats()
    ])
    
    userInfo.value = userInfoRes.data
    userStats.value = statsRes.data
    
    editForm.nickname = userInfo.value.nickname || ''
    editForm.signature = userInfo.value.signature || ''
    editForm.email = userInfo.value.email || ''
    editForm.phone = userInfo.value.phone || ''
    
    store.setCurrentUser(userInfo.value)
  } catch (error) {
    console.error('加载用户信息失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-container {
  padding: 0;
  background: #f5f5f5;
  min-height: calc(100vh - 54px - 70px);
}

.profile-header {
  position: relative;
  margin-bottom: 20px;
}

.header-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 200px;
  background: linear-gradient(135deg, #ec4141 0%, #c20c0c 50%, #a30a0a 100%);
  overflow: hidden;
}

.header-bg::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -10%;
  width: 500px;
  height: 500px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 50%;
}

.header-bg::after {
  content: '';
  position: absolute;
  bottom: -30%;
  left: -20%;
  width: 400px;
  height: 400px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 50%;
}

.header-content {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: flex-end;
  padding: 100px 40px 30px;
  gap: 30px;
}

.avatar-section {
  flex-shrink: 0;
}

.avatar-wrapper {
  width: 140px;
  height: 140px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  position: relative;
  border: 4px solid #fff;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
  background: #fff;
}

.avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(transparent 50%, rgba(0, 0, 0, 0.7));
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-end;
  padding-bottom: 16px;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.avatar-wrapper:hover .avatar-overlay {
  opacity: 1;
}

.camera-icon {
  width: 28px;
  height: 28px;
  color: #fff;
  margin-bottom: 4px;
}

.overlay-text {
  font-size: 12px;
  color: #fff;
}

.avatar-input {
  display: none;
}

.info-section {
  flex: 1;
  min-width: 0;
  padding-bottom: 10px;
}

.user-name-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.user-name {
  font-size: 28px;
  font-weight: 600;
  color: #fff;
  margin: 0;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.user-level {
  font-size: 13px;
  color: #fff;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  padding: 4px 12px;
  border-radius: 12px;
  font-weight: 500;
}

.user-signature {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 16px;
  max-width: 500px;
}

.sign-icon {
  width: 16px;
  height: 16px;
  flex-shrink: 0;
  opacity: 0.8;
}

.user-stats {
  display: flex;
  gap: 0;
  margin-bottom: 12px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 8px 24px;
  cursor: pointer;
  transition: background 0.2s ease;
  border-radius: 8px;
  position: relative;
}

.stat-item:hover {
  background: rgba(255, 255, 255, 0.1);
}

.stat-item:not(:last-child)::after {
  content: '';
  position: absolute;
  right: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 1px;
  height: 30px;
  background: rgba(255, 255, 255, 0.2);
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #fff;
  line-height: 1.2;
}

.stat-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
  margin-top: 4px;
}

.user-info-row {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.7);
}

.info-icon {
  width: 14px;
  height: 14px;
  opacity: 0.7;
}

.profile-content {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 20px 40px;
}

.tabs-wrapper {
  background: #fff;
  border-radius: 8px;
  margin-bottom: 20px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.tabs-header {
  display: flex;
  position: relative;
}

.tab-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px 40px;
  cursor: pointer;
  transition: all 0.2s ease;
  position: relative;
}

.tab-item:hover {
  background: #fafafa;
}

.tab-item.active {
  color: #ec4141;
}

.tab-icon {
  width: 18px;
  height: 18px;
  color: #999;
  transition: color 0.2s ease;
}

.tab-item.active .tab-icon {
  color: #ec4141;
}

.tab-text {
  font-size: 15px;
  font-weight: 500;
  color: #666;
  transition: color 0.2s ease;
}

.tab-item.active .tab-text {
  color: #ec4141;
}

.tabs-indicator {
  height: 2px;
  background: #f0f0f0;
  position: relative;
}

.indicator-bar {
  position: absolute;
  top: 0;
  bottom: 0;
  width: 80px;
  background: #ec4141;
  transition: left 0.3s ease;
  border-radius: 1px;
}

.tab-content {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.form-card {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.form-header {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.form-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
}

.form-desc {
  font-size: 13px;
  color: #999;
  margin: 0;
}

.edit-form {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.form-row {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-row.two-col {
  flex-direction: row;
  gap: 24px;
}

.form-row.two-col .form-group {
  flex: 1;
}

.form-label {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.form-input {
  width: 100%;
}

:deep(.form-input .el-input__wrapper) {
  height: 44px;
  border-radius: 8px;
  background: #fafafa;
  border: 1px solid #e8e8e8;
  box-shadow: none;
  transition: all 0.2s ease;
}

:deep(.form-input .el-input__wrapper:hover) {
  border-color: #d0d0d0;
}

:deep(.form-input .el-input__wrapper.is-focus) {
  background: #fff;
  border-color: #ec4141;
  box-shadow: 0 0 0 3px rgba(236, 65, 65, 0.1);
}

.prefix-icon {
  width: 18px;
  height: 18px;
  color: #bbb;
}

:deep(.el-input__wrapper.is-focus .prefix-icon) {
  color: #ec4141;
}

.form-textarea {
  width: 100%;
}

:deep(.form-textarea .el-textarea__inner) {
  border-radius: 8px;
  background: #fafafa;
  border: 1px solid #e8e8e8;
  box-shadow: none;
  transition: all 0.2s ease;
  resize: none;
}

:deep(.form-textarea .el-textarea__inner:hover) {
  border-color: #d0d0d0;
}

:deep(.form-textarea .el-textarea__inner:focus) {
  background: #fff;
  border-color: #ec4141;
  box-shadow: 0 0 0 3px rgba(236, 65, 65, 0.1);
}

.form-actions {
  padding-top: 16px;
}

.save-btn {
  height: 44px;
  padding: 0 36px;
  border-radius: 22px;
  background: linear-gradient(135deg, #ec4141 0%, #c20c0c 100%);
  border: none;
  font-size: 15px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(236, 65, 65, 0.3);
}

.save-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(236, 65, 65, 0.4);
}

.btn-icon {
  width: 18px;
  height: 18px;
}

.loading-state {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 100px 20px;
}

.loading-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.loading-spinner {
  width: 48px;
  height: 48px;
  color: #ec4141;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.loading-text {
  font-size: 14px;
  color: #999;
}

@media (max-width: 768px) {
  .header-content {
    flex-direction: column;
    align-items: center;
    text-align: center;
    padding: 80px 20px 20px;
  }
  
  .user-stats {
    justify-content: center;
    flex-wrap: wrap;
  }
  
  .stat-item {
    padding: 8px 16px;
  }
  
  .form-row.two-col {
    flex-direction: column;
    gap: 24px;
  }
  
  .tabs-header {
    justify-content: space-around;
  }
  
  .tab-item {
    padding: 16px 20px;
  }
}
</style>
