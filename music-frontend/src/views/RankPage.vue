<template>
  <div class="rank-page-container">
    <div class="page-header">
      <h2 class="page-title">排行榜</h2>
    </div>
    
    <div class="rank-grid">
      <div 
        v-for="rank in rankLists" 
        :key="rank.id"
        class="rank-card"
        @click="goToRankDetail(rank)"
      >
        <div class="rank-card-header">
          <div class="rank-cover-wrapper">
            <img :src="rank.cover || defaultCover" class="rank-cover" alt="cover">
            <div class="rank-cover-overlay">
              <svg class="overlay-play-icon" viewBox="0 0 24 24">
                <path d="M8 5v14l11-7z" fill="currentColor"/>
              </svg>
            </div>
          </div>
          <div class="rank-info">
            <h4 class="rank-title">{{ rank.title }}</h4>
            <div class="rank-update">
              <svg class="update-icon" viewBox="0 0 24 24">
                <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm.5-13H11v6l5.25 3.15.75-1.23-4.5-2.67z" fill="currentColor"/>
              </svg>
              更新时间：{{ rank.updateTime || '-' }}
            </div>
          </div>
        </div>
        <div class="rank-songs-list">
          <div 
            v-for="(song, index) in rank.songs?.slice(0, 3) || []" 
            :key="song.id"
            class="rank-song-item"
          >
            <span class="rank-index" :class="{ 'top': index === 0, 'second': index === 1, 'third': index === 2 }">
              {{ index + 1 }}
            </span>
            <div class="rank-song-info">
              <span class="rank-song-name">{{ song.title }}</span>
              <span class="rank-song-artist">{{ song.artist }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="empty-state" v-if="!loading && rankLists.length === 0">
      <div class="empty-wrapper">
        <svg class="empty-icon" viewBox="0 0 24 24">
          <path d="M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zM9 17H7v-7h2v7zm4 0h-2V7h2v10zm4 0h-2v-4h2v4z" fill="currentColor"/>
        </svg>
        <span class="empty-text">暂无排行榜数据</span>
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
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getAllRankLists } from '../api/rank'

const router = useRouter()

const rankLists = ref([])
const loading = ref(true)

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgdmlld0JveD0iMCAwIDIwMCAyMDAiIGZpbGw9Im5vbmUiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+CjxyZWN0IHdpZHRoPSIyMDAiIGhlaWdodD0iMjAwIiBmaWxsPSIjMzMzIi8+Cjx0ZXh0IHg9IjEwMCIgeT0iMTIwIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjNjY2IiBmb250LXNpemU9IjQwIj7wn46WPC90ZXh0Pgo8L3N2Zz4='

const goToRankDetail = (rank) => {
  router.push(`/playlist/${rank.id}`)
}

const loadRankLists = async () => {
  loading.value = true
  try {
    const res = await getAllRankLists()
    rankLists.value = res.data || []
  } catch (error) {
    console.error('加载排行榜列表失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadRankLists()
})
</script>

<style scoped>
.rank-page-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.rank-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 24px;
}

.rank-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.rank-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

.rank-card-header {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.rank-cover-wrapper {
  position: relative;
  width: 100px;
  height: 100px;
  border-radius: 6px;
  overflow: hidden;
  flex-shrink: 0;
}

.rank-cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.rank-cover-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.rank-card:hover .rank-cover-overlay {
  opacity: 1;
}

.overlay-play-icon {
  width: 36px;
  height: 36px;
  color: #fff;
}

.rank-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.rank-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.rank-update {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #999;
}

.update-icon {
  width: 14px;
  height: 14px;
}

.rank-songs-list {
  padding: 0;
}

.rank-song-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
  gap: 12px;
}

.rank-index {
  width: 24px;
  text-align: center;
  font-size: 14px;
  font-weight: 500;
  color: #999;
  flex-shrink: 0;
}

.rank-index.top {
  color: #ec4141;
  font-weight: 700;
  font-size: 16px;
}

.rank-index.second {
  color: #ff9800;
  font-weight: 600;
}

.rank-index.third {
  color: #4caf50;
  font-weight: 600;
}

.rank-song-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.rank-song-name {
  font-size: 14px;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.rank-song-artist {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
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
  .rank-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .rank-card {
    padding: 16px;
  }
  
  .rank-cover-wrapper {
    width: 80px;
    height: 80px;
  }
}
</style>
