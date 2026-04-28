<template>
  <div class="admin-dashboard">
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">{{ stats.userCount }}</div>
              <div class="stat-label">用户总数</div>
            </div>
            <div class="stat-icon user-icon">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path d="M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z"/>
              </svg>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">{{ stats.songCount }}</div>
              <div class="stat-label">歌曲总数</div>
            </div>
            <div class="stat-icon song-icon">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path d="M12 3v10.55c-.59-.34-1.27-.55-2-.55-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4V7h4V3h-6z"/>
              </svg>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">{{ stats.rankCount }}</div>
              <div class="stat-label">排行榜数</div>
            </div>
            <div class="stat-icon rank-icon">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path d="M7.5 21H2V9h5.5v12zm7.25-18h-5.5v18h5.5V3zM22 11h-5.5v10H22V11z"/>
              </svg>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">{{ stats.pendingReview }}</div>
              <div class="stat-label">待审核歌曲</div>
            </div>
            <div class="stat-icon review-icon">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path d="M14 2H6c-1.1 0-1.99.9-1.99 2L4 20c0 1.1.89 2 1.99 2H18c1.1 0 2-.9 2-2V8l-6-6zm2 16H8v-2h8v2zm0-4H8v-2h8v2zm-3-5V3.5L18.5 9H13z"/>
              </svg>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" class="content-cards">
      <el-col :span="12">
        <el-card shadow="hover" class="content-card">
          <template #header>
            <div class="card-header">
              <span>最近注册用户</span>
              <router-link to="/admin/user" class="view-more">查看全部</router-link>
            </div>
          </template>
          <el-table :data="recentUsers" v-loading="loading" style="width: 100%">
            <el-table-column prop="username" label="用户名" width="120" />
            <el-table-column prop="nickname" label="昵称" width="120" />
            <el-table-column prop="email" label="邮箱" />
            <el-table-column prop="role" label="角色" width="80">
              <template #default="{ row }">
                <el-tag :type="row.role === 1 ? 'danger' : 'primary'" size="small">
                  {{ row.role === 1 ? '管理员' : '普通用户' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card shadow="hover" class="content-card">
          <template #header>
            <div class="card-header">
              <span>热门歌曲</span>
              <router-link to="/admin/song" class="view-more">查看全部</router-link>
            </div>
          </template>
          <el-table :data="hotSongs" v-loading="loading" style="width: 100%">
            <el-table-column prop="title" label="歌曲名称" width="150" />
            <el-table-column prop="artist" label="歌手" width="120" />
            <el-table-column prop="playCount" label="播放量" width="100">
              <template #default="{ row }">
                {{ formatNumber(row.playCount) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAdminUserList, getAdminSongList, getAdminRankList } from '../../api/admin'

const loading = ref(false)

const stats = reactive({
  userCount: 0,
  songCount: 0,
  rankCount: 0,
  pendingReview: 0
})

const recentUsers = ref([])
const hotSongs = ref([])

const formatNumber = (num) => {
  if (num >= 100000000) {
    return (num / 100000000).toFixed(1) + '亿'
  } else if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万'
  }
  return num
}

const getStatusType = (status) => {
  switch (status) {
    case 0: return 'warning'
    case 1: return 'success'
    case 2: return 'danger'
    default: return 'info'
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 0: return '待审核'
    case 1: return '已通过'
    case 2: return '已拒绝'
    default: return '未知'
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const [userRes, songRes, rankRes] = await Promise.all([
      getAdminUserList({ page: 1, size: 1000 }),
      getAdminSongList({ page: 1, size: 1000 }),
      getAdminRankList()
    ])
    
    if (userRes.code === 200) {
      stats.userCount = userRes.data.total
      recentUsers.value = userRes.data.records.slice(0, 5)
    }
    
    if (songRes.code === 200) {
      stats.songCount = songRes.data.total
      stats.pendingReview = songRes.data.records.filter(s => s.status === 0).length
      hotSongs.value = [...songRes.data.records]
        .sort((a, b) => b.playCount - a.playCount)
        .slice(0, 5)
    }
    
    if (rankRes.code === 200) {
      stats.rankCount = rankRes.data.length
    }
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.admin-dashboard {
  padding: 0;
}

.stat-cards {
  margin-bottom: 24px;
}

.stat-card {
  border-radius: 12px;
  border: none;
}

.stat-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #999;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0.8;
}

.stat-icon svg {
  width: 32px;
  height: 32px;
  color: #fff;
}

.user-icon {
  background: linear-gradient(135deg, #4fc3f7 0%, #29b6f6 100%);
}

.song-icon {
  background: linear-gradient(135deg, #66bb6a 0%, #43a047 100%);
}

.rank-icon {
  background: linear-gradient(135deg, #ffa726 0%, #fb8c00 100%);
}

.review-icon {
  background: linear-gradient(135deg, #ef5350 0%, #e53935 100%);
}

.content-cards {
  margin-bottom: 0;
}

.content-card {
  border-radius: 12px;
  border: none;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  font-size: 16px;
  color: #1a1a2e;
}

.view-more {
  font-size: 14px;
  color: #4fc3f7;
  text-decoration: none;
  transition: color 0.2s ease;
}

.view-more:hover {
  color: #29b6f6;
}

:deep(.el-table th) {
  background-color: #fafafa;
  color: #666;
  font-weight: 500;
}
</style>
