<template>
  <div class="rank-page-container">
    <div class="section">
      <div class="section-header">
        <h3 class="section-title">排行榜</h3>
      </div>
      
      <div class="rank-grid">
        <div 
          v-for="rank in rankLists" 
          :key="rank.id"
          class="rank-card"
          @click="goToRankDetail(rank)"
        >
          <div class="rank-header">
            <div class="rank-cover">
              <img :src="rank.cover || defaultCover" alt="cover">
            </div>
            <div class="rank-info">
              <h4 class="rank-title">{{ rank.title }}</h4>
              <div class="rank-update">更新时间：{{ rank.updateTime || '-' }}</div>
            </div>
          </div>
          <div class="rank-songs">
            <div 
              v-for="(song, index) in rank.songs?.slice(0, 3) || []" 
              :key="song.id"
              class="rank-song-item"
            >
              <span class="rank-song-index" :class="{ 'top': index === 0 }">{{ index + 1 }}</span>
              <span class="rank-song-name">{{ song.title }}</span>
              <span class="rank-song-artist">{{ song.artist }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="empty-state" v-if="!loading && rankLists.length === 0">
      <div class="empty-icon">📊</div>
      <div class="empty-text">暂无排行榜数据</div>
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
  max-width: 1200px;
  margin: 0 auto;
}

.section {
  margin-bottom: 40px;
}

.section-header {
  margin-bottom: 20px;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.rank-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 24px;
}

.rank-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.rank-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

.rank-header {
  display: flex;
  gap: 15px;
  margin-bottom: 15px;
}

.rank-cover {
  width: 100px;
  height: 100px;
  border-radius: 4px;
  overflow: hidden;
  flex-shrink: 0;
}

.rank-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.rank-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.rank-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
}

.rank-update {
  font-size: 12px;
  color: #999;
}

.rank-songs {
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
}

.rank-song-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
  font-size: 14px;
}

.rank-song-index {
  width: 24px;
  text-align: center;
  color: #999;
  font-weight: 500;
}

.rank-song-index.top {
  color: #c20c0c;
  font-weight: 600;
}

.rank-song-name {
  flex: 1;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.rank-song-artist {
  width: 100px;
  text-align: right;
  color: #999;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-left: 10px;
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
