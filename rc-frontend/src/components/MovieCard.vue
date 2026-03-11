<template>
  <el-card class="movie-card" :body-style="{ padding: '0' }" @click="goToDetail">
    <div class="poster-wrapper">
      <el-image
        :src="movie.posterUrl || '/default-poster.svg'"
        fit="cover"
        class="poster"
        lazy
      >
        <template #error>
          <div class="image-slot">
            <el-icon><Picture /></el-icon>
          </div>
        </template>
      </el-image>
      <div v-if="showRating" class="rating-badge">
        <el-icon><StarFilled /></el-icon>
        {{ movie.rating?.toFixed(1) || 'N/A' }}
      </div>
    </div>
    <div class="info">
      <h3 class="title" :title="movie.title">{{ movie.title }}</h3>
      <p class="meta">
        <span v-if="movie.releaseDate">{{ formatDate(movie.releaseDate) }}</span>
        <span v-if="movie.runtime">{{ movie.runtime }}分钟</span>
      </p>
      <div v-if="movie.genres && movie.genres.length" class="genres">
        <el-tag
          v-for="genre in movie.genres.slice(0, 3)"
          :key="genre"
          size="small"
          type="info"
        >
          {{ genre }}
        </el-tag>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { Picture, StarFilled } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'

const props = defineProps({
  movie: {
    type: Object,
    required: true
  },
  showRating: {
    type: Boolean,
    default: true
  }
})

const router = useRouter()

const goToDetail = () => {
  router.push(`/movie/${props.movie.id}`)
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).getFullYear()
}
</script>

<style scoped>
.movie-card {
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 8px;
  overflow: hidden;
}

.movie-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.poster-wrapper {
  position: relative;
  aspect-ratio: 2/3;
  overflow: hidden;
}

.poster {
  width: 100%;
  height: 100%;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f5f5;
  color: #909399;
}

.rating-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  background: rgba(0, 0, 0, 0.7);
  color: #f5d060;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 4px;
}

.info {
  padding: 12px;
}

.title {
  margin: 0 0 8px 0;
  font-size: 14px;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.meta {
  margin: 0 0 8px 0;
  font-size: 12px;
  color: #909399;
  display: flex;
  gap: 8px;
}

.genres {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}
</style>