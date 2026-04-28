import request from '../utils/request'

export function adminLogin(data) {
  return request({
    url: '/user/login',
    method: 'post',
    data
  })
}

export function getAdminUserList(params) {
  return request({
    url: '/admin/user/list',
    method: 'get',
    params
  })
}

export function getAdminUserById(userId) {
  return request({
    url: `/admin/user/${userId}`,
    method: 'get'
  })
}

export function addAdminUser(data) {
  return request({
    url: '/admin/user/add',
    method: 'post',
    data
  })
}

export function updateAdminUser(userId, data) {
  return request({
    url: `/admin/user/update/${userId}`,
    method: 'put',
    data
  })
}

export function deleteAdminUser(userId) {
  return request({
    url: `/admin/user/delete/${userId}`,
    method: 'delete'
  })
}

export function updateUserRole(userId, role) {
  return request({
    url: `/admin/user/role/${userId}`,
    method: 'put',
    params: { role }
  })
}

export function getAdminSongList(params) {
  return request({
    url: '/admin/song/list',
    method: 'get',
    params
  })
}

export function getAdminSongById(songId) {
  return request({
    url: `/admin/song/${songId}`,
    method: 'get'
  })
}

export function uploadSongFile(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/admin/song/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function uploadSongCover(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/admin/song/cover/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function addAdminSong(data) {
  return request({
    url: '/admin/song/add',
    method: 'post',
    data
  })
}

export function updateAdminSong(songId, data) {
  return request({
    url: `/admin/song/update/${songId}`,
    method: 'put',
    data
  })
}

export function deleteAdminSong(songId) {
  return request({
    url: `/admin/song/delete/${songId}`,
    method: 'delete'
  })
}

export function reviewSong(data) {
  return request({
    url: '/admin/song/review',
    method: 'put',
    data
  })
}

export function getAdminRankList() {
  return request({
    url: '/admin/rank/list',
    method: 'get'
  })
}

export function getAdminRankById(rankListId) {
  return request({
    url: `/admin/rank/${rankListId}`,
    method: 'get'
  })
}

export function addAdminRank(data) {
  return request({
    url: '/admin/rank/add',
    method: 'post',
    data
  })
}

export function updateAdminRank(rankListId, data) {
  return request({
    url: `/admin/rank/update/${rankListId}`,
    method: 'put',
    data
  })
}

export function deleteAdminRank(rankListId) {
  return request({
    url: `/admin/rank/delete/${rankListId}`,
    method: 'delete'
  })
}

export function addSongToRank(data) {
  return request({
    url: '/admin/rank/song/add',
    method: 'post',
    data
  })
}

export function updateRankSong(data) {
  return request({
    url: '/admin/rank/song/update',
    method: 'put',
    data
  })
}

export function removeSongFromRank(rankListId, songId) {
  return request({
    url: '/admin/rank/song/remove',
    method: 'delete',
    params: { rankListId, songId }
  })
}

export function refreshRankList(rankListId) {
  return request({
    url: `/admin/rank/refresh/${rankListId}`,
    method: 'put'
  })
}
