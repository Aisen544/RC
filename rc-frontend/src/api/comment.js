import request from './index'

export const commentApi = {
  list(movieId) {
    return request({
      url: `/api/movies/${movieId}/comments`,
      method: 'get'
    })
  },
  add(movieId, userId, content) {
    return request({
      url: `/api/movies/${movieId}/comments`,
      method: 'post',
      data: { userId, content }
    })
  },
  delete(commentId, userId) {
    return request({
      url: `/api/comments/${commentId}`,
      method: 'delete',
      params: { userId }
    })
  }
}
