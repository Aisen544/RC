import { defineStore } from 'pinia'
import { movieApi } from '@/api/movie'

export const useMovieStore = defineStore('movie', {
  state: () => ({
    popularMovies: [],
    latestMovies: [],
    newMovies: [],
    movieDetail: null,
    searchResults: []
  }),
  
  actions: {
    // 获取热门电影
    async fetchPopularMovies(limit = 10) {
      this.popularMovies = await movieApi.getPopularMovies(limit)
      return this.popularMovies
    },
    
    // 获取最新电影
    async fetchLatestMovies(limit = 10) {
      this.latestMovies = await movieApi.getLatestMovies(limit)
      return this.latestMovies
    },
    
    // 获取新上映电影
    async fetchNewMovies(days = 7) {
      this.newMovies = await movieApi.getNewMovies(days)
      return this.newMovies
    },
    
    // 获取电影详情
    async fetchMovieDetail(id) {
      const data = await movieApi.getMovieDetail(id)
      this.movieDetail = data
      return data
    },
    
    // 搜索电影
    async searchMovies(keyword) {
      this.searchResults = await movieApi.searchMovies(keyword)
      return this.searchResults
    },
    
    // 清空搜索结果
    clearSearchResults() {
      this.searchResults = []
    }
  }
})