<template>
  <div class="profile-page">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span>个人中心</span>
          <div class="header-actions">
            <el-button @click="$router.push('/favorites')">我的收藏</el-button>
            <el-button type="primary" @click="showEditDialog = true">编辑资料</el-button>
          </div>
        </div>
      </template>
      <div class="user-info">
        <el-avatar :size="80" :src="userStore.userInfo?.avatar">
          {{ userStore.nickname?.charAt(0) }}
        </el-avatar>
        <div class="info">
          <h3>{{ userStore.nickname }}</h3>
          <p>{{ userStore.username }}</p>
          <p>{{ userStore.userInfo?.email }}</p>
        </div>
      </div>
      <el-divider />
      <div class="stats">
        <div class="stat-item">
          <span class="label">评分数量</span>
          <span class="value">{{ ratingStats.totalRatings || 0 }}</span>
        </div>
        <div class="stat-item">
          <span class="label">平均评分</span>
          <span class="value">{{ ratingStats.averageRating?.toFixed(1) || '0.0' }}</span>
        </div>
        <div class="stat-item">
          <span class="label">最高评分</span>
          <span class="value">{{ ratingStats.maxRating?.toFixed(1) || '0.0' }}</span>
        </div>
      </div>
    </el-card>

    <!-- 评分历史 -->
    <el-card class="history-card">
      <template #header>
        <div class="card-header">
          <span>我的评分</span>
        </div>
      </template>
      <div v-loading="loading" class="rating-list">
        <el-empty v-if="ratings.length === 0 && !loading" description="暂无评分记录" />
        <div v-for="item in ratings" :key="item.ratingId" class="rating-item">
          <div class="movie-info" @click="goToMovie(item.movieId)">
            <h4>{{ item.movieTitle }}</h4>
            <RatingDisplay :rating="item.movieRating" />
          </div>
          <div class="user-rating">
            <span>我的评分：</span>
            <el-rate v-model="item.rating" disabled show-score text-color="#ff9900" />
            <span class="time">{{ formatTime(item.timestamp) }}</span>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 编辑资料对话框 -->
    <el-dialog v-model="showEditDialog" title="编辑资料" width="500px">
      <el-form :model="editForm" :rules="editRules" ref="editFormRef" label-width="80px">
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="editForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editForm.email" placeholder="请输入邮箱" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ratingApi } from '@/api/rating'
import { userApi } from '@/api/user'
import { ElMessage } from 'element-plus'
import RatingDisplay from '@/components/RatingDisplay.vue'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const saving = ref(false)
const showEditDialog = ref(false)
const editFormRef = ref()

const ratings = ref([])
const ratingStats = ref({
  totalRatings: 0,
  avgRating: 0,
  maxRating: 0
})

const editForm = reactive({
  nickname: '',
  email: ''
})

const editRules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 1, max: 20, message: '昵称长度在 1 到 20 个字符', trigger: 'blur' },
    { pattern: /^\S+$/, message: '昵称不能包含空格', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

// 加载用户评分数据
const loadRatings = async () => {
  if (!userStore.userId) return
  
  loading.value = true
  try {
    // 加载评分统计
    const stats = await ratingApi.getUserRatingStats(userStore.userId)
    ratingStats.value = stats

    // 加载评分列表
    const list = await ratingApi.getUserTopRatings(userStore.userId, 20)
    ratings.value = list
  } catch (error) {
    console.error('加载评分数据失败:', error)
  } finally {
    loading.value = false
  }
}

// 打开编辑对话框
const openEditDialog = () => {
  editForm.nickname = userStore.nickname
  editForm.email = userStore.userInfo?.email || ''
  showEditDialog.value = true
}

// 保存用户信息
const handleSave = async () => {
  try {
    await editFormRef.value.validate()
  } catch (error) {
    console.error('表单验证失败:', error)
    return
  }

  saving.value = true
  try {
    await userStore.updateUserInfo(editForm)
    ElMessage.success('保存成功')
    showEditDialog.value = false
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败，请稍后重试')
  } finally {
    saving.value = false
  }
}

// 跳转到电影详情
const goToMovie = (movieId) => {
  router.push(`/movie/${movieId}`)
}

// 格式化时间
const formatTime = (timestamp) => {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  return date.toLocaleDateString('zh-CN')
}

onMounted(() => {
  loadRatings()
})
</script>

<style scoped>
.profile-page {
  max-width: 1000px;
  margin: 40px auto;
  padding: 0 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 18px;
  font-weight: 600;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.profile-card {
  margin-bottom: 24px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.info h3 {
  margin: 0 0 8px 0;
  font-size: 20px;
}

.info p {
  margin: 4px 0;
  color: #909399;
  font-size: 14px;
}

.stats {
  display: flex;
  gap: 40px;
}

.stat-item {
  text-align: center;
  flex: 1;
}

.stat-item .label {
  display: block;
  color: #909399;
  font-size: 14px;
  margin-bottom: 8px;
}

.stat-item .value {
  display: block;
  font-size: 24px;
  font-weight: 600;
  color: #409eff;
}

.history-card {
  margin-bottom: 24px;
}

.rating-list {
  min-height: 200px;
}

.rating-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #ebeef5;
  transition: background-color 0.3s;
}

.rating-item:hover {
  background-color: #f5f7fa;
}

.rating-item:last-child {
  border-bottom: none;
}

.movie-info {
  flex: 1;
  cursor: pointer;
}

.movie-info h4 {
  margin: 0 0 8px 0;
  font-size: 16px;
  font-weight: 500;
}

.movie-info:hover h4 {
  color: #409eff;
}

.user-rating {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
  font-size: 14px;
}

.user-rating .time {
  color: #909399;
  font-size: 12px;
}
</style>