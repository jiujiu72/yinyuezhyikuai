<template>
  <div class="playlist-detail-container">
    <div class="playlist-header" v-if="playlist">
      <div class="playlist-cover-large">
        <img :src="playlist.cover || defaultCover" alt="cover">
        <div class="cover-overlay" @click="playAll">
          <svg class="overlay-play-icon" viewBox="0 0 24 24">
            <path d="M8 5v14l11-7z" fill="currentColor"/>
          </svg>
        </div>
      </div>
      <div class="playlist-info">
        <div class="info-row">
          <span class="tag">歌单</span>
          <h2 class="playlist-title">{{ playlist.title }}</h2>
        </div>
        <div class="creator-row" v-if="playlist.userId > 0">
          <div class="creator-info">
            <div class="creator-avatar">
              <img :src="''" alt="avatar">
            </div>
            <span class="creator-name">用户</span>
            <span class="create-time">{{ formatDate(playlist.createTime) }}</span>
          </div>
        </div>
        <div class="desc-row" v-if="playlist.description">
          <span class="desc-label">标签：</span>
          <span class="desc-content">{{ playlist.description }}</span>
        </div>
        <div class="stats-row">
          <span class="stat-item">
            <svg class="stat-icon" viewBox="0 0 24 24">
              <path d="M8 5v14l11-7z" fill="currentColor"/>
            </svg>
            {{ formatCount(playlist.playCount) }} 播放
          </span>
          <span class="stat-item">
            <svg class="stat-icon" viewBox="0 0 24 24">
              <path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z" fill="currentColor"/>
            </svg>
            {{ formatCount(playlist.collectCount) }} 收藏
          </span>
          <span class="stat-item">
            <svg class="stat-icon" viewBox="0 0 24 24">
              <path d="M15 6H3v2h12V6zm0 4H3v2h12v-2zM3 16h8v-2H3v2zM17 6v8.18c-.31-.11-.65-.18-1-.18-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3V8h3V6h-5z" fill="currentColor"/>
            </svg>
            {{ playlist.songCount || 0 }} 首歌
          </span>
        </div>
        <div class="action-row" v-if="isLoggedIn">
          <div class="action-btn-group">
            <button class="action-btn primary play-btn" @click="playAll">
              <svg class="btn-icon" viewBox="0 0 24 24">
                <path d="M8 5v14l11-7z" fill="currentColor"/>
              </svg>
              <span>播放全部</span>
            </button>
            <button 
              class="action-btn collect-btn" 
              :class="{ 'collected': playlist.isCollected }"
              @click="toggleCollect"
            >
              <svg class="btn-icon" viewBox="0 0 24 24">
                <path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z" fill="currentColor"/>
              </svg>
              <span>{{ playlist.isCollected ? '已收藏' : '收藏' }}</span>
            </button>
          </div>
        </div>
      </div>
    </div>

    <div class="playlist-songs" v-if="songs.length > 0">
      <div class="songs-header">
        <div class="songs-header-row">
          <div class="col col-index">#</div>
          <div class="col col-title">标题</div>
          <div class="col col-album">专辑</div>
          <div class="col col-duration">时长</div>
        </div>
      </div>
      <div class="song-list">
        <div 
          v-for="(song, index) in songs" 
          :key="song.id"
          class="song-item"
          :class="{ 'playing': currentSong?.id === song.id }"
          @click="playSong(song)"
        >
          <div class="col col-index">
            <span class="index-text" :class="{ 'hot': index < 3 }">{{ index + 1 }}</span>
            <svg class="play-icon" viewBox="0 0 24 24">
              <path d="M8 5v14l11-7z" fill="currentColor"/>
            </svg>
          </div>
          <div class="col col-title">
            <div class="song-cover-small">
              <img :src="song.cover || defaultCover" alt="cover">
            </div>
            <div class="song-info">
              <div class="song-name">{{ song.title }}</div>
              <div class="song-artist">{{ song.artist }}</div>
            </div>
          </div>
          <div class="col col-album">{{ song.album || '-' }}</div>
          <div class="col col-duration">{{ formatDuration(song.duration) }}</div>
          <div class="col col-actions" v-if="isLoggedIn">
            <button 
              class="mini-btn like-btn" 
              :class="{ 'liked': song.isLiked }"
              @click.stop="toggleSongLike(song, index)"
            >
              <svg class="mini-icon" viewBox="0 0 24 24">
                <path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z" fill="currentColor"/>
              </svg>
            </button>
            <button class="mini-btn more-btn" @click.stop="showMore(song, index)">
              <svg class="mini-icon" viewBox="0 0 24 24">
                <path d="M12 8c1.1 0 2-.9 2-2s-.9-2-2-2-2 .9-2 2 .9 2 2 2zm0 2c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm0 6c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z" fill="currentColor"/>
              </svg>
            </button>
          </div>
        </div>
      </div>
    </div>

    <div class="empty-state" v-else-if="!loading">
      <div class="empty-wrapper">
        <svg class="empty-icon" viewBox="0 0 24 24">
          <path d="M15 6H3v2h12V6zm0 4H3v2h12v-2zM3 16h8v-2H3v2zM17 6v8.18c-.31-.11-.65-.18-1-.18-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3V8h3V6h-5z" fill="currentColor"/>
        </svg>
        <span class="empty-text">暂无歌曲</span>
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
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPlaylistById, toggleCollectPlaylist as apiToggleCollect } from '../api/playlist'
import { toggleLike } from '../api/song'
import store from '../store'

const route = useRoute()
const router = useRouter()

const playlist = ref(null)
const songs = ref([])
const loading = ref(true)
const currentSong = computed(() => store.state.currentSong)

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgdmlld0JveD0iMCAwIDIwMCAyMDAiIGZpbGw9Im5vbmUiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+CjxyZWN0IHdpZHRoPSIyMDAiIGhlaWdodD0iMjAwIiBmaWxsPSIjMzMzIi8+Cjx0ZXh0IHg9IjEwMCIgeT0iMTIwIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjNjY2IiBmb250LXNpemU9IjQwIj7wn46WPC90ZXh0Pgo8L3N2Zz4='

const isLoggedIn = computed(() => !!localStorage.getItem('token'))

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

const formatCount = (count) => {
  if (!count) return '0'
  if (count >= 100000000) {
    return (count / 100000000).toFixed(1) + '亿'
  } else if (count >= 10000) {
    return (count / 10000).toFixed(1) + '万'
  }
  return count.toString()
}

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

const toggleCollect = async () => {
  if (!playlist.value) return
  try {
    const res = await apiToggleCollect(playlist.value.id)
    playlist.value.isCollected = res.data
    if (res.data) {
      ElMessage.success('收藏成功')
    } else {
      ElMessage.success('取消收藏成功')
    }
  } catch (error) {
    console.error('切换收藏状态失败:', error)
  }
}

const showMore = (song, index) => {
  ElMessage.info('更多功能开发中')
}

const loadPlaylistDetail = async () => {
  const playlistId = route.params.id
  if (!playlistId) {
    router.push('/playlist')
    return
  }

  loading.value = true
  try {
    const res = await getPlaylistById(playlistId)
    playlist.value = res.data
    songs.value = res.data.songs || []
  } catch (error) {
    console.error('加载歌单详情失败:', error)
    ElMessage.error('加载歌单详情失败')
  } finally {
    loading.value = false
  }
}

watch(() => route.params.id, () => {
  loadPlaylistDetail()
})

onMounted(() => {
  loadPlaylistDetail()
})
</script>

<style scoped>
.playlist-detail-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.playlist-header {
  display: flex;
  gap: 35px;
  padding: 30px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 20px;
}

.playlist-cover-large {
  width: 208px;
  height: 208px;
  border-radius: 4px;
  overflow: hidden;
  flex-shrink: 0;
  position: relative;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.playlist-cover-large img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
  cursor: pointer;
}

.playlist-cover-large:hover .cover-overlay {
  opacity: 1;
}

.overlay-play-icon {
  width: 60px;
  height: 60px;
  color: #fff;
  filter: drop-shadow(0 2px 8px rgba(0, 0, 0, 0.3));
}

.playlist-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.tag {
  font-size: 12px;
  color: #c20c0c;
  border: 1px solid #c20c0c;
  padding: 3px 10px;
  border-radius: 2px;
  flex-shrink: 0;
}

.playlist-title {
  font-size: 22px;
  font-weight: 600;
  color: #333;
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.creator-row {
  display: flex;
  align-items: center;
}

.creator-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.creator-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  overflow: hidden;
  background: #e8e8e8;
}

.creator-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.creator-name {
  font-size: 13px;
  color: #333;
}

.create-time {
  font-size: 12px;
  color: #999;
}

.desc-row {
  display: flex;
  gap: 6px;
  font-size: 13px;
}

.desc-label {
  color: #666;
  flex-shrink: 0;
}

.desc-content {
  color: #333;
  line-height: 1.6;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.stats-row {
  display: flex;
  gap: 30px;
  font-size: 13px;
  color: #666;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.stat-icon {
  width: 14px;
  height: 14px;
  color: #999;
}

.action-row {
  margin-top: 8px;
}

.action-btn-group {
  display: flex;
  gap: 12px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 22px;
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
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(236, 65, 65, 0.4);
}

.collect-btn.collected {
  background: #fff0f0;
  border-color: #ec4141;
  color: #ec4141;
}

.collect-btn.collected .btn-icon {
  color: #ec4141;
}

.btn-icon {
  width: 16px;
  height: 16px;
}

.playlist-songs {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}

.songs-header {
  background: #fafafa;
  border-bottom: 1px solid #f0f0f0;
}

.songs-header-row {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  font-size: 12px;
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
  padding-left: 10px;
}

.col-album {
  width: 180px;
  padding: 0 10px;
}

.col-duration {
  width: 80px;
  text-align: center;
}

.col-actions {
  width: 60px;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

.song-list {
  padding: 0;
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
  background-color: #fff5f5;
}

.song-item.playing .index-text {
  display: none;
}

.song-item.playing .play-icon {
  display: block;
  animation: pulse 1s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.6; }
}

.play-icon {
  width: 14px;
  height: 14px;
  color: #ec4141;
  display: none;
}

.index-text {
  font-size: 14px;
  color: #999;
}

.index-text.hot {
  color: #ec4141;
  font-weight: 600;
}

.song-cover-small {
  width: 40px;
  height: 40px;
  border-radius: 4px;
  overflow: hidden;
  flex-shrink: 0;
}

.song-cover-small img {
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
  width: 28px;
  height: 28px;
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
  background: rgba(0, 0, 0, 0.05);
}

.mini-icon {
  width: 16px;
  height: 16px;
  color: #999;
}

.like-btn:hover .mini-icon {
  color: #ec4141;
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
  width: 64px;
  height: 64px;
  color: #ddd;
}

.empty-text {
  font-size: 14px;
  color: #999;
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

@media (max-width: 768px) {
  .playlist-header {
    flex-direction: column;
    align-items: center;
    text-align: center;
    padding: 20px;
  }
  
  .playlist-cover-large {
    width: 160px;
    height: 160px;
  }
  
  .info-row {
    justify-content: center;
  }
  
  .stats-row {
    justify-content: center;
    gap: 20px;
  }
  
  .action-btn-group {
    justify-content: center;
  }
  
  .col-album {
    display: none;
  }
  
  .col-actions {
    width: 50px;
  }
}
</style>
