/**
 * 统一构建管理端列表查询参数，避免页面重复拼参逻辑。
 */
export function buildAdminListParams({ pagination, filters, mapping = {} }) {
  const params = {
    page: pagination.page,
    size: pagination.size
  }

  for (const [filterKey, paramKey] of Object.entries(mapping)) {
    const value = filters[filterKey]
    if (value == null || value === '') continue
    if (typeof value === 'string') {
      const trimmed = value.trim()
      if (!trimmed) continue
      params[paramKey] = trimmed
      continue
    }
    params[paramKey] = value
  }

  return params
}

/**
 * 通过 schema 构建参数，支持值转换、启用条件与空值过滤。
 * schema item:
 * - filterKey: 过滤字段名
 * - paramKey: 目标参数名
 * - enabled?: 是否启用，默认 true
 * - transform?: (value, filters) => transformed
 */
export function buildAdminParamsBySchema({ pagination, filters, schema = [] }) {
  const params = {
    page: pagination.page,
    size: pagination.size
  }

  for (const item of schema) {
    if (!item || item.enabled === false) continue
    const value = filters[item.filterKey]
    const transformed = item.transform ? item.transform(value, filters) : value

    if (transformed == null || transformed === '') continue
    if (typeof transformed === 'string') {
      const trimmed = transformed.trim()
      if (!trimmed) continue
      params[item.paramKey] = trimmed
      continue
    }
    params[item.paramKey] = transformed
  }

  return params
}
