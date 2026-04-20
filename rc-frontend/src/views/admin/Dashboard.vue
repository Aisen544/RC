<template>
  <div class="admin-dashboard">
    <h2 class="page-title">系统首页</h2>
    <p class="hint">管理端实时聚合统计（最近 7 天口径）。</p>
    <el-row :gutter="16" class="cards">
      <el-col :xs="24" :sm="12" :md="8">
        <el-card shadow="never">
          <div class="card-title">会话</div>
          <div class="card-body">
            当前管理员：<strong>{{ adminStore.adminNickname }}</strong>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="8">
        <el-card shadow="never">
          <div class="card-title">角色</div>
          <div class="card-body">
            {{ adminStore.adminInfo?.role || '—' }}
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="8">
        <el-card shadow="never">
          <div class="card-title">说明</div>
          <div class="card-body text-muted">
            数据刷新时间：{{ stats.since ? formatDateTime(stats.since) : '—' }}
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="cards stats-cards" v-loading="loading">
      <el-col :xs="24" :sm="12" :md="8">
        <el-card shadow="hover">
          <div class="card-title">用户总数</div>
          <div class="metric">{{ stats.totalUsers ?? 0 }}</div>
          <div class="metric-sub">近7天新增 {{ stats.newUsers7d ?? 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="8">
        <el-card shadow="hover">
          <div class="card-title">影片总数</div>
          <div class="metric">{{ stats.totalMovies ?? 0 }}</div>
          <div class="metric-sub">近7天新增 {{ stats.newMovies7d ?? 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="8">
        <el-card shadow="hover">
          <div class="card-title">评论总数</div>
          <div class="metric">{{ stats.totalComments ?? 0 }}</div>
          <div class="metric-sub">近7天新增 {{ stats.newComments7d ?? 0 }}</div>
        </el-card>
      </el-col>
    </el-row>
    <div class="ops">
      <el-button type="primary" :loading="loading" @click="loadStats">刷新统计</el-button>
    </div>

    <el-row :gutter="16" class="charts-row">
      <el-col :xs="24" :md="14">
        <el-card shadow="never">
          <template #header>
            <div class="chart-title">总量对比</div>
          </template>
          <div ref="totalChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="10">
        <el-card shadow="never">
          <template #header>
            <div class="chart-title">近7天新增占比</div>
          </template>
          <div ref="incrementChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import * as echarts from 'echarts'
import { useAdminStore } from '@/stores/admin'
import { adminApi } from '@/api/admin'
import { formatAdminDateTime as formatDateTime } from '@/utils/adminFormat'

const adminStore = useAdminStore()
const loading = ref(false)
const totalChartRef = ref(null)
const incrementChartRef = ref(null)
let totalChart = null
let incrementChart = null
const stats = reactive({
  totalUsers: 0,
  totalMovies: 0,
  totalComments: 0,
  newUsers7d: 0,
  newMovies7d: 0,
  newComments7d: 0,
  since: null
})

const totalOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: {
    type: 'category',
    data: ['用户', '影片', '评论']
  },
  yAxis: { type: 'value' },
  series: [
    {
      type: 'bar',
      barMaxWidth: 46,
      data: [stats.totalUsers, stats.totalMovies, stats.totalComments],
      itemStyle: {
        color: '#409EFF'
      },
      label: {
        show: true,
        position: 'top'
      }
    }
  ],
  grid: { left: 30, right: 10, top: 30, bottom: 24 }
}))

const incrementOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0 },
  series: [
    {
      name: '近7天新增',
      type: 'pie',
      radius: ['45%', '70%'],
      avoidLabelOverlap: true,
      data: [
        { value: stats.newUsers7d, name: '用户' },
        { value: stats.newMovies7d, name: '影片' },
        { value: stats.newComments7d, name: '评论' }
      ]
    }
  ]
}))

function renderCharts() {
  if (!totalChartRef.value || !incrementChartRef.value) return
  if (!totalChart) totalChart = echarts.init(totalChartRef.value)
  if (!incrementChart) incrementChart = echarts.init(incrementChartRef.value)
  totalChart.setOption(totalOption.value)
  incrementChart.setOption(incrementOption.value)
}

function resizeCharts() {
  totalChart?.resize()
  incrementChart?.resize()
}

async function loadStats() {
  loading.value = true
  try {
    const data = await adminApi.getDashboardStats()
    stats.totalUsers = data.totalUsers ?? 0
    stats.totalMovies = data.totalMovies ?? 0
    stats.totalComments = data.totalComments ?? 0
    stats.newUsers7d = data.newUsers7d ?? 0
    stats.newMovies7d = data.newMovies7d ?? 0
    stats.newComments7d = data.newComments7d ?? 0
    stats.since = data.since || null
    await nextTick()
    renderCharts()
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadStats()
  window.addEventListener('resize', resizeCharts)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)
  totalChart?.dispose()
  incrementChart?.dispose()
  totalChart = null
  incrementChart = null
})

watch(
  () => [
    stats.totalUsers,
    stats.totalMovies,
    stats.totalComments,
    stats.newUsers7d,
    stats.newMovies7d,
    stats.newComments7d
  ],
  () => {
    renderCharts()
  }
)
</script>

<style scoped>
.admin-dashboard {
  max-width: 960px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px;
}

.hint {
  margin: 16px 0 24px;
  color: #606266;
  line-height: 1.6;
}

.cards {
  margin-top: 8px;
}

.card-title {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}

.card-body {
  font-size: 15px;
}

.metric {
  font-size: 28px;
  font-weight: 700;
}

.metric-sub {
  margin-top: 4px;
  font-size: 13px;
  color: #909399;
}

.text-muted {
  color: #606266;
  font-size: 14px;
  line-height: 1.5;
}

.stats-cards {
  margin-top: 16px;
}

.ops {
  margin-top: 16px;
}

.charts-row {
  margin-top: 16px;
}

.chart-title {
  font-size: 14px;
  color: #606266;
}

.chart-box {
  height: 320px;
}
</style>
