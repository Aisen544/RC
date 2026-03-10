<template>
  <div class="movie-list-page">
    <div class="header">
      <div class="header-content">
        <div class="logo" @click="$router.push('/')">
          <el-icon><VideoCamera /></el-icon>
          <span>智能电影推荐</span>
        </div>
        <div class="title">
          {{ pageTitle }}
        </div>
        <div class="actions">
          <el-button text @click="$router.push('/')">返回首页</el-button>
        </div>
      </div>
    </div>

    <div class="content">
      <div class="list-header">
        <h2>{{ pageTitle }}</h2>
      </div>

      <el-empty v-if="!loading && movies.length === 0" description="暂无数据" />

      <div v-else class="movie-grid">
        <MovieCard
          v-for="movie in movies"
          :key="movie.id"
          :movie="movie"
        />
      </div>

      <div v-if="showPagination" class="pagination-wrapper">
        <el-pagination
          background
          layout="prev, pager, next, jumper, ->, total"
          :page-size="pageSize"
          :current-page="page"
          :total="total"
          @current-change="handlePageChange"
        />
      </div>

      <div v-if="loading" class="loading-mask">
        <el-icon class="loading-icon"><Loading /></el-icon>
        <span>加载中...</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { VideoCamera, Loading } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { movieApi } from '@/api/movie'
import { recommendationApi } from '@/api/recommendation'
import MovieCard from '@/components/MovieCard.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const type = ref(route.query.type || 'popular')
const page = ref(1)
const pageSize = ref(20)
const total = ref(0)
const movies = ref([])
const allMovies = ref([]) // 用于本地分页（例如新片）
const loading = ref(false)

const pageTitle = computed(() => {
  switch (type.value) {
    case 'latest':
      return '最新电影 - 全部'
    case 'recommended':
      return '为你推荐 - 全部'
    case 'new':
      return '新片推荐 - 全部'
    default:
      return '热门电影 - 全部'
  }
})

const showPagination = computed(() => {
  // 新片也使用前端本地分页
  return type.value === 'popular' || type.value === 'latest' || type.value === 'recommended' || type.value === 'new'
})

const applyLocalPage = () => {
  const list = Array.isArray(allMovies.value) ? allMovies.value : []
  const from = (page.value - 1) * pageSize.value
  const to = from + pageSize.value
  movies.value = list.slice(from, to)
}

const loadData = async () => {
  loading.value = true
  try {
    if (type.value === 'popular') {
      const [list, count] = await Promise.all([
        movieApi.getPopularMovies({ page: page.value, size: pageSize.value }),
        movieApi.getPopularMoviesCount()
      ])
      movies.value = list || []
      total.value = count || 0
    } else if (type.value === 'latest') {
      const [list, count] = await Promise.all([
        movieApi.getLatestMovies({ page: page.value, size: pageSize.value }),
        movieApi.getLatestMoviesCount()
      ])
      movies.value = list || []
      total.value = count || 0
    } else if (type.value === 'recommended') {
      if (!userStore.isLoggedIn) {
        ElMessage.warning('请先登录后查看推荐列表')
        router.push({ name: 'Login', query: { redirect: route.fullPath } })
        return
      }
      const data = await recommendationApi.getRecommendationsPaged(
        userStore.userId,
        page.value,
        pageSize.value
      )
      movies.value = data.list || []
      total.value = data.total || movies.value.length
    } else if (type.value === 'new') {
      // 新片一次性拉取，前端本地分页
      const list = await movieApi.getNewMovies()
      allMovies.value = Array.isArray(list) ? list : []
      total.value = allMovies.value.length
      applyLocalPage()
    } else {
      const list = await movieApi.getMovies({ page: page.value, size: pageSize.value })
      movies.value = Array.isArray(list) ? list : []
      total.value = movies.value.length
    }
  } catch (error) {
    console.error('加载电影列表失败:', error)
    ElMessage.error('加载电影列表失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const handlePageChange = (newPage) => {
  page.value = newPage
  if (type.value === 'new') {
    applyLocalPage()
  } else {
    loadData()
  }
}

watch(
  () => route.query.type,
  (newType) => {
    type.value = newType || 'popular'
    page.value = 1
    loadData()
  }
)

onMounted(() => {
  type.value = route.query.type || 'popular'
  page.value = 1
  loadData()
})
</script>

<style scoped>
.movie-list-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 16px 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  color: #409eff;
  cursor: pointer;
}

.title {
  flex: 1;
  text-align: center;
  font-size: 18px;
  font-weight: 500;
}

.actions {
  min-width: 100px;
  display: flex;
  justify-content: flex-end;
}

.content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
  position: relative;
}

.list-header {
  margin-bottom: 20px;
}

.list-header h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
}

.movie-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 20px;
}

.pagination-wrapper {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}

.loading-mask {
  position: absolute;
  inset: 0;
  background: rgba(255, 255, 255, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 14px;
  color: #606266;
}

.loading-icon {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>

