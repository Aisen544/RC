import request from './index'

export const ratingApi = {
  // 提交评分
  submitRating(data) {
    return request({
      url: '/api/ratings',
      method: 'post',
      data
    })
  },
  // 获取用户评分列表
  getUserRatings(userId) {
    return request({
      url: `/api/ratings/user/${userId}`,
      method: 'get'
    })
  },
  // 获取电影评分列表
  getMovieRatings(movieId) {
    return request({
      url: `/api/ratings/movie/${movieId}`,
      method: 'get'
    })
  },
  // 获取用户对某电影的评分
  getUserRatingForMovie(userId, movieId) {
    return request({
      url: `/api/ratings/user/${userId}/movie/${movieId}`,
      method: 'get'
    })
  },
  // 获取用户评分统计
  getUserRatingStats(userId) {
    return request({
      url: `/api/ratings/user/${userId}/stats`,
      method: 'get'
    })
  },
  // 获取用户最高评分
  getUserTopRatings(userId, limit = 10) {
    return request({
      url: `/api/ratings/user/${userId}/top`,
      method: 'get',
      params: { limit }
    })
  },
  // 删除评分
  deleteRating(userId, movieId) {
    return request({
      url: `/api/ratings/user/${userId}/movie/${movieId}`,
      method: 'delete'
    })
  }
}