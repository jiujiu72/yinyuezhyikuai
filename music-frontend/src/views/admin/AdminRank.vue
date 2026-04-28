<template>
  <div class="admin-rank">
    <el-card shadow="never" class="action-card">
      <div class="action-bar">
        <span class="page-desc">管理音乐平台的排行榜榜单</span>
        <el-button type="success" @click="handleAddRank">新增排行榜</el-button>
      </div>
    </el-card>
    
    <el-row :gutter="20">
      <el-col :span="8" v-for="rank in rankList" :key="rank.id">
        <el-card shadow="hover" class="rank-card">
          <template #header>
            <div class="rank-header">
              <el-avatar :size="48" :src="rank.cover || defaultCover" class="rank-cover" />
              <div class="rank-info">
                <h3 class="rank-title">{{ rank.title }}</h3>
                <p class="rank-type">{{ getTypeText(rank.type) }}</p>
              </div>
            </div>
          </template>
          
          <div class="rank-desc">
            {{ rank.description || '暂无描述' }}
          </div>
          
          <div class="rank-actions">
            <el-button type="primary" size="small" @click="handleViewRank(rank)">管理</el-button>
            <el-button type="warning" size="small" @click="handleEditRank(rank)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDeleteRank(rank)">删除</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog
      v-model="rankDialogVisible"
      :title="rankDialogTitle"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="rankFormRef"
        :model="rankForm"
        :rules="rankRules"
        label-width="80px"
      >
        <el-form-item label="名称" prop="title">
          <el-input v-model="rankForm.title" placeholder="请输入排行榜名称" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-input v-model="rankForm.type" placeholder="请输入类型标识（如：hot, new）" />
          <div class="form-tip">用于前端识别排行榜类型，如hot-热歌榜，new-新歌榜</div>
        </el-form-item>
        <el-form-item label="封面">
          <el-upload
            :action="uploadCoverUrl"
            :headers="uploadHeaders"
            :on-success="handleCoverUploadSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeCoverUpload"
            :limit="1"
            list-type="picture-card"
            accept="image/*"
          >
            <el-icon v-if="!rankForm.cover"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="rankForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入排行榜描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rankDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitRank" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog
      v-model="detailDialogVisible"
      :title="currentRank?.title || '排行榜详情'"
      width="900px"
      :close-on-click-modal="false"
    >
      <div class="detail-toolbar">
        <el-button type="success" size="small" @click="handleAddSongToRank">添加歌曲</el-button>
        <el-button type="primary" size="small" @click="handleRefreshRank">刷新排行榜</el-button>
      </div>
      
      <el-table
        :data="rankSongs"
        v-loading="detailLoading"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="rankNum" label="排名" width="80">
          <template #default="{ row }">
            <div class="rank-badge" :class="getRankClass(row.rankNum)">
              {{ row.rankNum }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="cover" label="封面" width="70">
          <template #default="{ row }">
            <el-image
              :src="row.cover || defaultCover"
              fit="cover"
              class="song-cover-small"
            />
          </template>
        </el-table-column>
        <el-table-column prop="title" label="歌曲名称" min-width="150" />
        <el-table-column prop="artist" label="歌手" width="120" />
        <el-table-column prop="score" label="分数" width="100" />
        <el-table-column label="调整排名" width="200">
          <template #default="{ row }">
            <el-input-number
              v-model="row.rankNum"
              :min="1"
              size="small"
              style="width: 100px"
              @change="handleRankChange(row)"
            />
            <el-button type="primary" size="small" @click="handleSaveRankChange(row)">保存</el-button>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="danger" size="small" @click="handleRemoveSongFromRank(row)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
    
    <el-dialog
      v-model="addSongDialogVisible"
      title="添加歌曲到排行榜"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="搜索">
          <el-input
            v-model="searchForm.keyword"
            placeholder="歌曲名/歌手"
            clearable
            @keyup.enter="handleSearchSongs"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearchSongs">搜索</el-button>
        </el-form-item>
      </el-form>
      
      <el-table
        :data="availableSongs"
        v-loading="searchLoading"
        stripe
        style="width: 100%"
        height="400"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="title" label="歌曲名称" min-width="150" />
        <el-table-column prop="artist" label="歌手" width="120" />
        <el-table-column prop="album" label="专辑" width="120" />
      </el-table>
      
      <el-pagination
        v-model:current-page="searchPagination.page"
        v-model:page-size="searchPagination.size"
        :page-sizes="[10, 20]"
        :total="searchPagination.total"
        layout="total, prev, pager, next"
        @size-change="handleSearchSizeChange"
        @current-change="handleSearchCurrentChange"
        style="margin-top: 20px; justify-content: center"
      />
      
      <template #footer>
        <span class="add-rank-form">
          <el-form-item label="排名">
            <el-input-number v-model="newSongRank" :min="1" />
          </el-form-item>
          <el-form-item label="分数">
            <el-input-number v-model="newSongScore" :min="0" />
          </el-form-item>
        </span>
        <el-button @click="addSongDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmAddSong" :loading="addingSong">添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getAdminRankList,
  getAdminRankById,
  addAdminRank,
  updateAdminRank,
  deleteAdminRank,
  addSongToRank,
  updateRankSong,
  removeSongFromRank,
  refreshRankList,
  getAdminSongList
} from '../../api/admin'

const loading = ref(false)
const submitting = ref(false)
const detailLoading = ref(false)
const searchLoading = ref(false)
const addingSong = ref(false)

const rankDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const addSongDialogVisible = ref(false)

const isAddRank = ref(true)
const rankDialogTitle = ref('新增排行榜')
const rankFormRef = ref(null)

const defaultCover = 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg'

const rankList = ref([])
const currentRank = ref(null)
const rankSongs = ref([])
const availableSongs = ref([])
const selectedSongs = ref([])

const rankForm = reactive({
  id: null,
  title: '',
  type: '',
  cover: '',
  description: ''
})

const searchForm = reactive({
  keyword: ''
})

const searchPagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const newSongRank = ref(1)
const newSongScore = ref(0)

const rankRules = {
  title: [
    { required: true, message: '请输入排行榜名称', trigger: 'blur' },
    { max: 200, message: '名称长度不能超过200个字符', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请输入类型标识', trigger: 'blur' },
    { max: 50, message: '类型长度不能超过50个字符', trigger: 'blur' }
  ]
}

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('adminToken')}`
}))

const uploadCoverUrl = computed(() => {
  const baseUrl = import.meta.env.VITE_API_BASE_URL || ''
  return `${baseUrl}/api/admin/song/cover/upload`
})

const getTypeText = (type) => {
  const typeMap = {
    'hot': '热歌榜',
    'new': '新歌榜',
    'original': '原创榜',
    'soar': '飙升榜'
  }
  return typeMap[type] || type
}

const getRankClass = (rankNum) => {
  if (rankNum === 1) return 'rank-first'
  if (rankNum === 2) return 'rank-second'
  if (rankNum === 3) return 'rank-third'
  return ''
}

const loadRankList = async () => {
  loading.value = true
  try {
    const res = await getAdminRankList()
    if (res.code === 200) {
      rankList.value = res.data
    }
  } catch (error) {
    console.error('加载排行榜列表失败:', error)
    ElMessage.error('加载排行榜列表失败')
  } finally {
    loading.value = false
  }
}

const handleAddRank = () => {
  isAddRank.value = true
  rankDialogTitle.value = '新增排行榜'
  rankForm.id = null
  rankForm.title = ''
  rankForm.type = ''
  rankForm.cover = ''
  rankForm.description = ''
  rankDialogVisible.value = true
}

const handleEditRank = (rank) => {
  isAddRank.value = false
  rankDialogTitle.value = '编辑排行榜'
  rankForm.id = rank.id
  rankForm.title = rank.title
  rankForm.type = rank.type
  rankForm.cover = rank.cover || ''
  rankForm.description = rank.description || ''
  rankDialogVisible.value = true
}

const beforeCoverUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('请选择图片文件')
    return false
  }
  
  const maxSize = 5 * 1024 * 1024
  if (file.size > maxSize) {
    ElMessage.error('文件大小不能超过5MB')
    return false
  }
  
  return true
}

const handleCoverUploadSuccess = (response) => {
  if (response.code === 200) {
    rankForm.cover = response.data
    ElMessage.success('封面上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

const handleUploadError = (error) => {
  console.error('上传失败:', error)
  ElMessage.error('上传失败')
}

const handleSubmitRank = async () => {
  const valid = await rankFormRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    let res
    if (isAddRank.value) {
      res = await addAdminRank(rankForm)
    } else {
      res = await updateAdminRank(rankForm.id, rankForm)
    }
    
    if (res.code === 200) {
      ElMessage.success(isAddRank.value ? '新增排行榜成功' : '更新排行榜成功')
      rankDialogVisible.value = false
      loadRankList()
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error('操作失败')
  } finally {
    submitting.value = false
  }
}

const handleDeleteRank = async (rank) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除排行榜 "${rank.title}" 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const res = await deleteAdminRank(rank.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadRankList()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleViewRank = async (rank) => {
  currentRank.value = rank
  detailLoading.value = true
  try {
    const res = await getAdminRankById(rank.id)
    if (res.code === 200) {
      rankSongs.value = res.data.songs || []
      detailDialogVisible.value = true
    }
  } catch (error) {
    console.error('加载排行榜详情失败:', error)
    ElMessage.error('加载排行榜详情失败')
  } finally {
    detailLoading.value = false
  }
}

const handleRefreshRank = async () => {
  try {
    const res = await refreshRankList(currentRank.value.id)
    if (res.code === 200) {
      ElMessage.success('排行榜已刷新')
      handleViewRank(currentRank.value)
    } else {
      ElMessage.error(res.message || '刷新失败')
    }
  } catch (error) {
    console.error('刷新排行榜失败:', error)
    ElMessage.error('刷新失败')
  }
}

const handleAddSongToRank = () => {
  searchForm.keyword = ''
  searchPagination.page = 1
  searchPagination.total = 0
  availableSongs.value = []
  newSongRank.value = rankSongs.value.length + 1
  newSongScore.value = 0
  addSongDialogVisible.value = true
  handleSearchSongs()
}

const handleSearchSongs = async () => {
  searchLoading.value = true
  try {
    const res = await getAdminSongList({
      page: searchPagination.page,
      size: searchPagination.size,
      keyword: searchForm.keyword || undefined,
      status: 1
    })
    if (res.code === 200) {
      const existingSongIds = rankSongs.value.map(s => s.id)
      availableSongs.value = res.data.records.filter(s => !existingSongIds.includes(s.id))
      searchPagination.total = res.data.total
    }
  } catch (error) {
    console.error('搜索歌曲失败:', error)
    ElMessage.error('搜索歌曲失败')
  } finally {
    searchLoading.value = false
  }
}

const handleSearchSizeChange = (size) => {
  searchPagination.size = size
  handleSearchSongs()
}

const handleSearchCurrentChange = (page) => {
  searchPagination.page = page
  handleSearchSongs()
}

const handleConfirmAddSong = async () => {
  if (availableSongs.value.length === 0) {
    ElMessage.warning('请先搜索并选择要添加的歌曲')
    return
  }
  
  addingSong.value = true
  try {
    let successCount = 0
    for (const song of availableSongs.value) {
      try {
        const res = await addSongToRank({
          rankListId: currentRank.value.id,
          songId: song.id,
          rankNum: newSongRank.value,
          score: newSongScore.value
        })
        if (res.code === 200) {
          successCount++
        }
      } catch (e) {
        console.error('添加歌曲失败:', e)
      }
    }
    
    if (successCount > 0) {
      ElMessage.success(`成功添加 ${successCount} 首歌曲`)
      addSongDialogVisible.value = false
      handleViewRank(currentRank.value)
    } else {
      ElMessage.error('添加歌曲失败')
    }
  } catch (error) {
    console.error('添加歌曲失败:', error)
    ElMessage.error('添加歌曲失败')
  } finally {
    addingSong.value = false
  }
}

const handleRankChange = (row) => {
  // 仅更新临时数据，不立即保存
}

const handleSaveRankChange = async (row) => {
  try {
    const res = await updateRankSong({
      rankListId: currentRank.value.id,
      songId: row.id,
      rankNum: row.rankNum,
      score: row.score
    })
    if (res.code === 200) {
      ElMessage.success('排名已更新')
      handleViewRank(currentRank.value)
    } else {
      ElMessage.error(res.message || '更新失败')
    }
  } catch (error) {
    console.error('更新排名失败:', error)
    ElMessage.error('更新失败')
  }
}

const handleRemoveSongFromRank = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要将歌曲 "${row.title}" 从排行榜中移除吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const res = await removeSongFromRank(currentRank.value.id, row.id)
    if (res.code === 200) {
      ElMessage.success('已从排行榜移除')
      handleViewRank(currentRank.value)
    } else {
      ElMessage.error(res.message || '移除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('移除歌曲失败:', error)
    }
  }
}

onMounted(() => {
  loadRankList()
})
</script>

<style scoped>
.admin-rank {
  padding: 0;
}

.action-card {
  border-radius: 12px;
  border: none;
  margin-bottom: 20px;
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-desc {
  color: #666;
  font-size: 14px;
}

.rank-card {
  margin-bottom: 20px;
  border-radius: 12px;
  border: none;
}

:deep(.el-card__header) {
  border-bottom: none;
  padding-bottom: 10px;
}

.rank-header {
  display: flex;
  align-items: center;
  gap: 16px;
}

.rank-cover {
  border-radius: 8px;
}

.rank-info {
  flex: 1;
}

.rank-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0 0 4px 0;
}

.rank-type {
  font-size: 12px;
  color: #999;
  margin: 0;
}

.rank-desc {
  font-size: 13px;
  color: #666;
  margin-bottom: 16px;
  line-height: 1.5;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.rank-actions {
  display: flex;
  gap: 8px;
}

.detail-toolbar {
  margin-bottom: 20px;
}

.search-form {
  margin-bottom: 20px;
}

.rank-badge {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  color: #666;
  font-size: 14px;
}

.rank-badge.rank-first {
  background: linear-gradient(135deg, #ffd700 0%, #ffb347 100%);
  color: #fff;
}

.rank-badge.rank-second {
  background: linear-gradient(135deg, #c0c0c0 0%, #a8a8a8 100%);
  color: #fff;
}

.rank-badge.rank-third {
  background: linear-gradient(135deg, #cd7f32 0%, #b87333 100%);
  color: #fff;
}

.song-cover-small {
  width: 40px;
  height: 40px;
  border-radius: 6px;
}

.add-rank-form {
  display: flex;
  align-items: center;
  gap: 16px;
}

:deep(.el-table th) {
  background-color: #fafafa;
  color: #666;
  font-weight: 500;
}

:deep(.el-table--striped .el-table__body tr.el-table__row--striped td) {
  background-color: #fafafa;
}

:deep(.el-upload--picture-card) {
  width: 80px;
  height: 80px;
}

.form-tip {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}
</style>
