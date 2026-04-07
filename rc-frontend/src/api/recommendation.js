import request from './index'

export const recommendationApi = {
  // 混合推荐
  getRecommendations(userId, topN = 10) {
    return request({
      url: `/api/recommendations/user/${userId}`,
      method: 'get',
      params: { topN }
    })
  },
  // 混合推荐（分页）
  getRecommendationsPaged(userId, page = 1, pageSize = 20) {
    return request({
      url: `/api/recommendations/user/${userId}/page`,
      method: 'get',
      params: { page, pageSize }
    })
  },
  // Item-based CF推荐
  getItemCFRecommendations(userId, topN = 10) {
    return request({
      url: `/api/recommendations/item-cf/${userId}`,
      method: 'get',
      params: { topN }
    })
  },
  // User-based CF（后端当前与 ItemCF 同实现；混合推荐未使用 UserCF）
  getUserCFRecommendations(userId, topN = 10, k = 10) {
    return request({
      url: `/api/recommendations/user-cf/${userId}`,
      method: 'get',
      params: { topN, k }
    })
  },
  // 获取相似电影
  getSimilarMovies(movieId, topN = 10) {
    return request({
      url: `/api/recommendations/similar/${movieId}`,
      method: 'get',
      params: { topN }
    })
  },
  // 新片推荐
  getNewMovieRecommendations(userId, topN = 10) {
    return request({
      url: `/api/recommendations/${userId}/new`,
      method: 'get',
      params: { topN }
    })
  }
}