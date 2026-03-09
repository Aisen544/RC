import request from './index'

export const favoriteApi = {
  add(userId, movieId) {
    return request({
      url: '/api/favorites',
      method: 'post',
      data: { userId, movieId }
    })
  },
  remove(userId, movieId) {
    return request({
      url: '/api/favorites',
      method: 'delete',
      params: { userId, movieId }
    })
  },
  check(userId, movieId) {
    return request({
      url: '/api/favorites/check',
      method: 'get',
      params: { userId, movieId }
    })
  },
  listByUser(userId) {
    return request({
      url: `/api/favorites/user/${userId}`,
      method: 'get'
    })
  }
}
