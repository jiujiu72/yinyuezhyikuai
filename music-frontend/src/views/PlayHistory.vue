<template>
  <div class="play-history-container">
    <div class="page-header">
      <h2 class="page-title">播放历史</h2>
      <div class="page-stats">
        <span>共 {{ songs.length }} 首歌曲</span>
      </div>
    </div>

    <div class="songs-list">
      <div class="list-header">
        <div class="header-index">#</div>
        <div class="header-title">标题</div>
        <div class="header-album">专辑</div>
        <div class="header-duration">时长</div>
        <div class="header-actions">操作</div>
      </div>
      
      <div 
        v-for="(song, index) in songs" 
        :key="song.id"
        class="song-item"
        @click="playSong(song)"
      >
        <div class="song-index">
          <span v-if="store.state.currentSong?.id === song.id" class="playing-indicator">🎵</span>
          <span v-else>{{ index + 1 }}</span>
        </div>
        <div class="song-cover">
          <img :src="song.cover || defaultCover" alt="cover">
        </div>
        <div class="song-info">
          <div class="song-name">{{ song.title }}</div>
          <div class="song-artist">{{ song.artist }}</div>
        </div>
        <div class="song-album">{{ song.album || '-' }}</div>
        <div class="song-duration">{{ formatDuration(song.duration) }}</div>
        <div class="song-actions" @click.stop>
          <span 
            class="action-btn like-btn"
            :class="{ 'liked': song.isLiked }"
            @click="toggleSongLike(song, index)"
          >
            ❤️
          </span>
        </div>
      </div>
    </div>

    <div class="empty-state" v-if="!loading && songs.length === 0">
      <div class="empty-icon">🕐</div>
      <div class="empty-title">还没有播放历史</div>
      <div class="empty-desc">去播放一些音乐，记录你的听歌足迹吧</div>
      <el-button type="primary" @click="goToHome">去首页看看</el-button>
    </div>

    <div class="loading-state" v-if="loading">
      <div class="loading-icon">⏳</div>
      <div class="loading-text">加载中...</div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getUserPlayHistory, toggleLike } from '../api/song'
import store from '../store'

const router = useRouter()

const songs = ref([])
const loading = ref(true)

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgdmlld0JveD0iMCAwIDIwMCAyMDAiIGZpbGw9Im5vbmUiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+CjxyZWN0IHdpZHRoPSIyMDAiIGhlaWdodD0iMjAwIiBmaWxsPSIjMzMzIi8+Cjx0ZXh0IHg9IjEwMCIgeT0iMTIwIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjNjY2IiBmb250LXNpemU9IjQwIj7wn46WPC90ZXh0Pgo8L3N2Zz4='

const formatDuration = (seconds) => {
  if (!seconds || isNaN(seconds)) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const playSong = (song) => {
  store.playSong(song, songs.value)
}

const toggleSongLike = async (song, index) => {
  try {
    const res = await toggleLike(song.id)
    song.isLiked = res.data
    if (res.data) {
      ElMessage.success('已添加到喜欢的音乐')
    } else {
      ElMessage.success('已取消喜欢')
    }
  } catch (error) {
    console.error('切换喜欢状态失败:', error)
  }
}

const goToHome = () => {
  router.push('/')
}

const loadPlayHistory = async () => {
  loading.value = true
  try {
    const res = await getUserPlayHistory(100)
    songs.value = res.data || []
  } catch (error) {
    console.error('加载播放历史失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadPlayHistory()
})
</script>

<style scoped>
.play-history-container {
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

.page-stats {
  display: flex;
  align-items: center;
  gap: 15px;
  color: #666;
  font-size: 14px;
}

.songs-list {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}

.list-header {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  background: #fafafa;
  border-bottom: 1px solid #f0f0f0;
  font-size: 14px;
  color: #999;
}

.header-index {
  width: 60px;
  text-align: center;
  flex-shrink: 0;
}

.header-title {
  width: 300px;
  padding: 0 20px;
  flex-shrink: 0;
}

.header-album {
  flex: 1;
  min-width: 0;
  padding: 0 20px;
}

.header-duration {
  width: 80px;
  text-align: right;
  flex-shrink: 0;
  padding: 0 20px;
}

.header-actions {
  width: 80px;
  text-align: center;
  flex-shrink: 0;
}

.song-item {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  cursor: pointer;
  transition: background-color 0.2s ease;
  border-bottom: 1px solid #f5f5f5;
}

.song-item:hover {
  background-color: #f5f5f5;
}

.song-item:last-child {
  border-bottom: none;
}

.song-index {
  width: 60px;
  text-align: center;
  font-size: 14px;
  color: #999;
  flex-shrink: 0;
}

.playing-indicator {
  color: #c20c0c;
}

.song-cover {
  width: 40px;
  height: 40px;
  border-radius: 4px;
  overflow: hidden;
  margin-right: 15px;
  flex-shrink: 0;
}

.song-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.song-info {
  width: 260px;
  padding: 0 5px;
  flex-shrink: 0;
  min-width: 0;
}

.song-name {
  font-size: 14px;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.song-artist {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.song-album {
  flex: 1;
  min-width: 0;
  padding: 0 20px;
  font-size: 14px;
  color: #666;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.song-duration {
  width: 80px;
  text-align: right;
  font-size: 14px;
  color: #999;
  flex-shrink: 0;
  padding: 0 20px;
}

.song-actions {
  width: 80px;
  display: flex;
  justify-content: center;
  align-items: center;
  flex-shrink: 0;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.song-item:hover .song-actions {
  opacity: 1;
}

.action-btn {
  cursor: pointer;
  color: #999;
  font-size: 18px;
}

.action-btn:hover {
  color: #333;
}

.like-btn.liked {
  color: #c20c0c;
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
