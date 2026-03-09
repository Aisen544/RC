import request from './index'

export const movieApi = {
  // 获取电影列表
  getMovies(params) {
    return request({
      url: '/api/movies',
      method: 'get',
      params
    })
  },
  // 获取电影详情
  getMovieDetail(id) {
    return request({
      url: `/api/movies/${id}`,
      method: 'get'
    })
  },
  // 搜索电影
  searchMovies(keyword) {
    return request({
      url: '/api/movies/search',
      method: 'get',
      params: { keyword }
    })
  },
  // 获取热门电影
  getPopularMovies(limit = 10) {
    return request({
      url: '/api/movies/popular',
      method: 'get',
      params: { limit }
    })
  },
  // 获取最新电影
  getLatestMovies(limit = 10) {
    return request({
      url: '/api/movies/latest',
      method: 'get',
      params: { limit }
    })
  },
  // 获取新上映电影
  getNewMovies(days = 7) {
    return request({
      url: '/api/movies/new',
      method: 'get',
      params: { days }
    })
  },
  // 获取电影统计
  getMovieStats() {
    return request({
      url: '/api/movies/stats',
      method: 'get'
    })
  }
}