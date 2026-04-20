import { defineStore } from 'pinia'
import { adminApi } from '@/api/admin'

const STORAGE_TOKEN = 'adminToken'
const STORAGE_USER = 'adminUserInfo'
const STORAGE_THEME = 'adminThemeMode'
const THEME_OPTIONS = ['light', 'dark', 'system']

export const useAdminStore = defineStore('admin', {
  state: () => ({
    adminInfo: null,
    token: null,
    isAdminLoggedIn: false,
    themeMode: 'system',
    systemPrefersDark: false,
    mediaQuery: null,
    mediaQueryHandler: null
  }),

  getters: {
    adminId: (state) => state.adminInfo?.id,
    adminUsername: (state) => state.adminInfo?.username,
    adminNickname: (state) =>
      state.adminInfo?.nickname || state.adminInfo?.username,
    effectiveTheme: (state) => {
      if (state.themeMode === 'dark') return 'dark'
      if (state.themeMode === 'light') return 'light'
      return state.systemPrefersDark ? 'dark' : 'light'
    }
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

    restoreThemeMode() {
      const saved = localStorage.getItem(STORAGE_THEME)
      if (saved && THEME_OPTIONS.includes(saved)) {
        this.themeMode = saved
      } else {
        this.themeMode = 'system'
      }
    },

    setThemeMode(mode) {
      const safeMode = THEME_OPTIONS.includes(mode) ? mode : 'system'
      this.themeMode = safeMode
      localStorage.setItem(STORAGE_THEME, safeMode)
      this.applyAdminThemeToDom()
    },

    bindSystemThemeListener() {
      if (typeof window === 'undefined') return
      if (!window.matchMedia) return
      if (this.mediaQuery && this.mediaQueryHandler) return

      const media = window.matchMedia('(prefers-color-scheme: dark)')
      this.mediaQuery = media
      this.systemPrefersDark = media.matches
      this.mediaQueryHandler = (ev) => {
        this.systemPrefersDark = ev.matches
        if (this.themeMode === 'system') {
          this.applyAdminThemeToDom()
        }
      }
      media.addEventListener('change', this.mediaQueryHandler)
    },

    unbindSystemThemeListener() {
      if (!this.mediaQuery || !this.mediaQueryHandler) return
      this.mediaQuery.removeEventListener('change', this.mediaQueryHandler)
      this.mediaQuery = null
      this.mediaQueryHandler = null
    },

    initTheme() {
      this.restoreThemeMode()
      this.bindSystemThemeListener()
      this.applyAdminThemeToDom()
    },

    applyAdminThemeToDom() {
      if (typeof document === 'undefined') return
      const root = document.documentElement
      root.classList.add('admin-theme-active')
      root.classList.remove('admin-theme-light', 'admin-theme-dark')
      const dark = this.effectiveTheme === 'dark'
      root.classList.add(dark ? 'admin-theme-dark' : 'admin-theme-light')
      // Element Plus 暗色变量跟随 `dark` class
      root.classList.toggle('dark', dark)
    },

    clearAdminThemeFromDom() {
      if (typeof document === 'undefined') return
      const root = document.documentElement
      root.classList.remove('admin-theme-active', 'admin-theme-light', 'admin-theme-dark', 'dark')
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
