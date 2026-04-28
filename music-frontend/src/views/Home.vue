<template>
  <div class="home-container">
    <section class="section">
      <div class="section-header">
        <h2 class="section-title">推荐歌单</h2>
        <router-link to="/playlist" class="section-more">
          查看更多
          <svg class="more-icon" viewBox="0 0 24 24">
            <path d="M10 6L8.59 7.41 13.17 12l-4.58 4.59L10 18l6-6z" fill="currentColor"/>
          </svg>
        </router-link>
      </div>
      <div class="playlist-grid">
        <div 
          v-for="playlist in recommendPlaylists" 
          :key="playlist.id"
          class="playlist-card"
          @click="goToPlaylistDetail(playlist.id)"
        >
          <div class="playlist-cover-wrapper">
            <img :src="playlist.cover || defaultCover" class="playlist-cover" alt="cover">
            <div class="playlist-mask">
              <div class="mask-info">
                <svg class="play-btn" viewBox="0 0 24 24">
                  <path d="M8 5v14l11-7z" fill="currentColor"/>
                </svg>
                <div class="play-count-row">
                  <svg class="play-icon" viewBox="0 0 24 24">
                    <path d="M12 3v10.55c-.59-.34-1.27-.55-2-.55-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4V7h4V3h-6z" fill="currentColor"/>
                  </svg>
                  <span class="play-count-text">{{ formatCount(playlist.playCount) }}</span>
                </div>
              </div>
            </div>
          </div>
          <div class="playlist-info">
            <p class="playlist-title">{{ playlist.title }}</p>
          </div>
        </div>
      </div>
    </section>

    <section class="section">
      <div class="section-header">
        <h2 class="section-title">热门歌曲</h2>
      </div>
      <div class="song-list-container">
        <div class="song-list-header">
          <div class="header-col col-index">#</div>
          <div class="header-col col-title">标题</div>
          <div class="header-col col-album">专辑</div>
          <div class="header-col col-time">时长</div>
          <div class="header-col col-action"></div>
        </div>
        <div class="song-list-body">
          <div 
            v-for="(song, index) in hotSongs" 
            :key="song.id"
            class="song-row"
            @click="playSong(song)"
            :class="{ 'playing': currentSong?.id === song.id }"
          >
            <div class="song-col col-index">
              <span class="index-text">{{ index + 1 }}</span>
              <svg v-if="currentSong?.id === song.id" class="playing-icon" viewBox="0 0 24 24">
                <path d="M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02z" fill="currentColor"/>
              </svg>
            </div>
            <div class="song-col col-title">
              <div class="song-cover-sm">
                <img :src="song.cover || defaultCover" alt="cover">
              </div>
              <div class="song-name-wrapper">
                <span class="song-name">{{ song.title }}</span>
                <span class="song-artist">{{ song.artist }}</span>
              </div>
            </div>
            <div class="song-col col-album">
              <span class="album-name">{{ song.album || '-' }}</span>
            </div>
            <div class="song-col col-time">
              <span class="duration-text">{{ formatDuration(song.duration) }}</span>
            </div>
            <div class="song-col col-action">
              <div class="action-btns">
                <button 
                  class="action-btn like-btn"
                  :class="{ 'liked': song.isLiked }"
                  @click.stop="toggleSongLike(song, index)"
                  v-if="isLoggedIn"
                  :title="song.isLiked ? '取消喜欢' : '添加到喜欢'"
                >
                  <svg class="btn-icon" viewBox="0 0 24 24">
                    <path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z" fill="currentColor"/>
                  </svg>
                </button>
                <button class="action-btn more-btn" @click.stop>
                  <svg class="btn-icon" viewBox="0 0 24 24">
                    <path d="M12 8c1.1 0 2-.9 2-2s-.9-2-2-2-2 .9-2 2 .9 2 2 2zm0 2c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm0 6c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z" fill="currentColor"/>
                  </svg>
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="section">
      <div class="section-header">
        <h2 class="section-title">新歌速递</h2>
      </div>
      <div class="new-songs-grid">
        <div 
          v-for="song in newSongs" 
          :key="song.id"
          class="new-song-card"
          @click="playSong(song)"
        >
          <div class="new-song-cover-wrapper">
            <img :src="song.cover || defaultCover" class="new-song-cover" alt="cover">
            <div class="new-song-mask">
              <svg class="play-btn" viewBox="0 0 24 24">
                <path d="M8 5v14l11-7z" fill="currentColor"/>
              </svg>
            </div>
          </div>
          <div class="new-song-info">
            <p class="new-song-title">{{ song.title }}</p>
            <p class="new-song-artist">{{ song.artist }}</p>
          </div>
        </div>
      </div>
    </section>

    <div class="loading-state" v-if="loading">
      <svg class="loading-spinner" viewBox="0 0 24 24">
        <path d="M12 4V1L8 5l4 4V6c3.31 0 6 2.69 6 6 0 1.01-.25 1.97-.7 2.8l1.46 1.46C19.54 14.91 20 13.5 20 12c0-4.42-3.58-8-8-8z" fill="currentColor"/>
      </svg>
      <span class="loading-text">加载中...</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getRecommendPlaylists } from '../api/playlist'
import { getHotSongs, getNewSongs, toggleLike } from '../api/song'
import store from '../store'

const router = useRouter()

const recommendPlaylists = ref([])
const hotSongs = ref([])
const newSongs = ref([])
const loading = ref(false)

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgdmlld0JveD0iMCAwIDIwMCAyMDAiIGZpbGw9Im5vbmUiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+CjxyZWN0IHdpZHRoPSIyMDAiIGhlaWdodD0iMjAwIiBmaWxsPSIjMzMzIi8+CjxjaXJjbGUgY3g9IjEwMCIgY3k9IjEwMCIgcj0iNDAiIGZpbGw9IiM2NjYiLz4KPHRleHQgeD0iMTAwIiB5PSIxMDgiIHRleHQtYW5jaG9yPSJtaWRkbGUiIGZpbGw9IiM5OTkiIGZvbnQtc2l6ZT0iMzAiPvCfjpY8L3RleHQ+Cjwvc3ZnPg=='

const isLoggedIn = computed(() => !!localStorage.getItem('token'))
const currentSong = computed(() => store.state.currentSong)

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

const goToPlaylistDetail = (playlistId) => {
  router.push(`/playlist/${playlistId}`)
}

const playSong = (song) => {
  store.playSong(song, hotSongs.value)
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

const loadData = async () => {
  loading.value = true
  try {
    const [playlistsRes, hotSongsRes, newSongsRes] = await Promise.all([
      getRecommendPlaylists(10),
      getHotSongs(10),
      getNewSongs(12)
    ])
    
    recommendPlaylists.value = playlistsRes.data || []
    hotSongs.value = hotSongsRes.data || []
    newSongs.value = newSongsRes.data || []
  } catch (error) {
    console.error('加载首页数据失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.home-container {
  max-width: 1100px;
  margin: 0 auto;
  padding: 0 10px;
}

.section {
  margin-bottom: 40px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #c20c0c;
}

.section-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.section-more {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  color: #666;
  text-decoration: none;
  transition: color 0.2s ease;
}

.section-more:hover {
  color: #ec4141;
}

.more-icon {
  width: 14px;
  height: 14px;
}

.playlist-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 25px;
}

.playlist-card {
  cursor: pointer;
  transition: transform 0.2s ease;
}

.playlist-card:hover {
  transform: translateY(-2px);
}

.playlist-cover-wrapper {
  position: relative;
  width: 100%;
  padding-bottom: 100%;
  border-radius: 4px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.playlist-cover {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.playlist-card:hover .playlist-cover {
  transform: scale(1.05);
}

.playlist-mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(transparent 60%, rgba(0, 0, 0, 0.6));
  opacity: 0;
  transition: opacity 0.2s ease;
  display: flex;
  align-items: flex-end;
  padding: 12px;
}

.playlist-card:hover .playlist-mask {
  opacity: 1;
}

.mask-info {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

.play-btn {
  width: 36px;
  height: 36px;
  color: #fff;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  padding: 6px;
  transition: all 0.2s ease;
}

.play-btn:hover {
  background: #ec4141;
  transform: scale(1.1);
}

.play-count-row {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #fff;
  font-size: 14px;
}

.play-icon {
  width: 14px;
  height: 14px;
}

.play-count-text {
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
}

.playlist-info {
  margin-top: 10px;
  padding: 0 2px;
}

.playlist-title {
  font-size: 14px;
  color: #333;
  line-height: 1.5;
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color 0.2s ease;
}

.playlist-card:hover .playlist-title {
  color: #ec4141;
}

.song-list-container {
  background: #fff;
  border-radius: 4px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
}

.song-list-header {
  display: flex;
  align-items: center;
  height: 50px;
  padding: 0 10px;
  background: #fafafa;
  border-bottom: 1px solid #e5e5e5;
  font-size: 14px;
  color: #999;
}

.header-col {
  flex-shrink: 0;
}

.col-index {
  width: 50px;
  text-align: center;
}

.col-title {
  flex: 1;
  min-width: 0;
  padding: 0 20px;
}

.col-album {
  width: 180px;
  padding: 0 20px;
  flex-shrink: 0;
}

.col-time {
  width: 80px;
  text-align: right;
  padding: 0 10px;
  flex-shrink: 0;
}

.col-action {
  width: 80px;
  text-align: right;
  flex-shrink: 0;
}

.song-list-body {
  display: flex;
  flex-direction: column;
}

.song-row {
  display: flex;
  align-items: center;
  height: 50px;
  padding: 0 10px;
  cursor: pointer;
  transition: background-color 0.15s ease;
  border-bottom: 1px solid #f0f0f0;
}

.song-row:last-child {
  border-bottom: none;
}

.song-row:hover {
  background: #f5f5f5;
}

.song-row.playing {
  background: rgba(236, 65, 65, 0.05);
}

.song-col {
  flex-shrink: 0;
  display: flex;
  align-items: center;
}

.song-cover-sm {
  width: 40px;
  height: 40px;
  border-radius: 4px;
  overflow: hidden;
  margin-right: 12px;
  flex-shrink: 0;
}

.song-cover-sm img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.song-name-wrapper {
  display: flex;
  flex-direction: column;
  min-width: 0;
  gap: 2px;
}

.song-name {
  font-size: 14px;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.song-row.playing .song-name {
  color: #ec4141;
}

.song-artist {
  font-size: 12px;
  color: #999;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.index-text {
  font-size: 14px;
  color: #999;
}

.song-row.playing .index-text {
  display: none;
}

.playing-icon {
  width: 16px;
  height: 16px;
  color: #ec4141;
  animation: pulse 1s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

.album-name,
.duration-text {
  font-size: 14px;
  color: #999;
}

.action-btns {
  display: flex;
  align-items: center;
  gap: 8px;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.song-row:hover .action-btns {
  opacity: 1;
}

.action-btn {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  border-radius: 50%;
  transition: all 0.15s ease;
}

.action-btn:hover {
  color: #666;
  background: rgba(0, 0, 0, 0.05);
}

.like-btn.liked {
  color: #ec4141;
}

.btn-icon {
  width: 16px;
  height: 16px;
}

.new-songs-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 25px;
}

.new-song-card {
  cursor: pointer;
  transition: transform 0.2s ease;
}

.new-song-card:hover {
  transform: translateY(-2px);
}

.new-song-cover-wrapper {
  position: relative;
  width: 100%;
  padding-bottom: 100%;
  border-radius: 4px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.new-song-cover {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.new-song-card:hover .new-song-cover {
  transform: scale(1.05);
}

.new-song-mask {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  opacity: 0;
  transition: opacity 0.2s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.new-song-card:hover .new-song-mask {
  opacity: 1;
}

.new-song-mask .play-btn {
  width: 48px;
  height: 48px;
  padding: 10px;
  background: rgba(255, 255, 255, 0.2);
}

.new-song-mask .play-btn:hover {
  background: #ec4141;
}

.new-song-info {
  margin-top: 10px;
  padding: 0 2px;
}

.new-song-title {
  font-size: 14px;
  color: #333;
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  transition: color 0.2s ease;
}

.new-song-card:hover .new-song-title {
  color: #ec4141;
}

.new-song-artist {
  font-size: 12px;
  color: #999;
  margin: 4px 0 0 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  color: #999;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  animation: spin 1s linear infinite;
  margin-bottom: 12px;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.loading-text {
  font-size: 14px;
}
</style>
