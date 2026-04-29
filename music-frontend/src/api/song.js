import request from '../utils/request'

export function getSongsByPage(params) {
  return request({
    url: '/song/list',
    method: 'get',
    params
  })
}

export function getSongById(songId) {
  return request({
    url: `/song/${songId}`,
    method: 'get'
  })
}

export function getRecommendSongs(limit = 10) {
  return request({
    url: '/song/recommend',
    method: 'get',
    params: { limit }
  })
}

export function getDailyRecommendSongs() {
  return request({
    url: '/song/daily-recommend',
    method: 'get'
  })
}

export function getHotSongs(limit = 20) {
  return request({
    url: '/song/hot',
    method: 'get',
    params: { limit }
  })
}

export function getNewSongs(limit = 20) {
  return request({
    url: '/song/new',
    method: 'get',
    params: { limit }
  })
}

export function toggleLike(songId) {
  return request({
    url: `/song/like/${songId}`,
    method: 'post'
  })
}

export function getUserLikedSongs() {
  return request({
    url: '/song/liked',
    method: 'get'
  })
}

export function addPlayHistory(songId) {
  return request({
    url: `/song/play/${songId}`,
    method: 'post'
  })
}

export function getUserPlayHistory(limit = 50) {
  return request({
    url: '/song/history',
    method: 'get',
    params: { limit }
  })
}
