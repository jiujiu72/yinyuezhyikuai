<template>
  <div class="player" :class="{ 'player-expanded': isShowPlayer }">
    <div class="player-bar">
      <div class="player-left">
        <div class="player-cover" @click="toggleExpand">
          <img :src="currentSong?.cover || defaultCover" alt="cover" class="cover-img">
        </div>
        <div class="player-info">
          <div class="song-name">{{ currentSong?.title || '暂无播放' }}</div>
          <div class="artist-name">{{ currentSong?.artist || '-' }}</div>
        </div>
        <div class="player-actions" v-if="isLoggedIn">
          <span 
            class="action-btn like-btn" 
            :class="{ 'liked': currentSong?.isLiked }"
            @click="handleLike"
          >
            ❤️
          </span>
        </div>
      </div>
      
      <div class="player-center">
        <div class="player-controls">
          <span class="control-btn prev-btn" @click="playPrev">⏮️</span>
          <span class="control-btn play-btn" @click="togglePlay">
            {{ isPlaying ? '⏸️' : '▶️' }}
          </span>
          <span class="control-btn next-btn" @click="playNext">⏭️</span>
        </div>
        <div class="player-progress">
          <span class="current-time">{{ formatTime(currentTime) }}</span>
          <div class="progress-bar" @click="handleProgressClick">
            <div class="progress-bar-bg"></div>
            <div class="progress-bar-buffer" :style="{ width: bufferPercent + '%' }"></div>
            <div class="progress-bar-played" :style="{ width: playPercent + '%' }">
              <div class="progress-handle"></div>
            </div>
          </div>
          <span class="total-time">{{ formatTime(duration) }}</span>
        </div>
      </div>
      
      <div class="player-right">
        <div class="volume-control">
          <span class="volume-icon" @click="toggleMute">
            {{ isMuted ? '🔇' : '🔊' }}
          </span>
          <div class="volume-bar" @click="handleVolumeClick">
            <div class="volume-bar-bg"></div>
            <div class="volume-bar-level" :style="{ width: volume * 100 + '%' }">
              <div class="volume-handle"></div>
            </div>
          </div>
        </div>
        <div class="mode-control">
          <span class="mode-btn" @click="togglePlayMode" :title="playModeText">
            {{ playModeIcon }}
          </span>
        </div>
        <div class="playlist-btn" @click="toggleExpand">
          <span>📋</span>
          <span class="playlist-count">{{ playlist.length }}</span>
        </div>
      </div>
    </div>
    
    <div class="player-panel" v-show="isShowPlayer">
      <div class="panel-header">
        <div class="panel-title">播放列表</div>
        <div class="panel-actions">
          <span class="action-btn clear-btn" @click="clearPlaylist">清空列表</span>
          <span class="action-btn close-btn" @click="toggleExpand">✕</span>
        </div>
      </div>
      <div class="panel-body">
        <div 
          v-for="(song, index) in playlist" 
          :key="song.id"
          class="playlist-item"
          :class="{ 'playing': currentSong?.id === song.id }"
          @click="playSongFromList(song)"
        >
          <div class="item-index">
            <span v-if="currentSong?.id === song.id" class="playing-icon">🎵</span>
            <span v-else>{{ index + 1 }}</span>
          </div>
          <div class="item-info">
            <div class="item-name">{{ song.title }}</div>
            <div class="item-artist">{{ song.artist }}</div>
          </div>
          <div class="item-duration">{{ formatTime(song.duration) }}</div>
          <div class="item-actions" v-if="isLoggedIn">
            <span 
              class="action-btn item-like" 
              :class="{ 'liked': song.isLiked }"
              @click.stop="toggleSongLike(song, index)"
            >
              ❤️
            </span>
            <span class="action-btn item-remove" @click.stop="removeFromPlaylist(song, index)">🗑️</span>
          </div>
        </div>
        <div v-if="playlist.length === 0" class="empty-list">
          播放列表为空
        </div>
      </div>
    </div>
    
    <audio 
      ref="audioRef"
      :src="currentSongUrl"
      @timeupdate="handleTimeUpdate"
      @loadedmetadata="handleLoadedMetadata"
      @ended="handleSongEnded"
      @progress="handleProgress"
      @play="handlePlay"
      @pause="handlePause"
    ></audio>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import store from '../store'
import { toggleLike as apiToggleLike, addPlayHistory } from '../api/song'

const audioRef = ref(null)
const currentTime = ref(0)
const duration = ref(0)
const isMuted = ref(false)
const bufferPercent = ref(0)

const isLoggedIn = computed(() => !!localStorage.getItem('token'))
const currentSong = computed(() => store.state.currentSong)
const playlist = computed(() => store.state.playlist)
const isPlaying = computed(() => store.state.isPlaying)
const volume = computed(() => store.state.volume)
const playMode = computed(() => store.state.playMode)
const isShowPlayer = computed(() => store.state.isShowPlayer)

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDgiIGhlaWdodD0iNDgiIHZpZXdCb3g9IjAgMCA0OCA0OCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjQ4IiBoZWlnaHQ9IjQ4IiBmaWxsPSIjMzMzIi8+CjxjaXJjbGUgY3g9IjI0IiBjeT0iMjQiIHI9IjEyIiBmaWxsPSIjNjY2Ii8+Cjx0ZXh0IHg9IjI0IiB5PSIyOCIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZmlsbD0iIzk5OSIgZm9udC1zaXplPSIxNiI+8J+OljwvdGV4dD4KPC9zdmc+'

const currentSongUrl = computed(() => {
  if (currentSong.value?.url) {
    return currentSong.value.url
  }
  return ''
})

const playPercent = computed(() => {
  if (duration.value > 0) {
    return (currentTime.value / duration.value) * 100
  }
  return 0
})

const playModeText = computed(() => {
  const modeMap = {
    'list': '列表循环',
    'loop': '单曲循环',
    'random': '随机播放'
  }
  return modeMap[playMode.value] || '列表循环'
})

const playModeIcon = computed(() => {
  const iconMap = {
    'list': '🔁',
    'loop': '🔂',
    'random': '🔀'
  }
  return iconMap[playMode.value] || '🔁'
})

const formatTime = (seconds) => {
  if (!seconds || isNaN(seconds)) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const toggleExpand = () => {
  store.toggleShowPlayer()
}

const togglePlay = () => {
  if (!currentSong.value) {
    ElMessage.warning('请先选择一首歌曲')
    return
  }
  if (!currentSongUrl.value) {
    ElMessage.warning('暂无播放地址')
    return
  }
  if (audioRef.value) {
    if (isPlaying.value) {
      audioRef.value.pause()
    } else {
      audioRef.value.play()
    }
  }
}

const playPrev = () => {
  if (!store.getters.hasPrev.value) {
    ElMessage.warning('已经是第一首了')
    return
  }
  store.playPrev()
}

const playNext = () => {
  if (!store.getters.hasNext.value) {
    ElMessage.warning('已经是最后一首了')
    return
  }
  store.playNext()
}

const handleTimeUpdate = (e) => {
  currentTime.value = e.target.currentTime
  store.setCurrentTime(e.target.currentTime)
}

const handleLoadedMetadata = (e) => {
  duration.value = e.target.duration
  store.setDuration(e.target.duration)
}

const handleSongEnded = () => {
  if (playMode.value === 'loop') {
    audioRef.value.currentTime = 0
    audioRef.value.play()
  } else {
    store.playNext()
  }
}

const handleProgress = (e) => {
  if (audioRef.value && audioRef.value.buffered.length > 0) {
    bufferPercent.value = (audioRef.value.buffered.end(0) / audioRef.value.duration) * 100
  }
}

const handlePlay = () => {
  store.setPlaying(true)
  if (currentSong.value && isLoggedIn.value) {
    addPlayHistory(currentSong.value.id)
  }
}

const handlePause = () => {
  store.setPlaying(false)
}

const handleProgressClick = (e) => {
  if (!audioRef.value || !duration.value) return
  const rect = e.currentTarget.getBoundingClientRect()
  const percent = (e.clientX - rect.left) / rect.width
  audioRef.value.currentTime = percent * duration.value
}

const handleVolumeClick = (e) => {
  const rect = e.currentTarget.getBoundingClientRect()
  const percent = (e.clientX - rect.left) / rect.width
  const newVolume = Math.max(0, Math.min(1, percent))
  store.setVolume(newVolume)
  if (audioRef.value) {
    audioRef.value.volume = newVolume
  }
  if (newVolume > 0) {
    isMuted.value = false
  }
}

const toggleMute = () => {
  if (audioRef.value) {
    if (isMuted.value) {
      audioRef.value.volume = volume.value
      isMuted.value = false
    } else {
      audioRef.value.volume = 0
      isMuted.value = true
    }
  }
}

const togglePlayMode = () => {
  const mode = store.togglePlayMode()
  ElMessage.success(`已切换为${playModeText.value}`)
}

const handleLike = async () => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    return
  }
  if (!currentSong.value) return
  
  try {
    const res = await apiToggleLike(currentSong.value.id)
    currentSong.value.isLiked = res.data
    if (res.data) {
      ElMessage.success('已添加到喜欢的音乐')
    } else {
      ElMessage.success('已取消喜欢')
    }
  } catch (error) {
    console.error('切换喜欢状态失败:', error)
  }
}

const toggleSongLike = async (song, index) => {
  try {
    const res = await apiToggleLike(song.id)
    playlist.value[index].isLiked = res.data
    if (currentSong.value?.id === song.id) {
      currentSong.value.isLiked = res.data
    }
    if (res.data) {
      ElMessage.success('已添加到喜欢的音乐')
    } else {
      ElMessage.success('已取消喜欢')
    }
  } catch (error) {
    console.error('切换喜欢状态失败:', error)
  }
}

const playSongFromList = (song) => {
  store.playSong(song)
}

const removeFromPlaylist = (song, index) => {
  store.removeFromPlaylist(song.id)
  ElMessage.success('已从播放列表移除')
}

const clearPlaylist = () => {
  store.clearPlaylist()
  ElMessage.success('播放列表已清空')
}

watch(currentSong, (newSong) => {
  if (newSong && currentSongUrl.value && audioRef.value) {
    nextTick(() => {
      audioRef.value.load()
      audioRef.value.play().catch(() => {
        store.setPlaying(false)
      })
    })
  }
})

watch(volume, (newVolume) => {
  if (audioRef.value) {
    audioRef.value.volume = newVolume
  }
})

onMounted(() => {
  if (audioRef.value) {
    audioRef.value.volume = volume.value
  }
})
</script>

<style scoped>
.player {
  position: fixed;
  bottom: 0;
  left: 200px;
  right: 0;
  height: 53px;
  background-color: #2a2a2a;
  border-top: 1px solid #000;
  z-index: 101;
}

.player-expanded {
  height: 400px;
}

.player-bar {
  height: 53px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  border-bottom: 1px solid #1a1a1a;
}

.player-left {
  display: flex;
  align-items: center;
  width: 300px;
}

.player-cover {
  width: 34px;
  height: 34px;
  border-radius: 4px;
  overflow: hidden;
  cursor: pointer;
  position: relative;
}

.cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.player-info {
  margin-left: 12px;
  flex: 1;
  min-width: 0;
}

.song-name {
  font-size: 12px;
  color: #fff;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  cursor: pointer;
}

.artist-name {
  font-size: 12px;
  color: #9a9a9a;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-top: 2px;
  cursor: pointer;
}

.player-actions {
  margin-left: 12px;
}

.action-btn {
  cursor: pointer;
  color: #9a9a9a;
  transition: color 0.2s ease;
  font-size: 16px;
}

.action-btn:hover {
  color: #fff;
}

.like-btn.liked {
  color: #c20c0c;
}

.player-center {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
  max-width: 600px;
  padding: 0 20px;
}

.player-controls {
  display: flex;
  align-items: center;
  gap: 15px;
}

.control-btn {
  cursor: pointer;
  color: #9a9a9a;
  transition: color 0.2s ease;
  font-size: 18px;
}

.control-btn:hover {
  color: #fff;
}

.play-btn {
  font-size: 24px;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background-color: #333;
}

.player-progress {
  display: flex;
  align-items: center;
  width: 100%;
  margin-top: 4px;
  gap: 10px;
}

.current-time,
.total-time {
  font-size: 12px;
  color: #9a9a9a;
  width: 40px;
  text-align: center;
}

.progress-bar {
  flex: 1;
  height: 4px;
  position: relative;
  cursor: pointer;
}

.progress-bar-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: #1a1a1a;
  border-radius: 2px;
}

.progress-bar-buffer {
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
  background-color: #333;
  border-radius: 2px;
  transition: width 0.2s ease;
}

.progress-bar-played {
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
  background-color: #c20c0c;
  border-radius: 2px;
  transition: width 0.1s ease;
}

.progress-handle {
  position: absolute;
  right: -5px;
  top: 50%;
  transform: translateY(-50%);
  width: 10px;
  height: 10px;
  background-color: #fff;
  border-radius: 50%;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.progress-bar:hover .progress-handle {
  opacity: 1;
}

.player-right {
  display: flex;
  align-items: center;
  width: 200px;
  justify-content: flex-end;
  gap: 15px;
}

.volume-control {
  display: flex;
  align-items: center;
  gap: 8px;
}

.volume-icon {
  cursor: pointer;
  color: #9a9a9a;
  font-size: 16px;
  transition: color 0.2s ease;
}

.volume-icon:hover {
  color: #fff;
}

.volume-bar {
  width: 60px;
  height: 4px;
  position: relative;
  cursor: pointer;
}

.volume-bar-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: #1a1a1a;
  border-radius: 2px;
}

.volume-bar-level {
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
  background-color: #c20c0c;
  border-radius: 2px;
  transition: width 0.1s ease;
}

.volume-handle {
  position: absolute;
  right: -5px;
  top: 50%;
  transform: translateY(-50%);
  width: 10px;
  height: 10px;
  background-color: #fff;
  border-radius: 50%;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.volume-bar:hover .volume-handle {
  opacity: 1;
}

.mode-control,
.playlist-btn {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: #9a9a9a;
  transition: color 0.2s ease;
  font-size: 16px;
}

.mode-control:hover,
.playlist-btn:hover {
  color: #fff;
}

.playlist-btn {
  position: relative;
}

.playlist-count {
  position: absolute;
  top: -8px;
  right: -8px;
  background-color: #c20c0c;
  color: #fff;
  font-size: 10px;
  padding: 2px 5px;
  border-radius: 8px;
  min-width: 16px;
  text-align: center;
}

.player-panel {
  position: absolute;
  bottom: 53px;
  left: 0;
  right: 0;
  height: 347px;
  background-color: #2a2a2a;
  border-top: 1px solid #1a1a1a;
  display: flex;
  flex-direction: column;
}

.panel-header {
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  border-bottom: 1px solid #1a1a1a;
  background-color: #252525;
}

.panel-title {
  font-size: 14px;
  color: #fff;
  font-weight: 500;
}

.panel-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.clear-btn {
  font-size: 12px;
  color: #9a9a9a;
}

.clear-btn:hover {
  color: #fff;
}

.close-btn {
  font-size: 14px;
  color: #9a9a9a;
}

.close-btn:hover {
  color: #fff;
}

.panel-body {
  flex: 1;
  overflow-y: auto;
}

.playlist-item {
  display: flex;
  align-items: center;
  padding: 8px 20px;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.playlist-item:hover {
  background-color: #333;
}

.playlist-item.playing {
  background-color: #333;
}

.item-index {
  width: 30px;
  text-align: center;
  font-size: 12px;
  color: #666;
}

.playing-icon {
  color: #c20c0c;
}

.item-info {
  flex: 1;
  min-width: 0;
  padding: 0 10px;
}

.item-name {
  font-size: 12px;
  color: #fff;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.item-artist {
  font-size: 12px;
  color: #9a9a9a;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-top: 2px;
}

.item-duration {
  width: 60px;
  text-align: center;
  font-size: 12px;
  color: #666;
}

.item-actions {
  width: 60px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.playlist-item:hover .item-actions {
  opacity: 1;
}

.item-like.liked {
  color: #c20c0c;
}

.empty-list {
  text-align: center;
  padding: 60px 20px;
  color: #666;
  font-size: 14px;
}

audio {
  display: none;
}
</style>
