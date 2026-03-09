import request from './index'

export const userApi = {
  // 用户注册
  register(data) {
    return request({
      url: '/api/users/register',
      method: 'post',
      data
    })
  },
  // 用户登录
  login(data) {
    return request({
      url: '/api/users/login',
      method: 'post',
      data
    })
  },
  // 获取用户信息
  getUserInfo(id) {
    return request({
      url: `/api/users/${id}`,
      method: 'get'
    })
  },
  // 更新用户信息
  updateUser(id, data) {
    return request({
      url: `/api/users/${id}`,
      method: 'put',
      data
    })
  },
  // 检查用户名
  checkUsername(username) {
    return request({
      url: `/api/users/check-username/${username}`,
      method: 'get'
    })
  },
  // 检查邮箱
  checkEmail(email) {
    return request({
      url: `/api/users/check-email/${email}`,
      method: 'get'
    })
  }
}