import request from './index'

export const graphApi = {
  // 知识图谱推荐
  getGraphRecommendations(userId, topN = 10) {
    return request({
      url: `/api/graph/recommend/${userId}`,
      method: 'get',
      params: { topN }
    })
  },
  // 获取相关电影
  getRelatedMovies(movieId, topN = 10) {
    return request({
      url: `/api/graph/related/${movieId}`,
      method: 'get',
      params: { topN }
    })
  },
  // 获取知识图谱统计
  getGraphStats() {
    return request({
      url: '/api/graph/stats',
      method: 'get'
    })
  }
}