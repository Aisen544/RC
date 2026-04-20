import { defineStore } from 'pinia'
import { adminApi } from '@/api/admin'

const STORAGE_TOKEN = 'adminToken'
const STORAGE_USER = 'adminUserInfo'

export const useAdminStore = defineStore('admin', {
  state: () => ({
    adminInfo: null,
    token: null,
    isAdminLoggedIn: false
  }),

  getters: {
    adminId: (state) => state.adminInfo?.id,
    adminUsername: (state) => state.adminInfo?.username,
    adminNickname: (state) =>
      state.adminInfo?.nickname || state.adminInfo?.username
  },

  actions: {
    /**
     * 从 localStorage 同步状态（路由守卫、首屏恢复）
     */
    restoreFromStorage() {
      const token = localStorage.getItem(STORAGE_TOKEN)
      const raw = localStorage.getItem(STORAGE_USER)
      if (token && raw) {
        try {
          this.token = token
          this.adminInfo = JSON.parse(raw)
          this.isAdminLoggedIn = true
        } catch {
          this.clearLocal()
        }
      } else if (token || raw) {
        // 仅存一半则视为损坏，避免误判为已登录
        this.clearLocal()
      } else {
        this.token = null
        this.adminInfo = null
        this.isAdminLoggedIn = false
      }
    },

    clearLocal() {
      this.adminInfo = null
      this.token = null
      this.isAdminLoggedIn = false
      localStorage.removeItem(STORAGE_TOKEN)
      localStorage.removeItem(STORAGE_USER)
    },

    async login(credentials) {
      const data = await adminApi.login(credentials)
      this.adminInfo = {
        id: data.id,
        username: data.username,
        email: data.email,
        nickname: data.nickname,
        avatar: data.avatar,
        role: data.role
      }
      this.token = data.token
      this.isAdminLoggedIn = true
      localStorage.setItem(STORAGE_TOKEN, this.token)
      localStorage.setItem(STORAGE_USER, JSON.stringify(this.adminInfo))
      return data
    },

    logout() {
      this.clearLocal()
    },

    /**
     * 使用 token 拉取最新管理员信息（可选校验）
     */
    async fetchMe() {
      const data = await adminApi.me()
      const role = (data.role || '').toUpperCase()
      if (role !== 'ADMIN') {
        this.clearLocal()
        throw new Error('非管理员账号')
      }
      this.adminInfo = {
        id: data.id,
        username: data.username,
        email: data.email,
        nickname: data.nickname,
        avatar: data.avatar,
        role: data.role,
        isDisabled: data.isDisabled
      }
      this.isAdminLoggedIn = true
      localStorage.setItem(STORAGE_USER, JSON.stringify(this.adminInfo))
      return data
    },

    async ensureValidSession() {
      this.restoreFromStorage()
      if (!this.token) return false
      try {
        await this.fetchMe()
        return true
      } catch {
        this.clearLocal()
        return false
      }
    }
  }
})
