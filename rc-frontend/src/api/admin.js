import request from './index'

/**
 * 管理后台认证与基础接口（需 Bearer adminToken）
 */
export const adminApi = {
  /** POST /api/admin/login */
  login(data) {
    return request({
      url: '/api/admin/login',
      method: 'post',
      data
    })
  },

  /** GET /api/admin/me */
  me() {
    return request({
      url: '/api/admin/me',
      method: 'get'
    })
  },

  /** GET /api/admin/dashboard/stats */
  getDashboardStats() {
    return request({
      url: '/api/admin/dashboard/stats',
      method: 'get'
    })
  },

  /**
   * 用户分页列表
   * @param {object} params page, size, keyword, sortBy, sortOrder, includeDeleted
   */
  getUsers(params) {
    return request({
      url: '/api/admin/users',
      method: 'get',
      params
    })
  },

  /** PUT /api/admin/users/{id}/disable */
  disableUser(id) {
    return request({
      url: `/api/admin/users/${id}/disable`,
      method: 'put'
    })
  },

  /** PUT /api/admin/users/{id}/enable */
  enableUser(id) {
    return request({
      url: `/api/admin/users/${id}/enable`,
      method: 'put'
    })
  },

  /** PUT /api/admin/users/{id}/reset-password */
  resetUserPassword(id, data) {
    return request({
      url: `/api/admin/users/${id}/reset-password`,
      method: 'put',
      data
    })
  },

  // ----- Genre -----
  listGenres(params) {
    return request({ url: '/api/admin/genres', method: 'get', params })
  },
  getGenre(id) {
    return request({ url: `/api/admin/genres/${id}`, method: 'get' })
  },
  createGenre(data) {
    return request({ url: '/api/admin/genres', method: 'post', data })
  },
  updateGenre(id, data) {
    return request({ url: `/api/admin/genres/${id}`, method: 'put', data })
  },
  deleteGenre(id) {
    return request({ url: `/api/admin/genres/${id}`, method: 'delete' })
  },

  // ----- Director -----
  listDirectors(params) {
    return request({ url: '/api/admin/directors', method: 'get', params })
  },
  getDirector(id) {
    return request({ url: `/api/admin/directors/${id}`, method: 'get' })
  },
  createDirector(data) {
    return request({ url: '/api/admin/directors', method: 'post', data })
  },
  updateDirector(id, data) {
    return request({ url: `/api/admin/directors/${id}`, method: 'put', data })
  },
  deleteDirector(id) {
    return request({ url: `/api/admin/directors/${id}`, method: 'delete' })
  },

  // ----- Actor -----
  listActors(params) {
    return request({ url: '/api/admin/actors', method: 'get', params })
  },
  getActor(id) {
    return request({ url: `/api/admin/actors/${id}`, method: 'get' })
  },
  createActor(data) {
    return request({ url: '/api/admin/actors', method: 'post', data })
  },
  updateActor(id, data) {
    return request({ url: `/api/admin/actors/${id}`, method: 'put', data })
  },
  deleteActor(id) {
    return request({ url: `/api/admin/actors/${id}`, method: 'delete' })
  },

  // ----- Rating -----
  listRatings(params) {
    return request({ url: '/api/admin/ratings', method: 'get', params })
  },
  getRating(id) {
    return request({ url: `/api/admin/ratings/${id}`, method: 'get' })
  },
  createRating(data) {
    return request({ url: '/api/admin/ratings', method: 'post', data })
  },
  updateRating(id, data) {
    return request({ url: `/api/admin/ratings/${id}`, method: 'put', data })
  },
  deleteRating(id) {
    return request({ url: `/api/admin/ratings/${id}`, method: 'delete' })
  },

  // ----- Favorite -----
  listFavorites(params) {
    return request({ url: '/api/admin/favorites', method: 'get', params })
  },
  getFavorite(id) {
    return request({ url: `/api/admin/favorites/${id}`, method: 'get' })
  },
  createFavorite(data) {
    return request({ url: '/api/admin/favorites', method: 'post', data })
  },
  updateFavorite(id, data) {
    return request({ url: `/api/admin/favorites/${id}`, method: 'put', data })
  },
  deleteFavorite(id) {
    return request({ url: `/api/admin/favorites/${id}`, method: 'delete' })
  },

  // ----- Comment -----
  listComments(params) {
    return request({ url: '/api/admin/comments', method: 'get', params })
  },

  // ----- Audit Logs -----
  listAuditLogs(params) {
    return request({ url: '/api/admin/audit-logs', method: 'get', params })
  },
  getAuditLog(id) {
    return request({ url: `/api/admin/audit-logs/${id}`, method: 'get' })
  },
  deleteComment(id) {
    return request({ url: `/api/admin/comments/${id}`, method: 'delete' })
  },

  // ----- Movie（管理端统一走 /api/admin/movies）-----
  listMovies(params) {
    return request({ url: '/api/admin/movies', method: 'get', params })
  },
  createMovie(data) {
    return request({ url: '/api/admin/movies', method: 'post', data })
  },
  updateMovie(id, data) {
    return request({ url: `/api/admin/movies/${id}`, method: 'put', data })
  },
  deleteMovie(id) {
    return request({ url: `/api/admin/movies/${id}`, method: 'delete' })
  },
  downloadMovieImportTemplate() {
    return request({
      url: '/api/admin/movies/import-template',
      method: 'get',
      responseType: 'blob'
    })
  },
  importMoviesExcel(file) {
    const formData = new FormData()
    formData.append('file', file)
    return request({
      url: '/api/admin/movies/import-excel',
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  }
}
