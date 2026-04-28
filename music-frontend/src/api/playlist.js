import request from '../utils/request'

export function getPlaylistsByPage(params) {
  return request({
    url: '/playlist/list',
    method: 'get',
    params
  })
}

export function getPlaylistById(playlistId) {
  return request({
    url: `/playlist/${playlistId}`,
    method: 'get'
  })
}

export function getRecommendPlaylists(limit = 10) {
  return request({
    url: '/playlist/recommend',
    method: 'get',
    params: { limit }
  })
}

export function getHotPlaylists(limit = 20) {
  return request({
    url: '/playlist/hot',
    method: 'get',
    params: { limit }
  })
}

export function getUserPlaylists() {
  return request({
    url: '/playlist/my',
    method: 'get'
  })
}

export function getUserCollectPlaylists() {
  return request({
    url: '/playlist/collect',
    method: 'get'
  })
}

export function createPlaylist(data) {
  return request({
    url: '/playlist/create',
    method: 'post',
    data
  })
}

export function updatePlaylist(playlistId, data) {
  return request({
    url: `/playlist/${playlistId}`,
    method: 'put',
    data
  })
}

export function deletePlaylist(playlistId) {
  return request({
    url: `/playlist/${playlistId}`,
    method: 'delete'
  })
}

export function addSongToPlaylist(playlistId, songId) {
  return request({
    url: `/playlist/${playlistId}/add/${songId}`,
    method: 'post'
  })
}

export function removeSongFromPlaylist(playlistId, songId) {
  return request({
    url: `/playlist/${playlistId}/remove/${songId}`,
    method: 'delete'
  })
}

export function getPlaylistSongs(playlistId) {
  return request({
    url: `/playlist/${playlistId}/songs`,
    method: 'get'
  })
}

export function toggleCollectPlaylist(playlistId) {
  return request({
    url: `/playlist/collect/${playlistId}`,
    method: 'post'
  })
}
