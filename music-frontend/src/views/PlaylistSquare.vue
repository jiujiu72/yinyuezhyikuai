<template>
  <div class="playlist-square-container">
    <div class="section">
      <div class="section-header">
        <h3 class="section-title">全部歌单</h3>
        <div class="filter-bar">
          <el-select v-model="typeFilter" placeholder="选择类型" @change="loadPlaylists">
            <el-option label="全部" value="" />
            <el-option label="官方推荐" :value="1" />
            <el-option label="用户创建" :value="0" />
          </el-select>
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
              <span class="play-count">🎵 {{ formatCount(playlist.playCount) }}</span>
              <span class="collect-count">⭐ {{ formatCount(playlist.collectCount) }}</span>
            </div>
          </div>
          <div class="playlist-title">{{ playlist.title }}</div>
          <div class="playlist-desc">{{ playlist.description }}</div>
        </div>
      </div>
      
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[20, 30, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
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

.filter-bar {
  display: flex;
  gap: 10px;
}

.playlist-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 24px;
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
  padding: 8px 12px;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.7));
  color: #fff;
  font-size: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.play-count,
.collect-count {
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
  font-weight: 500;
}

.playlist-desc {
  margin-top: 4px;
  font-size: 12px;
  color: #999;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.pagination-wrapper {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}
</style>
