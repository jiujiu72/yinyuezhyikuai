<template>
  <div class="playlist-square-container">
    <div class="section">
      <div class="section-header">
        <div class="section-left">
          <h3 class="section-title">全部歌单</h3>
        </div>
        <div class="filter-bar">
          <div class="filter-tag" :class="{ active: typeFilter === '' }" @click="typeFilter = ''; loadPlaylists()">
            全部
          </div>
          <div class="filter-tag" :class="{ active: typeFilter === 1 }" @click="typeFilter = 1; loadPlaylists()">
            官方推荐
          </div>
          <div class="filter-tag" :class="{ active: typeFilter === 0 }" @click="typeFilter = 0; loadPlaylists()">
            用户创建
          </div>
        </div>
      </div>
      
      <div class="playlist-grid">
        <div 
          v-for="playlist in playlists" 
          :key="playlist.id"
          class="playlist-card"
          @click="goToPlaylistDetail(playlist.id)"
        >
          <div class="playlist-cover-wrapper">
            <img :src="playlist.cover || defaultCover" class="playlist-cover" alt="cover">
            <div class="playlist-overlay">
              <div class="overlay-play" @click.stop="playPlaylist(playlist)">
                <svg class="overlay-play-icon" viewBox="0 0 24 24">
                  <path d="M8 5v14l11-7z" fill="currentColor"/>
                </svg>
              </div>
              <div class="overlay-info">
                <div class="info-item">
                  <svg class="info-icon" viewBox="0 0 24 24">
                    <path d="M8 5v14l11-7z" fill="currentColor"/>
                  </svg>
                  <span>{{ formatCount(playlist.playCount) }}</span>
                </div>
              </div>
            </div>
          </div>
          <div class="playlist-title">{{ playlist.title }}</div>
          <div class="playlist-desc">{{ playlist.description || '暂无简介' }}</div>
        </div>
      </div>
      
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[20, 30, 50]"
          :total="total"
          layout="prev, pager, next"
          @size-change="loadPlaylists"
          @current-change="loadPlaylists"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getPlaylistsByPage } from '../api/playlist'

const router = useRouter()

const playlists = ref([])
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const typeFilter = ref('')

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgdmlld0JveD0iMCAwIDIwMCAyMDAiIGZpbGw9Im5vbmUiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+CjxyZWN0IHdpZHRoPSIyMDAiIGhlaWdodD0iMjAwIiBmaWxsPSIjMzMzIi8+Cjx0ZXh0IHg9IjEwMCIgeT0iMTIwIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjNjY2IiBmb250LXNpemU9IjQwIj7wn46WPC90ZXh0Pgo8L3N2Zz4='

const formatCount = (count) => {
  if (!count) return '0'
  if (count >= 100000000) {
    return (count / 100000000).toFixed(1) + '亿'
  } else if (count >= 10000) {
    return (count / 10000).toFixed(1) + '万'
  }
  return count.toString()
}

const goToPlaylistDetail = (playlistId) => {
  router.push(`/playlist/${playlistId}`)
}

const playPlaylist = (playlist) => {
  goToPlaylistDetail(playlist.id)
}

const loadPlaylists = async () => {
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value
    }
    
    if (typeFilter.value !== '') {
      params.type = typeFilter.value
    }
    
    const res = await getPlaylistsByPage(params)
    playlists.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('加载歌单列表失败:', error)
  }
}

onMounted(() => {
  loadPlaylists()
})
</script>

<style scoped>
.playlist-square-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.section {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.section-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.filter-bar {
  display: flex;
  gap: 8px;
}

.filter-tag {
  padding: 6px 16px;
  font-size: 13px;
  color: #666;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.filter-tag:hover {
  background: #f5f5f5;
}

.filter-tag.active {
  background: linear-gradient(135deg, #ec4141 0%, #c20c0c 100%);
  color: #fff;
}

.playlist-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 24px;
}

.playlist-card {
  cursor: pointer;
  transition: transform 0.2s ease;
}

.playlist-card:hover {
  transform: translateY(-4px);
}

.playlist-cover-wrapper {
  position: relative;
  width: 100%;
  padding-bottom: 100%;
  border-radius: 6px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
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
  inset: 0;
  background: linear-gradient(transparent 50%, rgba(0, 0, 0, 0.6));
  opacity: 0;
  transition: opacity 0.3s ease;
}

.playlist-card:hover .playlist-overlay {
  opacity: 1;
}

.overlay-play {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: rgba(236, 65, 65, 0.9);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.overlay-play:hover {
  transform: translate(-50%, -50%) scale(1.1);
  background: #ec4141;
}

.overlay-play-icon {
  width: 24px;
  height: 24px;
  color: #fff;
  margin-left: 2px;
}

.overlay-info {
  position: absolute;
  bottom: 8px;
  right: 10px;
  display: flex;
  align-items: center;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #fff;
}

.info-icon {
  width: 12px;
  height: 12px;
}

.playlist-title {
  margin-top: 10px;
  font-size: 14px;
  color: #333;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  font-weight: 500;
}

.playlist-desc {
  margin-top: 4px;
  font-size: 12px;
  color: #999;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.pagination-wrapper {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}

:deep(.el-pagination) {
  --el-pagination-button-bg-color: #fafafa;
  --el-pagination-button-border-color: #e8e8e8;
  --el-pagination-hover-color: #ec4141;
  --el-pagination-bg-color: #fafafa;
}

:deep(.el-pagination .el-pager li) {
  border-radius: 4px;
  min-width: 32px;
  height: 32px;
  line-height: 32px;
}

:deep(.el-pagination .el-pager li.is-active) {
  background: linear-gradient(135deg, #ec4141 0%, #c20c0c 100%);
  color: #fff;
}

:deep(.el-pagination .btn-prev),
:deep(.el-pagination .btn-next) {
  border-radius: 4px;
  min-width: 32px;
  height: 32px;
}

@media (max-width: 768px) {
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .playlist-grid {
    grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
    gap: 16px;
  }
}
</style>
