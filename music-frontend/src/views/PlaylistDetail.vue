<template>
  <div class="playlist-detail-container">
    <div class="playlist-header" v-if="playlist">
      <div class="playlist-cover-large">
        <img :src="playlist.cover || defaultCover" alt="cover">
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
            <span class="create-time">{{ playlist.createTime }}</span>
          </div>
        </div>
        <div class="desc-row">
          <span class="desc-label">标签：</span>
          <span class="desc-content">{{ playlist.description || '暂无简介' }}</span>
        </div>
        <div class="stats-row">
          <span class="stat-item">🎵 {{ formatCount(playlist.playCount) }} 播放</span>
          <span class="stat-item">⭐ {{ formatCount(playlist.collectCount) }} 收藏</span>
          <span class="stat-item">📋 {{ playlist.songCount || 0 }} 首歌</span>
        </div>
        <div class="action-row" v-if="isLoggedIn">
          <el-button type="primary" class="play-all-btn" @click="playAll">
            ▶️ 播放全部
          </el-button>
          <el-button :type="playlist.isCollected ? 'danger' : 'default'" class="collect-btn" @click="toggleCollect">
            {{ playlist.isCollected ? '取消收藏' : '收藏歌单' }}
          </el-button>
        </div>
      </div>
    </div>

    <div class="playlist-songs" v-if="songs.length > 0">
      <div class="songs-header">
        <h3 class="songs-title">歌曲列表</h3>
      </div>
      <div class="song-list">
        <div 
          v-for="(song, index) in songs" 
          :key="song.id"
          class="song-item"
          @click="playSong(song)"
        >
          <div class="song-index" :class="{ 'hot': index < 3 }">
            {{ index + 1 }}
          </div>
          <div class="song-cover-small">
            <img :src="song.cover || defaultCover" alt="cover">
          </div>
          <div class="song-info">
            <div class="song-name">{{ song.title }}</div>
            <div class="song-artist">{{ song.artist }}</div>
          </div>
          <div class="song-album">{{ song.album || '-' }}</div>
          <div class="song-duration">{{ formatDuration(song.duration) }}</div>
          <div class="song-actions" v-if="isLoggedIn">
            <span 
              class="action-btn like-btn" 
              :class="{ 'liked': song.isLiked }"
              @click.stop="toggleSongLike(song, index)"
            >
              ❤️
            </span>
            <el-popover placement="top" width="200" trigger="click">
              <template #reference>
                <span class="action-btn more-btn">⋮</span>
              </template>
              <div class="action-menu">
                <div class="menu-item" @click="addToMyPlaylist(song)">添加到歌单</div>
              </div>
            </el-popover>
          </div>
        </div>
      </div>
    </div>

    <div class="empty-state" v-else-if="!loading">
      <div class="empty-icon">📋</div>
      <div class="empty-text">暂无歌曲</div>
    </div>

    <div class="loading-state" v-if="loading">
      <div class="loading-icon">⏳</div>
      <div class="loading-text">加载中...</div>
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

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgdmlld0JveD0iMCAwIDIwMCAyMDAiIGZpbGw9Im5vbmUiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+CjxyZWN0IHdpZHRoPSIyMDAiIGhlaWdodD0iMjAwIiBmaWxsPSIjMzMzIi8+Cjx0ZXh0IHg9IjEwMCIgeT0iMTIwIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjNjY2IiBmb250LXNpemU9IjQwIj7wn46WPC90ZXh0Pgo8L3N2Zz4='

const isLoggedIn = computed(() => !!localStorage.getItem('token'))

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

const addToMyPlaylist = (song) => {
  ElMessage.info('请先创建歌单')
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
  max-width: 1200px;
  margin: 0 auto;
}

.playlist-header {
  display: flex;
  gap: 30px;
  padding: 30px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 20px;
}

.playlist-cover-large {
  width: 200px;
  height: 200px;
  border-radius: 4px;
  overflow: hidden;
  flex-shrink: 0;
}

.playlist-cover-large img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.playlist-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 15px;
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
  padding: 2px 8px;
  border-radius: 2px;
}

.playlist-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0;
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
  width: 32px;
  height: 32px;
  border-radius: 50%;
  overflow: hidden;
  background: #999;
}

.creator-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.creator-name {
  font-size: 14px;
  color: #333;
}

.create-time {
  font-size: 12px;
  color: #999;
}

.desc-row {
  display: flex;
  gap: 8px;
  font-size: 14px;
}

.desc-label {
  color: #666;
  flex-shrink: 0;
}

.desc-content {
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.stats-row {
  display: flex;
  gap: 20px;
  font-size: 14px;
  color: #666;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.action-row {
  display: flex;
  gap: 15px;
  margin-top: 10px;
}

.play-all-btn {
  background: #c20c0c;
  border-color: #c20c0c;
  padding: 10px 30px;
}

.play-all-btn:hover {
  background: #a30a0a;
  border-color: #a30a0a;
}

.collect-btn {
  padding: 10px 20px;
}

.playlist-songs {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}

.songs-header {
  padding: 15px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.songs-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.song-list {
  padding: 0;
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
  width: 40px;
  text-align: center;
  font-size: 14px;
  color: #999;
  flex-shrink: 0;
}

.song-index.hot {
  color: #c20c0c;
  font-weight: 600;
}

.song-cover-small {
  width: 40px;
  height: 40px;
  border-radius: 4px;
  overflow: hidden;
  margin-right: 12px;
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
  padding-right: 10px;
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
  width: 150px;
  font-size: 14px;
  color: #666;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  flex-shrink: 0;
}

.song-duration {
  width: 60px;
  text-align: right;
  font-size: 14px;
  color: #999;
  flex-shrink: 0;
}

.song-actions {
  width: 80px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 15px;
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
  font-size: 16px;
}

.action-btn:hover {
  color: #333;
}

.like-btn.liked {
  color: #c20c0c;
}

.more-btn {
  font-size: 18px;
}

.action-menu {
  display: flex;
  flex-direction: column;
}

.menu-item {
  padding: 8px 12px;
  cursor: pointer;
  font-size: 14px;
  color: #333;
}

.menu-item:hover {
  background: #f5f5f5;
}

.empty-state,
.loading-state {
  text-align: center;
  padding: 60px 20px;
  background: #fff;
  border-radius: 8px;
}

.empty-icon,
.loading-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.empty-text,
.loading-text {
  font-size: 16px;
  color: #999;
}
</style>
