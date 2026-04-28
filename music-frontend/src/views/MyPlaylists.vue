<template>
  <div class="my-playlists-container">
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">我的歌单</h2>
      </div>
      <button class="action-btn primary" @click="showCreateDialog = true">
        <svg class="btn-icon" viewBox="0 0 24 24">
          <path d="M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z" fill="currentColor"/>
        </svg>
        <span>新建歌单</span>
      </button>
    </div>

    <div class="playlists-grid" v-if="playlists.length > 0">
      <div 
        v-for="playlist in playlists" 
        :key="playlist.id"
        class="playlist-card"
        @click="goToPlaylistDetail(playlist.id)"
      >
        <div class="playlist-cover-wrapper">
          <img :src="playlist.cover || defaultCover" class="playlist-cover" alt="cover">
          <div class="playlist-overlay">
            <div class="overlay-play" @click.stop="playPlaylist(playlist)">
              <svg class="overlay-play-icon" viewBox="0 0 24 24">
                <path d="M8 5v14l11-7z" fill="currentColor"/>
              </svg>
            </div>
            <div class="overlay-info">
              <svg class="info-icon" viewBox="0 0 24 24">
                <path d="M15 6H3v2h12V6zm0 4H3v2h12v-2zM3 16h8v-2H3v2zM17 6v8.18c-.31-.11-.65-.18-1-.18-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3V8h3V6h-5z" fill="currentColor"/>
              </svg>
              <span>{{ playlist.songCount || 0 }} 首</span>
            </div>
          </div>
        </div>
        <div class="playlist-title">{{ playlist.title }}</div>
        <div class="playlist-desc">{{ playlist.description || '暂无简介' }}</div>
      </div>
    </div>

    <div class="empty-state" v-if="!loading && playlists.length === 0">
      <div class="empty-wrapper">
        <svg class="empty-icon" viewBox="0 0 24 24">
          <path d="M15 6H3v2h12V6zm0 4H3v2h12v-2zM3 16h8v-2H3v2zM17 6v8.18c-.31-.11-.65-.18-1-.18-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3V8h3V6h-5z" fill="currentColor"/>
        </svg>
        <h3 class="empty-title">还没有创建歌单</h3>
        <p class="empty-desc">创建自己的歌单，收藏喜欢的音乐</p>
        <button class="action-btn primary" @click="showCreateDialog = true">
          <span>新建歌单</span>
        </button>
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

    <el-dialog
      v-model="showCreateDialog"
      title="新建歌单"
      width="420px"
      :close-on-click-modal="false"
      class="create-dialog"
    >
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="80px" class="create-form">
        <el-form-item label="歌单名称" prop="title">
          <el-input 
            v-model="createForm.title" 
            placeholder="请输入歌单名称" 
            maxlength="50"
            class="form-input"
          />
        </el-form-item>
        <el-form-item label="简介" prop="description">
          <el-input
            v-model="createForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入歌单简介（选填）"
            maxlength="200"
            show-word-limit
            class="form-textarea"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showCreateDialog = false" class="cancel-btn">取消</el-button>
          <el-button type="primary" :loading="creating" @click="handleCreatePlaylist" class="create-btn">
            创建
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getUserPlaylists, createPlaylist } from '../api/playlist'

const router = useRouter()

const playlists = ref([])
const loading = ref(true)
const showCreateDialog = ref(false)
const creating = ref(false)

const createFormRef = ref(null)

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgdmlld0JveD0iMCAwIDIwMCAyMDAiIGZpbGw9Im5vbmUiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+CjxyZWN0IHdpZHRoPSIyMDAiIGhlaWdodD0iMjAwIiBmaWxsPSIjMzMzIi8+Cjx0ZXh0IHg9IjEwMCIgeT0iMTIwIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjNjY2IiBmb250LXNpemU9IjQwIj7wn46WPC90ZXh0Pgo8L3N2Zz4='

const createForm = reactive({
  title: '',
  description: ''
})

const createRules = {
  title: [
    { required: true, message: '请输入歌单名称', trigger: 'blur' },
    { max: 50, message: '歌单名称长度不能超过50个字符', trigger: 'blur' }
  ]
}

const goToPlaylistDetail = (playlistId) => {
  router.push(`/playlist/${playlistId}`)
}

const playPlaylist = (playlist) => {
  goToPlaylistDetail(playlist.id)
}

const handleCreatePlaylist = async () => {
  const valid = await createFormRef.value?.validate().catch(() => false)
  if (!valid) return

  creating.value = true
  try {
    await createPlaylist(createForm)
    ElMessage.success('歌单创建成功')
    showCreateDialog.value = false
    createForm.title = ''
    createForm.description = ''
    loadPlaylists()
  } catch (error) {
    console.error('创建歌单失败:', error)
  } finally {
    creating.value = false
  }
}

const loadPlaylists = async () => {
  loading.value = true
  try {
    const res = await getUserPlaylists()
    playlists.value = res.data || []
  } catch (error) {
    console.error('加载我的歌单失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadPlaylists()
})
</script>

<style scoped>
.my-playlists-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 24px;
  border-radius: 20px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid #e8e8e8;
  background: #fafafa;
  color: #333;
}

.action-btn:hover {
  background: #f0f0f0;
}

.action-btn.primary {
  background: linear-gradient(135deg, #ec4141 0%, #c20c0c 100%);
  color: #fff;
  border: none;
  box-shadow: 0 4px 12px rgba(236, 65, 65, 0.3);
}

.action-btn.primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(236, 65, 65, 0.4);
}

.btn-icon {
  width: 16px;
  height: 16px;
}

.playlists-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 28px;
}

.playlist-card {
  cursor: pointer;
  transition: transform 0.2s ease;
}

.playlist-card:hover {
  transform: translateY(-4px);
}

.playlist-cover-wrapper {
  position: relative;
  width: 100%;
  padding-bottom: 100%;
  border-radius: 6px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.playlist-cover {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.playlist-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(transparent 50%, rgba(0, 0, 0, 0.6));
  opacity: 0;
  transition: opacity 0.3s ease;
}

.playlist-card:hover .playlist-overlay {
  opacity: 1;
}

.overlay-play {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: rgba(236, 65, 65, 0.9);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.overlay-play:hover {
  transform: translate(-50%, -50%) scale(1.1);
  background: #ec4141;
}

.overlay-play-icon {
  width: 24px;
  height: 24px;
  color: #fff;
  margin-left: 2px;
}

.overlay-info {
  position: absolute;
  bottom: 8px;
  right: 10px;
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #fff;
}

.info-icon {
  width: 12px;
  height: 12px;
}

.playlist-title {
  margin-top: 10px;
  font-size: 14px;
  color: #333;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  font-weight: 500;
}

.playlist-desc {
  margin-top: 4px;
  font-size: 12px;
  color: #999;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.empty-state,
.loading-state {
  text-align: center;
  padding: 80px 20px;
  background: #fff;
  border-radius: 8px;
}

.empty-wrapper,
.loading-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.empty-icon {
  width: 80px;
  height: 80px;
  color: #e0e0e0;
}

.empty-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.empty-desc {
  font-size: 14px;
  color: #999;
  margin: 0;
}

.loading-spinner {
  width: 40px;
  height: 40px;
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

.create-dialog {
  --el-dialog-border-radius: 12px;
}

.create-form {
  margin-top: 20px;
}

:deep(.create-form .el-form-item__label) {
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

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.cancel-btn {
  padding: 10px 24px;
  border-radius: 20px;
}

.create-btn {
  padding: 10px 24px;
  border-radius: 20px;
  background: linear-gradient(135deg, #ec4141 0%, #c20c0c 100%);
  border: none;
}

.create-btn:hover {
  background: linear-gradient(135deg, #ec4141 0%, #a30a0a 100%);
}

@media (max-width: 768px) {
  .playlists-grid {
    grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
    gap: 16px;
  }
}
</style>
