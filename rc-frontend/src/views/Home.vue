<template>
  <div class="home">
    <!-- 顶部导航 -->
    <div class="header">
      <div class="header-content">
        <div class="logo" @click="$router.push('/')">
          <el-icon><VideoCamera /></el-icon>
          <span>智能电影推荐</span>
        </div>
        <div class="search-box">
          <el-autocomplete
            v-model="searchKeyword"
            :fetch-suggestions="fetchSearchSuggestions"
            placeholder="搜索电影..."
            clearable
            class="header-search-input"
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
        <div class="user-actions">
          <template v-if="userStore.isLoggedIn">
            <el-dropdown>
              <el-avatar :size="40" :src="userStore.userInfo?.avatar">
                {{ userStore.nickname?.charAt(0) }}
              </el-avatar>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="$router.push('/profile')">
                    个人中心
                  </el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/favorites')">
                    我的收藏
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" @click="$router.push('/login')">登录</el-button>
            <el-button @click="$router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </div>

    <!-- 推荐区域 -->
    <div class="content">
      <!-- 新片推荐区 -->
      <section class="section">
        <div class="section-header">
          <h2>最新上映</h2>
          <el-link type="primary" @click="viewAll('new')">查看全部</el-link>
        </div>
        <div v-if="loading" class="movie-grid skeleton-grid">
          <el-skeleton v-for="i in 8" :key="i" animated>
            <template #template>
              <el-skeleton-item variant="image" style="width: 100%; aspect-ratio: 2/3;" />
              <el-skeleton-item variant="text" style="margin-top: 8px;" />
              <el-skeleton-item variant="text" style="width: 60%; margin-top: 4px;" />
            </template>
          </el-skeleton>
        </div>
        <div v-else class="movie-grid">
          <MovieCard
            v-for="movie in newMovies"
            :key="movie.id"
            :movie="movie"
          />
        </div>
      </section>

      <!-- 热门推荐区 -->
      <section class="section">
        <div class="section-header">
          <h2>热门推荐</h2>
          <el-link type="primary" @click="viewAll('popular')">查看全部</el-link>
        </div>
        <div v-if="loading" class="movie-grid skeleton-grid">
          <el-skeleton v-for="i in 8" :key="i" animated>
            <template #template>
              <el-skeleton-item variant="image" style="width: 100%; aspect-ratio: 2/3;" />
              <el-skeleton-item variant="text" style="margin-top: 8px;" />
              <el-skeleton-item variant="text" style="width: 60%; margin-top: 4px;" />
            </template>
          </el-skeleton>
        </div>
        <div v-else class="movie-grid">
          <MovieCard
            v-for="movie in popularMovies"
            :key="movie.id"
            :movie="movie"
          />
        </div>
      </section>

      <!-- 个性化推荐区 -->
      <section v-if="userStore.isLoggedIn" class="section">
        <div class="section-header">
          <h2>为你推荐</h2>
          <el-link type="primary" @click="viewAll('recommended')">查看全部</el-link>
        </div>
        <div v-if="loading" class="movie-grid skeleton-grid">
          <el-skeleton v-for="i in 8" :key="i" animated>
            <template #template>
              <el-skeleton-item variant="image" style="width: 100%; aspect-ratio: 2/3;" />
              <el-skeleton-item variant="text" style="margin-top: 8px;" />
              <el-skeleton-item variant="text" style="width: 60%; margin-top: 4px;" />
            </template>
          </el-skeleton>
        </div>
        <div v-else class="movie-grid">
          <MovieCard
            v-for="movie in recommendations"
            :key="movie.id"
            :movie="movie"
          />
        </div>
      </section>

      <!-- 最近浏览 -->
      <section v-if="recentMovies.length > 0" class="section">
        <div class="section-header">
          <h2>最近浏览</h2>
        </div>
        <div class="movie-grid">
          <MovieCard
            v-for="movie in recentMovies"
            :key="movie.id"
            :movie="movie"
          />
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { VideoCamera, Search } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { useMovieStore } from '@/stores/movie'
import { recommendationApi } from '@/api/recommendation'
import MovieCard from '@/components/MovieCard.vue'
import { getRecentMovies } from '@/utils/recentMovies'

const router = useRouter()
const userStore = useUserStore()
const movieStore = useMovieStore()

const searchKeyword = ref('')
const loading = ref(false)
const newMovies = ref([])
const popularMovies = ref([])
const recommendations = ref([])
const recentMovies = ref([])

const refreshRecentMovies = () => {
  recentMovies.value = getRecentMovies(userStore.userId)
}

// 加载首页数据
const loadHomeData = async () => {
  loading.value = true
  try {
    const [newData, popularData] = await Promise.all([
      movieStore.fetchNewMovies(8),
      movieStore.fetchPopularMovies(8)
    ])
    newMovies.value = newData
    popularMovies.value = popularData
    
    if (userStore.isLoggedIn) {
      recommendations.value = await recommendationApi.getRecommendations(userStore.userId, 8)
    }
  } catch (error) {
    console.error('加载首页数据失败:', error)
  } finally {
    loading.value = false
  }
}

let suggestTimer = null
const fetchSearchSuggestions = (queryString, cb) => {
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

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ name: 'Search', query: { q: searchKeyword.value } })
  }
}

const viewAll = (type) => {
  router.push({ name: 'MovieList', query: { type } })
}

const handleLogout = () => {
  userStore.logout()
  router.push('/')
}

onMounted(() => {
  userStore.restoreUser()
  refreshRecentMovies()
  loadHomeData()
})

watch(() => userStore.userId, () => {
  refreshRecentMovies()
})
</script>

<style scoped>
.home {
  min-height: 100vh;
  background: #f5f7fa;
}

.header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 16px 24px;
  display: flex;
  align-items: center;
  gap: 32px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: bold;
  color: #409eff;
  cursor: pointer;
}

.search-box {
  flex: 1;
  max-width: 500px;
  display: flex;
  gap: 12px;
  align-items: center;
}

.search-box .header-search-input {
  flex: 1;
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

.skeleton-grid {
  min-height: 320px;
}

.user-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 32px 24px;
}

.section {
  margin-bottom: 48px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
}

.movie-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 20px;
}
</style>