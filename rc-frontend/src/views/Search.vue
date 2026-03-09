<template>
  <div class="search-page">
    <div class="header search-header">
      <el-autocomplete
        v-model="keyword"
        :fetch-suggestions="fetchSuggestions"
        placeholder="搜索电影..."
        size="large"
        clearable
        class="search-input"
        @select="handleSelectSuggestion"
        @keyup.enter="handleSearch"
      >
        <template #default="{ item }">
          <div class="suggestion-item">
            <span class="title">{{ item.value }}</span>
            <span v-if="item.releaseYear" class="year">{{ item.releaseYear }}</span>
          </div>
        </template>
      </el-autocomplete>
      <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
    </div>
    <!-- 高级筛选 -->
    <div v-if="results.length > 0" class="filters">
      <span class="filter-label">类型：</span>
      <el-select
        v-model="selectedGenre"
        placeholder="全部类型"
        clearable
        size="default"
        class="filter-select"
      >
        <el-option label="全部类型" value="" />
        <el-option
          v-for="g in genreOptions"
          :key="g"
          :label="g"
          :value="g"
        />
      </el-select>
      <span class="filter-label">年份：</span>
      <el-select
        v-model="selectedYear"
        placeholder="全部年份"
        clearable
        size="default"
        class="filter-select"
      >
        <el-option label="全部年份" value="" />
        <el-option
          v-for="y in yearOptions"
          :key="y"
          :label="y"
          :value="y"
        />
      </el-select>
    </div>
    <div v-loading="loading" class="results">
      <div v-if="filteredResults.length > 0" class="movie-grid">
        <MovieCard
          v-for="movie in filteredResults"
          :key="movie.id"
          :movie="movie"
        />
      </div>
      <el-empty v-else-if="!loading && results.length > 0" description="没有符合筛选条件的结果" />
      <el-empty v-else-if="!loading" description="暂无搜索结果" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { useMovieStore } from '@/stores/movie'
import MovieCard from '@/components/MovieCard.vue'

const route = useRoute()
const router = useRouter()
const movieStore = useMovieStore()

const keyword = ref('')
const loading = ref(false)
const results = ref([])
const selectedGenre = ref('')
const selectedYear = ref('')

const genreOptions = computed(() => {
  const set = new Set()
  results.value.forEach(m => {
    (m.genres || []).forEach(g => set.add(g))
  })
  return [...set].sort()
})

const yearOptions = computed(() => {
  const set = new Set()
  results.value.forEach(m => {
    if (m.releaseDate) {
      const y = String(m.releaseDate).slice(0, 4)
      if (y && y !== 'null') set.add(y)
    }
  })
  return [...set].sort((a, b) => Number(b) - Number(a))
})

const filteredResults = computed(() => {
  let list = results.value
  if (selectedGenre.value) {
    list = list.filter(m => (m.genres || []).includes(selectedGenre.value))
  }
  if (selectedYear.value) {
    list = list.filter(m => {
      const y = m.releaseDate ? String(m.releaseDate).slice(0, 4) : ''
      return y === selectedYear.value
    })
  }
  return list
})

let suggestTimer = null
const fetchSuggestions = (queryString, cb) => {
  if (!queryString || !queryString.trim()) {
    cb([])
    return
  }
  if (suggestTimer) clearTimeout(suggestTimer)
  suggestTimer = setTimeout(async () => {
    try {
      const list = await movieStore.searchMovies(queryString)
      const items = (list || []).slice(0, 8).map(m => ({
        value: m.title,
        id: m.id,
        releaseYear: m.releaseDate ? String(m.releaseDate).slice(0, 4) : ''
      }))
      cb(items)
    } catch {
      cb([])
    }
  }, 300)
}

const handleSelectSuggestion = (item) => {
  if (item && item.id) {
    router.push({ name: 'MovieDetail', params: { id: item.id } })
  }
}

const handleSearch = async () => {
  if (!keyword.value.trim()) return
  loading.value = true
  selectedGenre.value = ''
  selectedYear.value = ''
  try {
    results.value = await movieStore.searchMovies(keyword.value)
  } catch (error) {
    console.error('搜索失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  keyword.value = route.query.q || ''
  if (keyword.value) {
    handleSearch()
  }
})
</script>

<style scoped>
.search-page {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px;
}

.search-header {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-bottom: 32px;
}

.search-header .search-input {
  flex: 1;
  max-width: 520px;
}

.suggestion-item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.suggestion-item .title {
  font-weight: 500;
}

.suggestion-item .year {
  color: var(--el-text-color-secondary);
  font-size: 12px;
}

.filters {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.filter-label {
  font-size: 14px;
  color: var(--el-text-color-regular);
}

.filter-select {
  width: 140px;
}

.movie-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 20px;
}
</style>