import { defineStore } from 'pinia'

export const useAppStore = defineStore('app', {
  state: () => ({
    loading: false,
    currentTab: 'home'
  }),
  
  actions: {
    setLoading(loading) {
      this.loading = loading
    },
    
    setCurrentTab(tab) {
      this.currentTab = tab
    }
  }
})