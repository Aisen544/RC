const STORAGE_KEY = 'rc_recent_movies'
const MAX_ITEMS = 6

/**
 * 获取最近浏览的电影列表（从新到旧）
 */
export function getRecentMovies() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (!raw) return []
    const list = JSON.parse(raw)
    return Array.isArray(list) ? list : []
  } catch {
    return []
  }
}

/**
 * 添加一条最近浏览记录（去重并保留最新顺序，最多 MAX_ITEMS 条）
 * @param {{ id: number, title: string, posterUrl?: string, releaseDate?: string, rating?: number, ratingCount?: number }} movie
 */
export function addRecentMovie(movie) {
  if (!movie || !movie.id) return
  const list = getRecentMovies().filter(m => m.id !== movie.id)
  list.unshift({
    id: movie.id,
    title: movie.title,
    posterUrl: movie.posterUrl || '',
    releaseDate: movie.releaseDate,
    rating: movie.rating,
    ratingCount: movie.ratingCount
  })
  const trimmed = list.slice(0, MAX_ITEMS)
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(trimmed))
  } catch (e) {
    console.warn('recentMovies: localStorage set failed', e)
  }
}
