<template>
  <div class="player" :class="{ 'player-expanded': isShowPlayer }">
    <div class="player-bar">
      <div class="player-left">
        <div class="player-cover" @click="toggleExpand">
          <img :src="currentSong?.cover || defaultCover" alt="cover" class="cover-img">
          <div class="cover-overlay">
            <svg class="expand-icon" viewBox="0 0 24 24">
              <path d="M19 19H5V5h7V3H5c-1.11 0-2 .9-2 2v14c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2v-7h-2v7zM14 3v2h3.59l-9.83 9.83 1.41 1.41L19 6.41V10h2V3h-7z" fill="currentColor"/>
            </svg>
          </div>
        </div>
        <div class="player-info">
          <div class="song-info-row">
            <span class="song-name" @click.stop="showSongDetail">{{ currentSong?.title || '暂无播放' }}</span>
            <span class="song-artist" @click.stop="showArtist">- {{ currentSong?.artist || '-' }}</span>
          </div>
        </div>
        <div class="player-actions" v-if="isLoggedIn">
          <button 
            class="action-btn like-btn" 
            :class="{ 'liked': currentSong?.isLiked }"
            @click="handleLike"
            :title="currentSong?.isLiked ? '取消喜欢' : '添加到喜欢'"
          >
            <svg class="btn-icon" viewBox="0 0 24 24">
              <path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z" fill="currentColor"/>
            </svg>
          </button>
        </div>
      </div>
      
      <div class="player-center">
        <div class="player-controls">
          <button class="control-btn order-btn" title="播放模式">
            <svg class="btn-icon" viewBox="0 0 24 24">
              <path v-if="playMode === 'list'" d="M3 13h2v-2H3v2zm0 4h2v-2H3v2zm0-8h2V7H3v2zm4 4h14v-2H7v2zm0 4h14v-2H7v2zM7 7v2h14V7H7z" fill="currentColor"/>
              <path v-else-if="playMode === 'loop'" d="M12 4V1L8 5l4 4V6c3.31 0 6 2.69 6 6 0 1.01-.25 1.97-.7 2.8l1.46 1.46C19.54 15.03 20 13.57 20 12c0-4.42-3.58-8-8-8zm0 14c-3.31 0-6-2.69-6-6 0-1.01.25-1.97.7-2.8L5.24 7.74C4.46 8.97 4 10.43 4 12c0 4.42 3.58 8 8 8v3l4-4-4-4v3z" fill="currentColor"/>
              <path v-else d="M10.59 9.17L5.41 4 4 5.41l5.17 5.17 1.42-1.41zM14.5 4l2.04 2.04L4 18.59 5.41 20 17.96 7.46 20 9.5V4h-5.5zm.33 9.41l-1.41 1.41 3.13 3.13L14.5 20H20v-5.5l-2.04 2.04-3.13-3.13z" fill="currentColor"/>
            </svg>
          </button>
          <button class="control-btn prev-btn" @click="playPrev" title="上一首">
            <svg class="btn-icon" viewBox="0 0 24 24">
              <path d="M6 6h2v12H6zm3.5 6l8.5 6V6z" fill="currentColor"/>
            </svg>
          </button>
          <button class="control-btn play-btn" @click="togglePlay" :title="isPlaying ? '暂停' : '播放'">
            <svg v-if="!isPlaying" class="btn-icon" viewBox="0 0 24 24">
              <path d="M8 5v14l11-7z" fill="currentColor"/>
            </svg>
            <svg v-else class="btn-icon" viewBox="0 0 24 24">
              <path d="M6 19h4V5H6v14zm8-14v14h4V5h-4z" fill="currentColor"/>
            </svg>
          </button>
          <button class="control-btn next-btn" @click="playNext" title="下一首">
            <svg class="btn-icon" viewBox="0 0 24 24">
              <path d="M6 18l8.5-6L6 6v12zM16 6v12h2V6h-2z" fill="currentColor"/>
            </svg>
          </button>
          <button class="control-btn playlist-toggle-btn" @click="toggleExpand" :title="isShowPlayer ? '收起播放列表' : '展开播放列表'">
            <svg class="btn-icon" viewBox="0 0 24 24">
              <path d="M4 10h12v2H4zm0-4h12v2H4zm0 8h8v2H4zm10 0v6l5-3z" fill="currentColor"/>
            </svg>
          </button>
        </div>
        <div class="player-progress">
          <div class="progress-bar" ref="progressBarRef" @mousedown="startDragging" @click="handleProgressClick">
            <div class="progress-bg"></div>
            <div class="progress-buffer" :style="{ width: bufferPercent + '%' }"></div>
            <div class="progress-played" :style="{ width: playPercent + '%' }">
              <div class="progress-thumb"></div>
            </div>
          </div>
          <div class="progress-time">
            <span class="current-time">{{ formatTime(currentTime) }}</span>
            <span class="separator"> / </span>
            <span class="total-time">{{ formatTime(duration) }}</span>
          </div>
        </div>
      </div>
      
      <div class="player-right">
        <div class="volume-control">
          <button class="volume-btn" @click="toggleMute" :title="isMuted ? '取消静音' : '静音'">
            <svg class="btn-icon" viewBox="0 0 24 24">
              <path v-if="isMuted || volume === 0" d="M16.5 12c0-1.77-1.02-3.29-2.5-4.03v2.21l2.45 2.45c.03-.2.05-.41.05-.63zm2.5 0c0 .94-.2 1.82-.54 2.64l1.51 1.51C20.63 14.91 21 13.5 21 12c0-4.28-2.99-7.86-7-8.77v2.06c2.89.86 5 3.54 5 6.71zM4.27 3L3 4.27 7.73 9H3v6h4l5 5v-6.73l4.25 4.25c-.67.52-1.42.93-2.25 1.18v2.06c1.38-.31 2.63-.95 3.69-1.81L19.73 21 21 19.73l-9-9L4.27 3zM12 4L9.91 6.09 12 8.18V4z" fill="currentColor"/>
              <path v-else-if="volume < 0.5" d="M18.5 12c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02zM5 9v6h4l5 5V4L9 9H5z" fill="currentColor"/>
              <path v-else d="M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02zM14 3.23v2.06c2.89.86 5 3.54 5 6.71s-2.11 5.85-5 6.71v2.06c4.01-.91 7-4.49 7-8.77s-2.99-7.86-7-8.77z" fill="currentColor"/>
            </svg>
          </button>
          <div class="volume-slider" @click="handleVolumeClick">
            <div class="volume-bg"></div>
            <div class="volume-level" :style="{ width: volume * 100 + '%' }">
              <div class="volume-thumb"></div>
            </div>
          </div>
        </div>
        <button class="playlist-count-btn" @click="toggleExpand">
          <span class="count">{{ playlist.length }}</span>
        </button>
      </div>
    </div>
    
    <div class="player-panel" v-show="isShowPlayer">
      <div class="panel-header">
        <div class="panel-tabs">
          <button class="tab-btn active">播放列表</button>
        </div>
        <div class="panel-actions">
          <button class="clear-btn" @click="clearPlaylist" v-if="playlist.length > 0">
            <svg class="btn-icon" viewBox="0 0 24 24">
              <path d="M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z" fill="currentColor"/>
            </svg>
            <span>清空</span>
          </button>
          <button class="close-btn" @click="toggleExpand">
            <svg class="btn-icon" viewBox="0 0 24 24">
              <path d="M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z" fill="currentColor"/>
            </svg>
          </button>
        </div>
      </div>
      <div class="panel-body">
        <div class="playlist-items" v-if="playlist.length > 0">
          <div 
            v-for="(song, index) in playlist" 
            :key="song.id"
            class="playlist-item"
            :class="{ 'playing': currentSong?.id === song.id }"
            @click="playSongFromList(song)"
          >
            <div class="item-order">
              <span v-if="currentSong?.id === song.id" class="playing-badge">
                <svg class="playing-wave" viewBox="0 0 24 24">
                  <path d="M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02z" fill="currentColor"/>
                </svg>
              </span>
              <span v-else>{{ index + 1 }}</span>
            </div>
            <div class="item-info">
              <span class="item-title">{{ song.title }}</span>
              <span class="item-artist">{{ song.artist }}</span>
            </div>
            <div class="item-duration">{{ formatTime(song.duration) }}</div>
            <div class="item-actions">
              <button 
                class="item-btn like-btn" 
                :class="{ 'liked': song.isLiked }"
                @click.stop="toggleSongLike(song, index)"
              >
                <svg class="btn-icon" viewBox="0 0 24 24">
                  <path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z" fill="currentColor"/>
                </svg>
              </button>
              <button class="item-btn remove-btn" @click.stop="removeFromPlaylist(song, index)">
                <svg class="btn-icon" viewBox="0 0 24 24">
                  <path d="M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z" fill="currentColor"/>
                </svg>
              </button>
            </div>
          </div>
        </div>
        <div class="empty-playlist" v-else>
          <svg class="empty-icon" viewBox="0 0 24 24">
            <path d="M12 3v10.55c-.59-.34-1.27-.55-2-.55-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4V7h4V3h-6z" fill="currentColor"/>
          </svg>
          <p class="empty-text">播放列表为空</p>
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
const progressBarRef = ref(null)
const currentTime = ref(0)
const duration = ref(0)
const isMuted = ref(false)
const bufferPercent = ref(0)
const isDragging = ref(false)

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

const formatTime = (seconds) => {
  if (!seconds || isNaN(seconds)) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const toggleExpand = () => {
  store.toggleShowPlayer()
}

const showSongDetail = () => {
  console.log('歌曲详情:', currentSong.value)
}

const showArtist = () => {
  console.log('歌手详情:', currentSong.value?.artist)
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
  if (!isDragging.value) {
    currentTime.value = e.target.currentTime
    store.setCurrentTime(e.target.currentTime)
  }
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

const startDragging = () => {
  isDragging.value = true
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
  const modeText = {
    'list': '列表循环',
    'loop': '单曲循环',
    'random': '随机播放'
  }
  ElMessage.success(`已切换为${modeText[mode]}`)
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
  height: 70px;
  background: linear-gradient(180deg, #2a2a2a 0%, #252525 100%);
  border-top: 1px solid #1a1a1a;
  z-index: 1001;
}

.player-expanded {
  height: 420px;
}

.player-bar {
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  position: relative;
  z-index: 2;
}

.player-left {
  display: flex;
  align-items: center;
  min-width: 0;
  width: 280px;
}

.player-cover {
  width: 52px;
  height: 52px;
  border-radius: 4px;
  overflow: hidden;
  cursor: pointer;
  position: relative;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
}

.cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.player-cover:hover .cover-overlay {
  opacity: 1;
}

.expand-icon {
  width: 20px;
  height: 20px;
  color: #fff;
}

.player-info {
  margin-left: 12px;
  min-width: 0;
  flex: 1;
}

.song-info-row {
  display: flex;
  align-items: center;
  gap: 6px;
  white-space: nowrap;
  overflow: hidden;
}

.song-name {
  font-size: 14px;
  color: #fff;
  cursor: pointer;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  transition: color 0.2s ease;
}

.song-name:hover {
  color: #ec4141;
}

.song-artist {
  font-size: 12px;
  color: #999;
  cursor: pointer;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  transition: color 0.2s ease;
}

.song-artist:hover {
  color: #ccc;
}

.player-actions {
  margin-left: 16px;
  flex-shrink: 0;
}

.action-btn {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  transition: all 0.2s ease;
  border-radius: 50%;
}

.action-btn:hover {
  color: #ccc;
  background: rgba(255, 255, 255, 0.1);
}

.like-btn.liked {
  color: #ec4141;
}

.btn-icon {
  width: 16px;
  height: 16px;
}

.player-center {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
  max-width: 700px;
  padding: 0 20px;
}

.player-controls {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 4px;
}

.control-btn {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  transition: all 0.2s ease;
  border-radius: 50%;
}

.control-btn:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.1);
}

.control-btn.play-btn {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.control-btn.play-btn:hover {
  background: rgba(255, 255, 255, 0.15);
}

.control-btn.play-btn .btn-icon {
  width: 18px;
  height: 18px;
  color: #fff;
}

.player-progress {
  display: flex;
  align-items: center;
  width: 100%;
  gap: 12px;
}

.progress-bar {
  flex: 1;
  height: 4px;
  position: relative;
  cursor: pointer;
  border-radius: 2px;
}

.progress-bg {
  position: absolute;
  inset: 0;
  background: #444;
  border-radius: 2px;
}

.progress-buffer {
  position: absolute;
  inset: 0;
  background: #666;
  border-radius: 2px;
  transition: width 0.2s ease;
}

.progress-played {
  position: absolute;
  inset: 0;
  background: #ec4141;
  border-radius: 2px;
  transition: width 0.1s linear;
}

.progress-thumb {
  position: absolute;
  right: -5px;
  top: 50%;
  transform: translateY(-50%);
  width: 10px;
  height: 10px;
  background: #fff;
  border-radius: 50%;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.3);
  opacity: 0;
  transition: opacity 0.2s ease;
}

.progress-bar:hover .progress-thumb {
  opacity: 1;
}

.progress-time {
  display: flex;
  align-items: center;
  font-size: 12px;
  color: #999;
  min-width: 80px;
  justify-content: flex-end;
}

.current-time {
  color: #ccc;
}

.separator {
  margin: 0 2px;
}

.player-right {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 16px;
  width: 180px;
}

.volume-control {
  display: flex;
  align-items: center;
  gap: 8px;
}

.volume-btn {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  transition: all 0.2s ease;
  border-radius: 50%;
}

.volume-btn:hover {
  color: #ccc;
  background: rgba(255, 255, 255, 0.1);
}

.volume-slider {
  width: 70px;
  height: 4px;
  position: relative;
  cursor: pointer;
  border-radius: 2px;
}

.volume-bg {
  position: absolute;
  inset: 0;
  background: #444;
  border-radius: 2px;
}

.volume-level {
  position: absolute;
  inset: 0;
  background: #ec4141;
  border-radius: 2px;
  transition: width 0.1s linear;
}

.volume-thumb {
  position: absolute;
  right: -5px;
  top: 50%;
  transform: translateY(-50%);
  width: 10px;
  height: 10px;
  background: #fff;
  border-radius: 50%;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.3);
  opacity: 0;
  transition: opacity 0.2s ease;
}

.volume-slider:hover .volume-thumb {
  opacity: 1;
}

.playlist-count-btn {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.playlist-count-btn:hover {
  background: rgba(255, 255, 255, 0.15);
}

.count {
  font-size: 12px;
  color: #ccc;
  font-weight: 500;
}

.player-panel {
  position: absolute;
  bottom: 70px;
  left: 0;
  right: 0;
  height: 350px;
  background: #252525;
  border-top: 1px solid #1a1a1a;
  display: flex;
  flex-direction: column;
}

.panel-header {
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: #2a2a2a;
  border-bottom: 1px solid #1a1a1a;
}

.panel-tabs {
  display: flex;
  gap: 20px;
}

.tab-btn {
  font-size: 14px;
  color: #999;
  padding: 0 4px;
  border-bottom: 2px solid transparent;
  transition: all 0.2s ease;
}

.tab-btn.active {
  color: #fff;
  border-bottom-color: #ec4141;
}

.panel-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.clear-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #999;
  transition: color 0.2s ease;
}

.clear-btn:hover {
  color: #ccc;
}

.clear-btn .btn-icon {
  width: 14px;
  height: 14px;
}

.close-btn {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  transition: all 0.2s ease;
  border-radius: 4px;
}

.close-btn:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.1);
}

.close-btn .btn-icon {
  width: 16px;
  height: 16px;
}

.panel-body {
  flex: 1;
  overflow-y: auto;
  padding: 0;
}

.playlist-items {
  display: flex;
  flex-direction: column;
}

.playlist-item {
  display: flex;
  align-items: center;
  height: 36px;
  padding: 0 24px;
  cursor: pointer;
  transition: all 0.15s ease;
}

.playlist-item:hover {
  background: rgba(255, 255, 255, 0.05);
}

.playlist-item.playing {
  background: rgba(255, 255, 255, 0.08);
}

.item-order {
  width: 36px;
  text-align: center;
  font-size: 12px;
  color: #666;
  flex-shrink: 0;
}

.playing-badge {
  display: flex;
  align-items: center;
  justify-content: center;
}

.playing-wave {
  width: 14px;
  height: 14px;
  color: #ec4141;
  animation: wave 1s ease-in-out infinite;
}

@keyframes wave {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

.item-info {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
}

.item-title {
  font-size: 13px;
  color: #ccc;
  max-width: 200px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.playlist-item.playing .item-title {
  color: #ec4141;
}

.item-artist {
  font-size: 12px;
  color: #666;
  max-width: 120px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.item-duration {
  width: 60px;
  text-align: right;
  font-size: 12px;
  color: #666;
  flex-shrink: 0;
}

.item-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 60px;
  justify-content: flex-end;
  opacity: 0;
  transition: opacity 0.2s ease;
  flex-shrink: 0;
}

.playlist-item:hover .item-actions {
  opacity: 1;
}

.item-btn {
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #666;
  transition: all 0.15s ease;
  border-radius: 50%;
}

.item-btn:hover {
  color: #ccc;
  background: rgba(255, 255, 255, 0.1);
}

.like-btn.liked {
  color: #ec4141;
}

.empty-playlist {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #666;
}

.empty-icon {
  width: 64px;
  height: 64px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-text {
  font-size: 14px;
}

audio {
  display: none;
}

.panel-body::-webkit-scrollbar {
  width: 6px;
}

.panel-body::-webkit-scrollbar-track {
  background: #2a2a2a;
}

.panel-body::-webkit-scrollbar-thumb {
  background: #444;
  border-radius: 3px;
}

.panel-body::-webkit-scrollbar-thumb:hover {
  background: #555;
}
</style>
