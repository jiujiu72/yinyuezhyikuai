<template>
  <div class="daily-recommend-container">
    <div class="page-header">
      <div class="header-left">
        <div class="header-icon">
          <svg class="recommend-icon" viewBox="0 0 24 24">
            <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z" fill="currentColor"/>
          </svg>
        </div>
        <div class="header-info">
          <h2 class="page-title">每日推荐</h2>
          <div class="page-stats">
            <span class="stat-text">根据你的口味，为你推荐 {{ songs.length }} 首精选歌曲</span>
          </div>
          <div class="date-info">
            <svg class="date-icon" viewBox="0 0 24 24">
              <path d="M19 3h-1V1h-2v2H8V1H6v2H5c-1.11 0-1.99.9-1.99 2L3 19c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm0 16H5V8h14v11zM9 10H7v2h2v-2zm4 0h-2v2h2v-2zm4 0h-2v2h2v-2z" fill="currentColor"/>
            </svg>
            <span class="date-text">{{ todayDate }}</span>
          </div>
        </div>
      </div>
      <div class="header-actions">
        <button class="action-btn primary" v-if="songs.length > 0" @click="playAll">
          <svg class="btn-icon" viewBox="0 0 24 24">
            <path d="M8 5v14l11-7z" fill="currentColor"/>
          </svg>
          <span>播放全部</span>
        </button>
      </div>
    </div>

    <div class="songs-list" v-if="songs.length > 0">
      <div class="list-header">
        <div class="col col-index">#</div>
        <div class="col col-title">标题</div>
        <div class="col col-album">专辑</div>
        <div class="col col-duration">时长</div>
        <div class="col col-actions">操作</div>
      </div>
      
      <div 
        v-for="(song, index) in songs" 
        :key="song.id"
        class="song-item"
        :class="{ 'playing': store.state.currentSong?.id === song.id }"
        @click="playSong(song)"
      >
        <div class="col col-index">
          <span v-if="store.state.currentSong?.id === song.id" class="playing-indicator">
            <svg class="playing-icon" viewBox="0 0 24 24">
              <path d="M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02z" fill="currentColor"/>
            </svg>
          </span>
          <span v-else class="index-text">{{ index + 1 }}</span>
        </div>
        <div class="col col-title">
          <div class="song-cover">
            <img :src="song.cover || defaultCover" alt="cover">
          </div>
          <div class="song-info">
            <div class="song-name">{{ song.title }}</div>
            <div class="song-artist">{{ song.artist }}</div>
          </div>
        </div>
        <div class="col col-album">{{ song.album || '-' }}</div>
        <div class="col col-duration">{{ formatDuration(song.duration) }}</div>
        <div class="col col-actions" @click.stop>
          <button 
            class="mini-btn like-btn"
            :class="{ 'liked': song.isLiked }"
            @click="toggleSongLike(song, index)"
          >
            <svg class="mini-icon" viewBox="0 0 24 24">
              <path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z" fill="currentColor"/>
            </svg>
          </button>
        </div>
      </div>
    </div>

    <div class="empty-state" v-if="!loading && songs.length === 0">
      <div class="empty-wrapper">
        <svg class="empty-icon" viewBox="0 0 24 24">
          <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z" fill="currentColor"/>
        </svg>
        <h3 class="empty-title">暂无每日推荐</h3>
        <p class="empty-desc">请先登录以获取你的专属每日推荐</p>
      </div>
    </div>

    <div class="loading-state" v-if="loading">
      <div class="loading-wrapper">
        <svg class="loading-spinner" viewBox="0 0 24 24">
          <path d="M12 4V1L8 5l4 4V6c3.31 0 6 2.69 6 6 0 1.01-.25 1.97-.7 2.8l1.46 1.46C19.54 15.03 20 13.57 20 12c0-4.42-3.58-8-8-8z" fill="currentColor"/>
        </svg>
        <span class="loading-text">正在为你生成今日推荐...</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getDailyRecommendSongs, toggleLike } from '../api/song'
import store from '../store'

const songs = ref([])
const loading = ref(true)

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgdmlld0JveD0iMCAwIDIwMCAyMDAiIGZpbGw9Im5vbmUiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+CjxyZWN0IHdpZHRoPSIyMDAiIGhlaWdodD0iMjAwIiBmaWxsPSIjMzMzIi8+Cjx0ZXh0IHg9IjEwMCIgeT0iMTIwIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjNjY2IiBmb250LXNpemU9IjQwIj7wn46WPC90ZXh0Pgo8L3N2Zz4='

const todayDate = computed(() => {
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${year}年${month}月${day}日`
})

const formatDuration = (seconds) => {
  if (!seconds || isNaN(seconds)) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const playAll = () => {
  if (songs.value.length > 0) {
    store.playSong(songs.value[0], songs.value)
  }
}

const playSong = (song) => {
  store.playSong(song, songs.value)
}

const toggleSongLike = async (song, index) => {
  try {
    const res = await toggleLike(song.id)
    songs.value[index].isLiked = res.data
    if (res.data) {
      ElMessage.success('已添加到喜欢的音乐')
    } else {
      ElMessage.success('已取消喜欢')
    }
  } catch (error) {
    console.error('切换喜欢状态失败:', error)
  }
}

const loadDailyRecommend = async () => {
  loading.value = true
  try {
    const res = await getDailyRecommendSongs()
    songs.value = res.data || []
  } catch (error) {
    console.error('加载每日推荐失败:', error)
    ElMessage.error('加载每日推荐失败，请先登录')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadDailyRecommend()
})
</script>

<style scoped>
.daily-recommend-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-icon {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
}

.recommend-icon {
  width: 40px;
  height: 40px;
  color: #fff;
}

.header-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.page-stats {
  display: flex;
  align-items: center;
  gap: 12px;
}

.stat-text {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
}

.date-info {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 4px;
}

.date-icon {
  width: 16px;
  height: 16px;
  color: rgba(255, 255, 255, 0.7);
}

.date-text {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.7);
}

.header-actions {
  display: flex;
  gap: 12px;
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
  border: 1px solid rgba(255, 255, 255, 0.3);
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.action-btn:hover {
  background: rgba(255, 255, 255, 0.2);
}

.action-btn.primary {
  background: rgba(255, 255, 255, 0.95);
  color: #667eea;
  border: none;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.action-btn.primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2);
  background: #fff;
}

.btn-icon {
  width: 16px;
  height: 16px;
}

.songs-list {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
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

.col {
  flex-shrink: 0;
}

.col-index {
  width: 60px;
  text-align: center;
}

.col-title {
  flex: 1;
  min-width: 0;
  padding-left: 20px;
}

.col-album {
  width: 180px;
  padding: 0 20px;
}

.col-duration {
  width: 80px;
  text-align: center;
}

.col-actions {
  width: 80px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.song-item {
  display: flex;
  align-items: center;
  padding: 10px 20px;
  cursor: pointer;
  transition: background-color 0.2s ease;
  border-bottom: 1px solid #f5f5f5;
}

.song-item:hover {
  background-color: #f9f9f9;
}

.song-item:last-child {
  border-bottom: none;
}

.song-item.playing {
  background-color: #f0f4ff;
}

.playing-indicator {
  display: flex;
  align-items: center;
  justify-content: center;
}

.playing-icon {
  width: 14px;
  height: 14px;
  color: #667eea;
  animation: pulse 1s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.6; }
}

.index-text {
  font-size: 14px;
  color: #999;
}

.song-cover {
  width: 40px;
  height: 40px;
  border-radius: 4px;
  overflow: hidden;
  flex-shrink: 0;
}

.song-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.song-info {
  flex: 1;
  min-width: 0;
  margin-left: 12px;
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

.col-album {
  font-size: 13px;
  color: #666;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.col-duration {
  font-size: 13px;
  color: #999;
}

.mini-btn {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: none;
  background: transparent;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: all 0.2s ease;
}

.song-item:hover .mini-btn {
  opacity: 1;
}

.mini-btn:hover {
  background: rgba(102, 126, 234, 0.1);
}

.mini-icon {
  width: 18px;
  height: 18px;
  color: #999;
}

.like-btn.liked .mini-icon {
  color: #ec4141;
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
  color: #667eea;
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
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 20px;
  }
  
  .col-album {
    display: none;
  }
  
  .col-actions {
    width: 50px;
  }
  
  .mini-btn {
    opacity: 1;
  }
}
</style>
