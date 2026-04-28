<template>
  <div class="home-container">
    <div class="section">
      <div class="section-header">
        <h3 class="section-title">推荐歌单</h3>
        <router-link to="/playlist" class="more-link">查看更多 ></router-link>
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
            <div class="playlist-overlay">
              <span class="play-count">🎵 {{ formatCount(playlist.playCount) }}</span>
            </div>
          </div>
          <div class="playlist-title">{{ playlist.title }}</div>
        </div>
      </div>
    </div>

    <div class="section">
      <div class="section-header">
        <h3 class="section-title">热门歌曲</h3>
      </div>
      <div class="song-list">
        <div 
          v-for="(song, index) in hotSongs" 
          :key="song.id"
          class="song-item"
          @click="playSong(song)"
        >
          <div class="song-index" :class="{ 'hot': index < 3 }">
            {{ index + 1 }}
          </div>
          <div class="song-info">
            <div class="song-name">{{ song.title }}</div>
            <div class="song-artist">{{ song.artist }}</div>
          </div>
          <div class="song-duration">{{ formatDuration(song.duration) }}</div>
          <div class="song-actions" v-if="isLoggedIn">
            <span 
              class="action-btn like-btn" 
              :class="{ 'liked': song.isLiked }"
              @click.stop="toggleSongLike(song, index)"
            >
              ❤️
            </span>
          </div>
        </div>
      </div>
    </div>

    <div class="section">
      <div class="section-header">
        <h3 class="section-title">新歌速递</h3>
      </div>
      <div class="song-grid">
        <div 
          v-for="song in newSongs" 
          :key="song.id"
          class="song-card"
          @click="playSong(song)"
        >
          <div class="song-cover-wrapper">
            <img :src="song.cover || defaultCover" class="song-cover" alt="cover">
            <div class="play-icon">▶️</div>
          </div>
          <div class="song-card-info">
            <div class="song-card-name">{{ song.title }}</div>
            <div class="song-card-artist">{{ song.artist }}</div>
          </div>
        </div>
      </div>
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
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.home-container {
  max-width: 1200px;
  margin: 0 auto;
}

.section {
  margin-bottom: 40px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.more-link {
  font-size: 14px;
  color: #666;
  text-decoration: none;
}

.more-link:hover {
  color: #c20c0c;
}

.playlist-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 20px;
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
  padding: 8px;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.6));
  color: #fff;
  font-size: 12px;
}

.play-count {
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
}

.song-list {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}

.song-item {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.song-item:hover {
  background-color: #f5f5f5;
}

.song-index {
  width: 30px;
  text-align: center;
  font-size: 14px;
  color: #999;
}

.song-index.hot {
  color: #c20c0c;
  font-weight: 600;
}

.song-info {
  flex: 1;
  min-width: 0;
  padding: 0 10px;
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

.song-duration {
  width: 60px;
  text-align: right;
  font-size: 14px;
  color: #999;
}

.song-actions {
  width: 40px;
  text-align: right;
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

.song-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 20px;
}

.song-card {
  cursor: pointer;
  transition: transform 0.2s ease;
}

.song-card:hover {
  transform: translateY(-5px);
}

.song-cover-wrapper {
  position: relative;
  width: 100%;
  padding-bottom: 100%;
  border-radius: 4px;
  overflow: hidden;
}

.song-cover {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.play-icon {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 40px;
  height: 40px;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.song-card:hover .play-icon {
  opacity: 1;
}

.song-card-info {
  margin-top: 8px;
}

.song-card-name {
  font-size: 13px;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.song-card-artist {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
