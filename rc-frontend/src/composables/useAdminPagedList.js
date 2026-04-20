import { ref, reactive } from 'vue'

/**
 * 管理端分页列表：统一 loading、越界回退（与 UserManagement 行为一致）
 */
export function useAdminPagedList() {
  const loading = ref(false)
  const tableData = ref([])
  const pagination = reactive({
    page: 1,
    size: 20,
    total: 0
  })

  /**
   * @param {() => Promise<{ items?: unknown[]; total?: number }>} fetchFn
   */
  async function runFetch(fetchFn) {
    loading.value = true
    try {
      const data = await fetchFn()
      const items = data.items || []
      const total = data.total ?? 0
      pagination.total = total

      const maxPage = Math.max(1, Math.ceil(total / pagination.size) || 1)
      if (items.length === 0 && total > 0 && pagination.page > maxPage) {
        pagination.page = maxPage
        return runFetch(fetchFn)
      }
      if (items.length === 0 && total === 0 && pagination.page > 1) {
        pagination.page = 1
        return runFetch(fetchFn)
      }

      tableData.value = items
    } finally {
      loading.value = false
    }
  }

  return { loading, tableData, pagination, runFetch }
}
