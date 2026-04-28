<template>
  <div class="my-playlists-container">
    <div class="page-header">
      <h2 class="page-title">我的歌单</h2>
      <el-button type="primary" @click="showCreateDialog = true">
        + 新建歌单
      </el-button>
    </div>

    <div class="playlists-grid">
      <div 
        v-for="playlist in playlists" 
        :key="playlist.id"
        class="playlist-card"
        @click="goToPlaylistDetail(playlist.id)"
      >
        <div class="playlist-cover-wrapper">
          <img :src="playlist.cover || defaultCover" class="playlist-cover" alt="cover">
          <div class="playlist-overlay">
            <span class="song-count">📋 {{ playlist.songCount || 0 }} 首歌</span>
          </div>
        </div>
        <div class="playlist-title">{{ playlist.title }}</div>
        <div class="playlist-desc">{{ playlist.description || '暂无简介' }}</div>
      </div>
    </div>

    <div class="empty-state" v-if="!loading && playlists.length === 0">
      <div class="empty-icon">💾</div>
      <div class="empty-title">还没有创建歌单</div>
      <div class="empty-desc">创建自己的歌单，收藏喜欢的音乐</div>
      <el-button type="primary" @click="showCreateDialog = true">新建歌单</el-button>
    </div>

    <div class="loading-state" v-if="loading">
      <div class="loading-icon">⏳</div>
      <div class="loading-text">加载中...</div>
    </div>

    <el-dialog
      v-model="showCreateDialog"
      title="新建歌单"
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="80px">
        <el-form-item label="歌单名称" prop="title">
          <el-input v-model="createForm.title" placeholder="请输入歌单名称" maxlength="50" />
        </el-form-item>
        <el-form-item label="简介" prop="description">
          <el-input
            v-model="createForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入歌单简介"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="handleCreatePlaylist">
          创建
        </el-button>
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
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.playlists-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 24px;
}

.playlist-card {
  cursor: pointer;
  transition: transform 0.2s ease;
}

.playlist-card:hover {
  transform: translateY(-5px);
}

.playlist-cover-wrapper {
  position: relative;
  width: 100%;
  padding-bottom: 100%;
  border-radius: 4px;
  overflow: hidden;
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
  bottom: 0;
  left: 0;
  right: 0;
  padding: 8px 12px;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.7));
  color: #fff;
  font-size: 12px;
}

.song-count {
  display: flex;
  align-items: center;
  gap: 4px;
}

.playlist-title {
  margin-top: 8px;
  font-size: 14px;
  color: #333;
  line-height: 1.4;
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
  -webkit-line-clamp: 2;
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

.empty-icon,
.loading-icon {
  font-size: 64px;
  margin-bottom: 20px;
}

.empty-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.empty-desc {
  font-size: 14px;
  color: #999;
  margin-bottom: 20px;
}
</style>
