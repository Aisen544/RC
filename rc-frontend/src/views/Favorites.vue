<template>
  <div class="favorites-page">
    <div class="top-nav">
      <span class="nav-logo" @click="$router.push('/')">智能电影推荐</span>
      <div class="nav-links">
        <el-link type="primary" @click="$router.push('/')">首页</el-link>
        <el-link type="primary" @click="$router.push('/profile')">个人中心</el-link>
      </div>
    </div>
    <div class="inner">
      <div class="page-header">
        <h1>我的收藏</h1>
        <p class="subtitle">共 {{ list.length }} 部电影</p>
      </div>
      <div v-loading="loading" class="content">
      <el-empty v-if="list.length === 0 && !loading" description="暂无收藏，去首页发现喜欢的电影吧">
        <el-button type="primary" @click="$router.push('/')">去首页</el-button>
      </el-empty>
      <div v-else class="movie-grid">
        <MovieCard
          v-for="movie in list"
          :key="movie.id"
          :movie="movie"
        />
      </div>
    </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { favoriteApi } from '@/api/favorite'
import MovieCard from '@/components/MovieCard.vue'

const userStore = useUserStore()
const loading = ref(false)
const list = ref([])

const loadFavorites = async () => {
  if (!userStore.userId) return
  loading.value = true
  try {
    list.value = await favoriteApi.listByUser(userStore.userId) || []
  } catch (error) {
    console.error('加载收藏失败:', error)
    list.value = []
    // 错误提示由 axios 拦截器统一处理
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  userStore.restoreUser()
  loadFavorites()
})
</script>

<style scoped>
.favorites-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.top-nav {
  background: white;
  padding: 12px 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.nav-logo {
  font-weight: 600;
  color: #409eff;
  cursor: pointer;
}

.nav-links {
  display: flex;
  gap: 16px;
}

.inner {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h1 {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
}

.subtitle {
  margin: 0;
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.movie-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 20px;
}
</style>
