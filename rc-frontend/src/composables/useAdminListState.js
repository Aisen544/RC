import { reactive, watch } from 'vue'

/**
 * 管理端列表状态持久化（筛选 + 分页），用于异常恢复与刷新后延续操作。
 */
export function useAdminListState(storageKey, defaults) {
  const state = reactive({
    filters: { ...(defaults.filters || {}) },
    pagination: { ...(defaults.pagination || { page: 1, size: 20 }) }
  })

  function restore() {
    try {
      const raw = sessionStorage.getItem(storageKey)
      if (!raw) return
      const parsed = JSON.parse(raw)
      Object.assign(state.filters, parsed.filters || {})
      Object.assign(state.pagination, parsed.pagination || {})
    } catch {
      sessionStorage.removeItem(storageKey)
    }
  }

  watch(
    () => ({ filters: state.filters, pagination: state.pagination }),
    (val) => {
      sessionStorage.setItem(storageKey, JSON.stringify(val))
    },
    { deep: true }
  )

  function reset() {
    Object.assign(state.filters, defaults.filters || {})
    Object.assign(state.pagination, defaults.pagination || { page: 1, size: 20 })
  }

  return { state, restore, reset }
}
