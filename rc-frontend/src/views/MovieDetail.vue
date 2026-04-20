<template>
  <div class="movie-detail">
    <div v-loading="loading" class="container">
      <!-- 返回按钮 -->
      <el-button @click="goBack" class="back-btn">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>

      <div v-if="movie" class="content">
        <!-- 电影头部信息 -->
        <el-card class="movie-header-card">
          <div class="movie-header">
            <div class="poster">
              <el-image 
                :src="movie.posterUrl || '/default-poster.svg'" 
                fit="cover"
                :preview-src-list="movie.posterUrl ? [movie.posterUrl] : []"
              >
                <template #error>
                  <div class="image-error">
                    <el-icon size="80"><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
            </div>
            <div class="info">
              <h1>{{ movie.title }}</h1>
              <div class="meta">
                <span v-if="movie.releaseDate">{{ formatDate(movie.releaseDate) }}</span>
                <span v-if="movie.runtime">{{ movie.runtime }}分钟</span>
                <span v-if="movie.source" class="source">{{ getSourceText(movie.source) }}</span>
              </div>
              <div class="rating-section">
                <RatingDisplay 
                  :rating="movie.rating" 
                  :rating-count="movie.ratingCount"
                  :show-count="true"
                />
              </div>
              <p v-if="movie.overview" class="overview">{{ movie.overview }}</p>
              
              <!-- 类型标签 -->
              <div v-if="genres && genres.length" class="genres">
                <el-tag
                  v-for="genre in genres"
                  :key="genre.id"
                  type="info"
                  size="large"
                >
                  {{ genre.name }}
                </el-tag>
              </div>

              <!-- 操作按钮 -->
              <div class="actions">
                <template v-if="!userStore.isLoggedIn">
                  <el-button type="primary" @click="$router.push('/login')">
                    登录后评分
                  </el-button>
                  <el-button @click="$router.push('/login')">登录后收藏</el-button>
                </template>
                <template v-else>
                  <el-button 
                    v-if="!userRating"
                    type="primary" 
                    @click="showRatingDialog = true"
                  >
                    <el-icon><Star /></el-icon>
                    我要评分
                  </el-button>
                  <el-button 
                    v-else 
                    type="success"
                    @click="showRatingDialog = true"
                  >
                    <el-icon><Edit /></el-icon>
                    修改评分 ({{ userRating.rating }})
                  </el-button>
                  <el-button
                    :type="isFavorited ? 'warning' : 'default'"
                    :loading="favoriting"
                    @click="toggleFavorite"
                  >
                    <el-icon><StarFilled v-if="isFavorited" /><Star v-else /></el-icon>
                    {{ isFavorited ? '已收藏' : '收藏' }}
                  </el-button>
                </template>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 电影详情信息 -->
        <el-row :gutter="24" class="detail-row">
          <el-col :span="16">
            <!-- 电影详细信息 -->
            <el-card class="detail-card">
              <template #header>
                <span class="card-title">电影信息</span>
              </template>
              <el-descriptions :column="2" border>
                <el-descriptions-item label="电影标题">{{ movie.title }}</el-descriptions-item>
                <el-descriptions-item label="上映日期">
                  {{ movie.releaseDate ? formatDate(movie.releaseDate) : '未知' }}
                </el-descriptions-item>
                <el-descriptions-item label="时长">
                  {{ movie.runtime ? `${movie.runtime} 分钟` : '未知' }}
                </el-descriptions-item>
                <el-descriptions-item label="平均评分">
                  <span class="rating-value">{{ movie.rating?.toFixed(1) || 'N/A' }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="评分人数">
                  {{ movie.ratingCount || 0 }} 人
                </el-descriptions-item>
                <el-descriptions-item label="数据来源">
                  {{ getSourceText(movie.source) }}
                </el-descriptions-item>
              </el-descriptions>

              <div v-if="movie.directors && movie.directors.length" class="section">
                <h4>导演</h4>
                <div class="tags">
                  <el-tag v-for="director in movie.directors" :key="director" type="success">
                    {{ director }}
                  </el-tag>
                </div>
              </div>

              <div v-if="movie.actors && movie.actors.length" class="section">
                <h4>演员</h4>
                <div class="tags">
                  <el-tag v-for="actor in movie.actors" :key="actor" type="warning">
                    {{ actor }}
                  </el-tag>
                </div>
              </div>
            </el-card>

            <!-- 用户评分列表 -->
            <el-card class="ratings-card">
              <template #header>
                <span class="card-title">用户评分</span>
              </template>
              <div v-loading="ratingsLoading">
                <el-empty v-if="movieRatings.length === 0 && !ratingsLoading" description="暂无评分" />
                <div v-else class="ratings-list">
                  <div v-for="rating in movieRatings.slice(0, 10)" :key="rating.id" class="rating-item">
                    <span class="user-id">用户 {{ rating.userId }}</span>
                    <el-rate v-model="rating.rating" disabled show-score text-color="#ff9900" />
                    <span class="time">{{ formatTime(rating.timestamp) }}</span>
                  </div>
                </div>
              </div>
            </el-card>

            <!-- 评论区 -->
            <el-card class="comments-card">
              <template #header>
                <span class="card-title">评论 ({{ comments.length }})</span>
              </template>
              <div v-if="userStore.isLoggedIn" class="comment-form">
                <el-input
                  v-model="commentContent"
                  type="textarea"
                  :rows="3"
                  placeholder="写下你的评论..."
                  maxlength="500"
                  show-word-limit
                />
                <el-button
                  type="primary"
                  :loading="submittingComment"
                  style="margin-top: 8px;"
                  @click="submitComment"
                >
                  发表评论
                </el-button>
              </div>
              <p v-else class="login-tip">登录后可发表评论</p>
              <div v-loading="commentsLoading" class="comments-list">
                <el-empty v-if="comments.length === 0 && !commentsLoading" description="暂无评论" />
                <div v-else class="comment-item" v-for="c in comments" :key="c.id">
                  <div class="comment-header">
                    <span class="comment-user">{{ c.userNickname || '用户' + c.userId }}</span>
                    <span class="comment-time">{{ formatTime(c.createdAt) }}</span>
                    <el-button
                      v-if="userStore.isLoggedIn && userStore.userId === c.userId"
                      type="danger"
                      link
                      size="small"
                      @click="deleteComment(c.id)"
                    >
                      删除
                    </el-button>
                  </div>
                  <p class="comment-content">{{ c.content }}</p>
                </div>
              </div>
            </el-card>
          </el-col>

          <el-col :span="8">
            <!-- 评分分布 -->
            <el-card class="rating-distribution-card">
              <template #header>
                <span class="card-title">评分分布</span>
              </template>
              <div v-loading="ratingsLoading">
                <div v-if="!ratingsLoading && ratingDistribution.length > 0" class="distribution">
                  <div 
                    v-for="item in ratingDistribution" 
                    :key="item.star" 
                    class="distribution-item"
                  >
                    <span class="star">{{ item.star }} 星</span>
                    <el-progress 
                      :percentage="item.percentage" 
                      :stroke-width="20"
                      :show-text="true"
                    >
                      <template #default="{ percentage }">
                        <span class="count">{{ item.count }} 人</span>
                      </template>
                    </el-progress>
                  </div>
                </div>
                <el-empty v-else description="暂无评分数据" />
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </div>

    <!-- 评分对话框 -->
    <el-dialog v-model="showRatingDialog" title="电影评分" width="400px">
      <div class="rating-dialog">
        <h3>{{ movie?.title }}</h3>
        <p>请给出你的评分：</p>
        <el-rate 
          v-model="userRatingValue" 
          :max="5" 
          allow-half 
          show-score 
          text-color="#ff9900"
          size="large"
        />
        <p class="rating-desc">{{ getRatingDescription(userRatingValue) }}</p>
      </div>
      <template #footer>
        <el-button @click="showRatingDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitRating" :loading="submitting">
          提交评分
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useMovieStore } from '@/stores/movie'
import { ratingApi } from '@/api/rating'
import { movieApi } from '@/api/movie'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Picture, Star, StarFilled, Edit } from '@element-plus/icons-vue'
import RatingDisplay from '@/components/RatingDisplay.vue'
import { addRecentMovie } from '@/utils/recentMovies'
import { favoriteApi } from '@/api/favorite'
import { commentApi } from '@/api/comment'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const movieStore = useMovieStore()

const loading = ref(false)
const ratingsLoading = ref(false)
const submitting = ref(false)
const showRatingDialog = ref(false)

const movie = ref(null)
const genres = ref([])
const movieRatings = ref([])
const userRating = ref(null)
const userRatingValue = ref(0)
const isFavorited = ref(false)
const favoriting = ref(false)
const comments = ref([])
const commentContent = ref('')
const submittingComment = ref(false)
const commentsLoading = ref(false)

// 评分分布
const ratingDistribution = computed(() => {
  if (movieRatings.value.length === 0) return []
  
  const distribution = []
  const total = movieRatings.value.length
  
  for (let i = 5; i >= 1; i--) {
    const count = movieRatings.value.filter(r => Math.floor(r.rating) === i).length
    distribution.push({
      star: i,
      count: count,
      percentage: total > 0 ? Math.round((count / total) * 100) : 0
    })
  }
  
  return distribution
})

// 加载电影详情
const loadMovieDetail = async () => {
  loading.value = true
  try {
    const movieId = route.params.id
    const data = await movieApi.getMovieDetail(movieId)
    movie.value = data.movie
    genres.value = data.genres || []
    if (movie.value) addRecentMovie(movie.value, userStore.userId)
    if (userStore.isLoggedIn) checkFavoriteStatus()
    loadComments()
  } catch (error) {
    console.error('加载电影详情失败:', error)
    ElMessage.error('加载电影详情失败')
  } finally {
    loading.value = false
  }
}

// 加载用户评分
const loadUserRating = async () => {
  if (!userStore.userId) return
  
  try {
    const data = await ratingApi.getUserRatingForMovie(userStore.userId, route.params.id)
    userRating.value = data
    userRatingValue.value = data?.rating || 0
  } catch (error) {
    // 用户未评分，忽略错误
    userRating.value = null
    userRatingValue.value = 0
  }
}

// 加载电影评分列表
const loadMovieRatings = async () => {
  ratingsLoading.value = true
  try {
    movieRatings.value = await ratingApi.getMovieRatings(route.params.id)
  } catch (error) {
    console.error('加载评分列表失败:', error)
  } finally {
    ratingsLoading.value = false
  }
}

// 收藏状态与操作
const checkFavoriteStatus = async () => {
  if (!userStore.userId || !route.params.id) return
  try {
    isFavorited.value = await favoriteApi.check(userStore.userId, Number(route.params.id))
  } catch {
    isFavorited.value = false
  }
}

const toggleFavorite = async () => {
  if (!userStore.userId || !route.params.id) return
  favoriting.value = true
  try {
    if (isFavorited.value) {
      await favoriteApi.remove(userStore.userId, Number(route.params.id))
      isFavorited.value = false
      ElMessage.success('已取消收藏')
    } else {
      await favoriteApi.add(userStore.userId, Number(route.params.id))
      isFavorited.value = true
      ElMessage.success('收藏成功')
    }
  } catch (e) {
    // 错误提示由 axios 响应拦截器统一展示
  } finally {
    favoriting.value = false
  }
}

// 评论
const loadComments = async () => {
  if (!route.params.id) return
  commentsLoading.value = true
  try {
    comments.value = await commentApi.list(route.params.id) || []
  } catch (error) {
    console.error('加载评论失败:', error)
    comments.value = []
  } finally {
    commentsLoading.value = false
  }
}

const submitComment = async () => {
  const content = commentContent.value?.trim()
  if (!content) {
    ElMessage.warning('请输入评论内容')
    return
  }
  if (!userStore.userId || !route.params.id) return
  submittingComment.value = true
  try {
    await commentApi.add(route.params.id, userStore.userId, content)
    ElMessage.success('评论成功')
    commentContent.value = ''
    await loadComments()
  } catch {
    // 拦截器已提示
  } finally {
    submittingComment.value = false
  }
}

const deleteComment = async (commentId) => {
  if (!userStore.userId) return
  try {
    await ElMessageBox.confirm('确定删除这条评论吗？', '删除评论', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await commentApi.delete(commentId, userStore.userId)
    ElMessage.success('已删除')
    await loadComments()
  } catch (e) {
    if (e === 'cancel' || e === 'close') return
    // 删除失败时拦截器已提示
  }
}

// 提交评分
const handleSubmitRating = async () => {
  if (userRatingValue.value === 0) {
    ElMessage.warning('请选择评分')
    return
  }
  
  submitting.value = true
  try {
    await ratingApi.submitRating({
      userId: userStore.userId,
      movieId: route.params.id,
      rating: userRatingValue.value
    })
    ElMessage.success('评分成功')
    showRatingDialog.value = false
    
    // 重新加载数据
    await loadMovieDetail()
    await loadUserRating()
    await loadMovieRatings()
  } catch (error) {
    console.error('提交评分失败:', error)
    ElMessage.error('提交评分失败')
  } finally {
    submitting.value = false
  }
}

// 返回上一页
const goBack = () => {
  router.back()
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

// 格式化时间
const formatTime = (timestamp) => {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  return date.toLocaleDateString('zh-CN')
}

// 获取数据来源文本
const getSourceText = (source) => {
  const sourceMap = {
    'movielens': 'MovieLens',
    'crawler': '豆瓣爬虫'
  }
  return sourceMap[source] || source
}

// 获取评分描述
const getRatingDescription = (rating) => {
  const descriptions = {
    0.5: '极差',
    1: '很差',
    1.5: '较差',
    2: '差',
    2.5: '一般',
    3: '还行',
    3.5: '不错',
    4: '推荐',
    4.5: '力荐',
    5: '神作'
  }
  return descriptions[rating] || ''
}

onMounted(async () => {
  await loadMovieDetail()
  await loadMovieRatings()
  if (userStore.isLoggedIn) {
    await loadUserRating()
  }
})
</script>

<style scoped>
.movie-detail {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 24px 0;
}

.container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}

.back-btn {
  margin-bottom: 20px;
}

.movie-header-card {
  margin-bottom: 24px;
}

.movie-header {
  display: flex;
  gap: 32px;
}

.poster {
  width: 280px;
  flex-shrink: 0;
}

.poster :deep(.el-image) {
  width: 100%;
  aspect-ratio: 2/3;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.image-error {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f5f5;
  color: #909399;
  aspect-ratio: 2/3;
  border-radius: 8px;
}

.info {
  flex: 1;
}

.info h1 {
  margin: 0 0 16px 0;
  font-size: 32px;
  font-weight: 600;
}

.meta {
  display: flex;
  gap: 16px;
  color: #909399;
  font-size: 14px;
  margin-bottom: 16px;
}

.meta .source {
  background: #f0f9ff;
  color: #409eff;
  padding: 2px 8px;
  border-radius: 4px;
}

.rating-section {
  margin-bottom: 16px;
}

.overview {
  margin: 0 0 20px 0;
  color: #606266;
  line-height: 1.8;
  font-size: 15px;
}

.genres {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 24px;
}

.actions {
  display: flex;
  gap: 12px;
}

.detail-row {
  margin-bottom: 24px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
}

.detail-card {
  margin-bottom: 24px;
}

.rating-value {
  font-size: 20px;
  font-weight: 600;
  color: #ff9900;
}

.section {
  margin-top: 24px;
}

.section h4 {
  margin: 0 0 12px 0;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.ratings-card {
  margin-bottom: 24px;
}

.comments-card {
  margin-bottom: 24px;
}

.comment-form {
  margin-bottom: 20px;
}

.login-tip {
  color: var(--el-text-color-secondary);
  font-size: 14px;
  margin-bottom: 16px;
}

.comments-list {
  min-height: 80px;
}

.comment-item {
  padding: 12px 0;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 6px;
}

.comment-user {
  font-weight: 600;
  font-size: 14px;
}

.comment-time {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.comment-content {
  margin: 0;
  font-size: 14px;
  line-height: 1.6;
  color: var(--el-text-color-regular);
}

.ratings-list {
  max-height: 400px;
  overflow-y: auto;
}

.rating-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 0;
  border-bottom: 1px solid #ebeef5;
}

.rating-item:last-child {
  border-bottom: none;
}

.rating-item .user-id {
  min-width: 80px;
  color: #606266;
  font-size: 14px;
}

.rating-item .time {
  margin-left: auto;
  color: #909399;
  font-size: 12px;
}

.rating-distribution-card {
  position: sticky;
  top: 24px;
}

.distribution {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.distribution-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.distribution-item .star {
  min-width: 60px;
  font-size: 14px;
  font-weight: 500;
}

.distribution-item .count {
  font-size: 12px;
  color: #909399;
}

.rating-dialog {
  text-align: center;
}

.rating-dialog h3 {
  margin: 0 0 16px 0;
  font-size: 18px;
}

.rating-dialog p {
  margin: 8px 0;
  color: #606266;
}

.rating-dialog .rating-desc {
  margin-top: 16px;
  font-size: 14px;
  color: #409eff;
  font-weight: 500;
}
</style>