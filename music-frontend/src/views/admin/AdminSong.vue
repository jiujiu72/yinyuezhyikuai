<template>
  <div class="admin-song">
    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="关键词">
          <el-input
            v-model="filterForm.keyword"
            placeholder="歌曲名/歌手/专辑"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="全部状态" clearable>
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleAdd">上传歌曲</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card shadow="never" class="table-card">
      <el-table
        :data="songList"
        v-loading="loading"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="cover" label="封面" width="80">
          <template #default="{ row }">
            <el-image
              :src="row.cover || defaultCover"
              :preview-src-list="[row.cover || defaultCover]"
              fit="cover"
              class="song-cover"
            />
          </template>
        </el-table-column>
        <el-table-column prop="title" label="歌曲名称" min-width="150" />
        <el-table-column prop="artist" label="歌手" width="120" />
        <el-table-column prop="album" label="专辑" width="120" />
        <el-table-column prop="duration" label="时长" width="100">
          <template #default="{ row }">
            {{ formatDuration(row.duration) }}
          </template>
        </el-table-column>
        <el-table-column prop="playCount" label="播放量" width="100">
          <template #default="{ row }">
            {{ formatNumber(row.playCount) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="280">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button
              v-if="row.status === 0"
              type="success"
              size="small"
              @click="handleReview(row, 1)"
            >通过</el-button>
            <el-button
              v-if="row.status === 0"
              type="danger"
              size="small"
              @click="handleReview(row, 2)"
            >拒绝</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
    
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="歌曲名称" prop="title">
          <el-input v-model="formData.title" placeholder="请输入歌曲名称" />
        </el-form-item>
        <el-form-item label="歌手" prop="artist">
          <el-input v-model="formData.artist" placeholder="请输入歌手名称" />
        </el-form-item>
        <el-form-item label="专辑" prop="album">
          <el-input v-model="formData.album" placeholder="请输入专辑名称" />
        </el-form-item>
        <el-form-item label="歌曲文件">
          <el-upload
            :action="uploadSongUrl"
            :headers="uploadHeaders"
            :on-success="handleSongUploadSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeSongUpload"
            :limit="1"
            accept=".mp3,.wav,.flac,.m4a,.ogg"
          >
            <el-button type="primary" size="small">上传歌曲</el-button>
            <template #tip>
              <div class="el-upload__tip">支持mp3、wav、flac、m4a、ogg格式，最大50MB</div>
            </template>
          </el-upload>
          <div v-if="formData.url" class="uploaded-file">
            <el-tag type="success" size="small">已上传</el-tag>
          </div>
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
            <el-icon v-if="!formData.cover"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="时长" prop="duration">
          <el-input-number v-model="formData.duration" :min="0" :max="36000" />
          <span class="form-tip">秒</span>
        </el-form-item>
        <el-form-item label="歌词" prop="lyrics">
          <el-input
            v-model="formData.lyrics"
            type="textarea"
            :rows="4"
            placeholder="请输入歌词"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="0">待审核</el-radio>
            <el-radio :value="1">已通过</el-radio>
            <el-radio :value="2">已拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getAdminSongList,
  addAdminSong,
  updateAdminSong,
  deleteAdminSong,
  reviewSong
} from '../../api/admin'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const isAdd = ref(true)
const dialogTitle = ref('上传歌曲')
const formRef = ref(null)

const defaultCover = 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg'

const filterForm = reactive({
  keyword: '',
  status: null
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const songList = ref([])

const formData = reactive({
  id: null,
  title: '',
  artist: '',
  album: '',
  cover: '',
  url: '',
  lyrics: '',
  duration: 0,
  status: 1
})

const rules = {
  title: [
    { required: true, message: '请输入歌曲名称', trigger: 'blur' },
    { max: 200, message: '歌曲名称长度不能超过200个字符', trigger: 'blur' }
  ],
  artist: [
    { required: true, message: '请输入歌手名称', trigger: 'blur' },
    { max: 200, message: '歌手名称长度不能超过200个字符', trigger: 'blur' }
  ],
  duration: [
    { type: 'number', min: 0, message: '时长必须大于等于0', trigger: 'blur' }
  ]
}

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('adminToken')}`
}))

const uploadSongUrl = computed(() => {
  const baseUrl = import.meta.env.VITE_API_BASE_URL || ''
  return `${baseUrl}/api/admin/song/upload`
})

const uploadCoverUrl = computed(() => {
  const baseUrl = import.meta.env.VITE_API_BASE_URL || ''
  return `${baseUrl}/api/admin/song/cover/upload`
})

const formatDuration = (seconds) => {
  if (!seconds || seconds <= 0) return '-'
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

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

const loadSongList = async () => {
  loading.value = true
  try {
    const res = await getAdminSongList({
      page: pagination.page,
      size: pagination.size,
      keyword: filterForm.keyword || undefined,
      status: filterForm.status
    })
    if (res.code === 200) {
      songList.value = res.data.records
      pagination.total = res.data.total
    }
  } catch (error) {
    console.error('加载歌曲列表失败:', error)
    ElMessage.error('加载歌曲列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadSongList()
}

const handleReset = () => {
  filterForm.keyword = ''
  filterForm.status = null
  pagination.page = 1
  loadSongList()
}

const handleSizeChange = (size) => {
  pagination.size = size
  loadSongList()
}

const handleCurrentChange = (page) => {
  pagination.page = page
  loadSongList()
}

const handleAdd = () => {
  isAdd.value = true
  dialogTitle.value = '上传歌曲'
  formData.id = null
  formData.title = ''
  formData.artist = ''
  formData.album = ''
  formData.cover = ''
  formData.url = ''
  formData.lyrics = ''
  formData.duration = 0
  formData.status = 1
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isAdd.value = false
  dialogTitle.value = '编辑歌曲'
  formData.id = row.id
  formData.title = row.title || ''
  formData.artist = row.artist || ''
  formData.album = row.album || ''
  formData.cover = row.cover || ''
  formData.url = row.url || ''
  formData.lyrics = row.lyrics || ''
  formData.duration = row.duration || 0
  formData.status = row.status
  dialogVisible.value = true
}

const beforeSongUpload = (file) => {
  const allowedTypes = ['audio/mpeg', 'audio/wav', 'audio/flac', 'audio/mp4', 'audio/ogg', 'audio/x-m4a']
  const allowedExtensions = ['.mp3', '.wav', '.flac', '.m4a', '.ogg']
  const fileExtension = '.' + file.name.split('.').pop().toLowerCase()
  
  if (!allowedTypes.includes(file.type) && !allowedExtensions.includes(fileExtension)) {
    ElMessage.error('仅支持mp3、wav、flac、m4a、ogg格式的音频文件')
    return false
  }
  
  const maxSize = 50 * 1024 * 1024
  if (file.size > maxSize) {
    ElMessage.error('文件大小不能超过50MB')
    return false
  }
  
  return true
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

const handleSongUploadSuccess = (response) => {
  if (response.code === 200) {
    formData.url = response.data
    ElMessage.success('歌曲上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

const handleCoverUploadSuccess = (response, file) => {
  if (response.code === 200) {
    formData.cover = response.data
    ElMessage.success('封面上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

const handleUploadError = (error) => {
  console.error('上传失败:', error)
  ElMessage.error('上传失败')
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  if (isAdd.value && !formData.url) {
    ElMessage.warning('请上传歌曲文件')
    return
  }

  submitting.value = true
  try {
    let res
    if (isAdd.value) {
      res = await addAdminSong(formData)
    } else {
      res = await updateAdminSong(formData.id, formData)
    }
    
    if (res.code === 200) {
      ElMessage.success(isAdd.value ? '歌曲上传成功' : '歌曲更新成功')
      dialogVisible.value = false
      loadSongList()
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

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除歌曲 "${row.title}" 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const res = await deleteAdminSong(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadSongList()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleReview = async (row, status) => {
  try {
    const statusText = status === 1 ? '通过' : '拒绝'
    await ElMessageBox.confirm(
      `确定要${statusText}歌曲 "${row.title}" 的审核吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const res = await reviewSong({
      songId: row.id,
      status: status
    })
    if (res.code === 200) {
      ElMessage.success(`审核已${statusText}`)
      loadSongList()
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审核失败:', error)
    }
  }
}

onMounted(() => {
  loadSongList()
})
</script>

<style scoped>
.admin-song {
  padding: 0;
}

.filter-card {
  border-radius: 12px;
  border: none;
  margin-bottom: 20px;
}

.filter-form {
  margin-bottom: 0;
}

.table-card {
  border-radius: 12px;
  border: none;
}

.song-cover {
  width: 50px;
  height: 50px;
  border-radius: 8px;
}

.uploaded-file {
  margin-top: 10px;
}

.form-tip {
  margin-left: 10px;
  color: #999;
  font-size: 14px;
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
  width: 100px;
  height: 100px;
}
</style>
