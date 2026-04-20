export function formatAdminDateTime(val) {
  if (val == null || val === '') return '—'
  if (typeof val === 'string') {
    return val.replace('T', ' ').slice(0, 19)
  }
  return String(val)
}

export function isSoftDeleted(row) {
  return row.deletedAt != null && row.deletedAt !== ''
}
