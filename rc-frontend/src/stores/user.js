import { defineStore } from 'pinia'
import { userApi } from '@/api/user'

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: null,
    isLoggedIn: false,
    token: null
  }),
  
  getters: {
    userId: (state) => state.userInfo?.id,
    username: (state) => state.userInfo?.username,
    nickname: (state) => state.userInfo?.nickname || state.userInfo?.username
  },
  
  actions: {
    // 登录
    async login(credentials) {
      const data = await userApi.login(credentials)
      this.userInfo = data
      this.isLoggedIn = true
      this.token = data.token || 'mock-token'
      localStorage.setItem('userInfo', JSON.stringify(data))
      localStorage.setItem('token', this.token)
      return data
    },
    
    // 注册
    async register(userInfo) {
      const data = await userApi.register(userInfo)
      this.userInfo = data
      this.isLoggedIn = true
      localStorage.setItem('userInfo', JSON.stringify(data))
      return data
    },
    
    // 登出
    logout() {
      this.userInfo = null
      this.isLoggedIn = false
      this.token = null
      localStorage.removeItem('userInfo')
      localStorage.removeItem('token')
    },
    
    // 从本地存储恢复用户信息
    restoreUser() {
      const userInfo = localStorage.getItem('userInfo')
      const token = localStorage.getItem('token')
      if (userInfo) {
        this.userInfo = JSON.parse(userInfo)
        this.isLoggedIn = true
        this.token = token
      }
    },
    
    // 更新用户信息
    async updateUserInfo(data) {
      const updated = await userApi.updateUser(this.userId, data)
      this.userInfo = { ...this.userInfo, ...updated }
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
      return updated
    }
  }
})