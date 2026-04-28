import request from '../utils/request'

export function getAllRankLists() {
  return request({
    url: '/rank/list',
    method: 'get'
  })
}

export function getRankListByType(type) {
  return request({
    url: `/rank/type/${type}`,
    method: 'get'
  })
}

export function getRankListById(rankListId) {
  return request({
    url: `/rank/${rankListId}`,
    method: 'get'
  })
}
