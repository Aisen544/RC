<template>
  <div class="entity-page">
    <div class="toolbar">
      <el-input
        v-model="filters.keyword"
        class="toolbar-keyword"
        placeholder="搜索标题 / 简介 / ID"
        clearable
        @keyup.enter="onSearch"
      />
      <el-select
        v-model="filters.source"
        class="toolbar-source"
        placeholder="数据来源"
        clearable
        @change="onSearch"
      >
        <el-option label="全部来源" :value="''" />
        <el-option label="movielens" value="movielens" />
        <el-option label="crawler" value="crawler" />
      </el-select>
      <el-select v-model="filters.sortBy" style="width: 130px" @change="onSearch">
        <el-option label="创建时间" value="createdAt" />
        <el-option label="上映日期" value="releaseDate" />
        <el-option label="评分" value="rating" />
        <el-option label="ID" value="id" />
      </el-select>
      <el-select v-model="filters.sortOrder" style="width: 100px" @change="onSearch">
        <el-option label="降序" value="desc" />
        <el-option label="升序" value="asc" />
      </el-select>
      <el-button @click="advancedVisible = !advancedVisible">
        {{ advancedVisible ? '收起高级筛选' : '高级筛选' }}
      </el-button>
      <el-button type="primary" :loading="loading" @click="onSearch">查询</el-button>
      <el-button @click="onReset">重置</el-button>
      <el-button v-if="loadFailed" type="warning" @click="load">重试加载</el-button>
      <el-button :loading="templateLoading" @click="onDownloadTemplate">下载导入模板</el-button>
      <el-button :loading="importing" @click="onPickImportFile">导入Excel</el-button>
      <el-button type="success" @click="openCreate">新建影片</el-button>
      <input
        ref="importInputRef"
        class="hidden-import-input"
        type="file"
        accept=".xlsx"
        @change="onImportFileChange"
      />
    </div>

    <el-card v-show="advancedVisible" class="advanced-card" shadow="never">
      <el-form :model="filters" label-width="96px" class="advanced-form">
        <el-form-item label="上映区间">
          <el-date-picker
            v-model="filters.releaseDateRange"
            type="daterange"
            value-format="YYYY-MM-DD"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            unlink-panels
            clearable
          />
        </el-form-item>
        <el-form-item label="评分区间">
          <el-slider
            v-model="filters.ratingRange"
            range
            :min="0"
            :max="10"
            :step="0.5"
            show-input
            :show-input-controls="false"
          />
        </el-form-item>
        <el-form-item label="时长区间">
          <el-slider
            v-model="filters.runtimeRange"
            range
            :min="0"
            :max="300"
            :step="5"
            show-input
            :show-input-controls="false"
          />
        </el-form-item>
        <el-form-item label="海报">
          <el-select v-model="filters.hasPoster" style="width: 180px" clearable>
            <el-option label="全部" value="" />
            <el-option label="有海报" value="true" />
            <el-option label="无海报" value="false" />
          </el-select>
        </el-form-item>
        <el-form-item label="每页条数">
          <el-radio-group v-model="pagination.size" @change="onPageSizeChange">
            <el-radio-button :label="10">10</el-radio-button>
            <el-radio-button :label="20">20</el-radio-button>
            <el-radio-button :label="50">50</el-radio-button>
            <el-radio-button :label="100">100</el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>
    </el-card>

    <el-table v-loading="loading" :data="tableData" border stripe empty-text="暂无数据">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
      <el-table-column label="上映日期" width="120">
        <template #default="{ row }">
          {{ formatDate(row.releaseDate) }}
        </template>
      </el-table-column>
      <el-table-column label="时长(分)" width="96">
        <template #default="{ row }">
          {{ row.runtime != null ? row.runtime : '—' }}
        </template>
      </el-table-column>
      <el-table-column label="评分" width="80">
        <template #default="{ row }">
          {{ row.rating != null ? String(row.rating) : '—' }}
        </template>
      </el-table-column>
      <el-table-column label="评分人数" width="96">
        <template #default="{ row }">
          {{ row.ratingCount != null ? row.ratingCount : '—' }}
        </template>
      </el-table-column>
      <el-table-column prop="source" label="来源" width="100" show-overflow-tooltip />
      <el-table-column label="创建时间" min-width="168">
        <template #default="{ row }">
          {{ formatAdminDateTime(row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button
            type="primary"
            link
            :disabled="actionLoadingId === row.id"
            @click="openEdit(row)"
          >
            编辑
          </el-button>
          <el-button
            type="danger"
            link
            :disabled="actionLoadingId === row.id"
            @click="onDelete(row)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :disabled="loading"
        @size-change="onPageSizeChange"
        @current-change="load"
      />
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑影片' : '新建影片'"
      width="560px"
      destroy-on-close
      @closed="onDialogClosed"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" maxlength="255" show-word-limit />
        </el-form-item>
        <el-form-item label="上映日期" prop="releaseDate">
          <el-date-picker
            v-model="form.releaseDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="可选"
            style="width: 100%"
            clearable
          />
        </el-form-item>
        <el-form-item label="时长(分钟)" prop="runtime">
          <el-input-number v-model="form.runtime" :min="0" :max="9999" style="width: 100%" />
        </el-form-item>
        <el-form-item label="海报URL" prop="posterUrl">
          <el-input v-model="form.posterUrl" type="textarea" :rows="2" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="简介" prop="overview">
          <el-input v-model="form.overview" type="textarea" :rows="4" maxlength="4000" show-word-limit />
        </el-form-item>
        <el-form-item label="数据来源" prop="source">
          <el-select v-model="form.source" placeholder="默认 movielens" style="width: 100%">
            <el-option label="movielens" value="movielens" />
            <el-option label="crawler" value="crawler" />
          </el-select>
        </el-form-item>
        <el-alert
          v-if="editingId"
          title="评分与评分人数由用户评分聚合更新，此处不在表单中修改。"
          type="info"
          :closable="false"
          show-icon
        />
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '@/api/admin'
import { useAdminPagedList } from '@/composables/useAdminPagedList'
import { useAdminListState } from '@/composables/useAdminListState'
import { buildAdminParamsBySchema } from '@/utils/adminListParams'
import { formatAdminDateTime } from '@/utils/adminFormat'

const { loading, tableData, pagination, runFetch } = useAdminPagedList()

const filters = reactive({
  keyword: '',
  source: '',
  sortBy: 'createdAt',
  sortOrder: 'desc',
  releaseDateRange: [],
  ratingRange: [0, 10],
  runtimeRange: [0, 300],
  hasPoster: ''
})
const loadFailed = ref(false)
const advancedVisible = ref(false)
const templateLoading = ref(false)
const importing = ref(false)
const importInputRef = ref(null)

const dialogVisible = ref(false)
const editingId = ref(null)
const submitting = ref(false)
const actionLoadingId = ref(null)
const formRef = ref()

const form = reactive({
  title: '',
  releaseDate: '',
  runtime: undefined,
  posterUrl: '',
  overview: '',
  source: 'movielens'
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }]
}

const { state: listState, restore } = useAdminListState('admin:movies:list', {
  filters: {
    keyword: '',
    source: '',
    sortBy: 'createdAt',
    sortOrder: 'desc',
    releaseDateRange: [],
    ratingRange: [0, 10],
    runtimeRange: [0, 300],
    hasPoster: ''
  },
  pagination: {
    page: 1,
    size: 20
  }
})

function formatDate(val) {
  if (val == null || val === '') return '—'
  if (typeof val === 'string') return val.slice(0, 10)
  return String(val)
}

function buildListParams() {
  const schema = [
    { filterKey: 'keyword', paramKey: 'keyword' },
    { filterKey: 'source', paramKey: 'source' },
    { filterKey: 'sortBy', paramKey: 'sortBy' },
    { filterKey: 'sortOrder', paramKey: 'sortOrder' },
    {
      filterKey: 'releaseDateRange',
      paramKey: 'releaseDateStart',
      transform: (range) => (Array.isArray(range) && range[0] ? range[0] : null)
    },
    {
      filterKey: 'releaseDateRange',
      paramKey: 'releaseDateEnd',
      transform: (range) => (Array.isArray(range) && range[1] ? range[1] : null)
    },
    {
      filterKey: 'ratingRange',
      paramKey: 'ratingMin',
      transform: (range) => (Array.isArray(range) ? range[0] : null)
    },
    {
      filterKey: 'ratingRange',
      paramKey: 'ratingMax',
      transform: (range) => (Array.isArray(range) ? range[1] : null)
    },
    {
      filterKey: 'runtimeRange',
      paramKey: 'runtimeMin',
      transform: (range) => (Array.isArray(range) ? range[0] : null)
    },
    {
      filterKey: 'runtimeRange',
      paramKey: 'runtimeMax',
      transform: (range) => (Array.isArray(range) ? range[1] : null)
    },
    { filterKey: 'hasPoster', paramKey: 'hasPoster' }
  ]

  return buildAdminParamsBySchema({
    pagination,
    filters,
    schema
  })
}

async function load() {
  try {
    await runFetch(() => adminApi.listMovies(buildListParams()))
    loadFailed.value = false
  } catch {
    loadFailed.value = true
  }
}

function onSearch() {
  pagination.page = 1
  load()
}

function onPageSizeChange() {
  pagination.page = 1
  load()
}

function onReset() {
  filters.keyword = ''
  filters.source = ''
  filters.sortBy = 'createdAt'
  filters.sortOrder = 'desc'
  filters.releaseDateRange = []
  filters.ratingRange = [0, 10]
  filters.runtimeRange = [0, 300]
  filters.hasPoster = ''
  pagination.page = 1
  pagination.size = 20
  load()
}

function openCreate() {
  editingId.value = null
  form.title = ''
  form.releaseDate = ''
  form.runtime = undefined
  form.posterUrl = ''
  form.overview = ''
  form.source = 'movielens'
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  form.title = row.title || ''
  form.releaseDate = row.releaseDate ? String(row.releaseDate).slice(0, 10) : ''
  form.runtime = row.runtime != null ? row.runtime : undefined
  form.posterUrl = row.posterUrl || ''
  form.overview = row.overview || ''
  form.source = row.source || 'movielens'
  dialogVisible.value = true
}

function onDialogClosed() {
  editingId.value = null
  formRef.value?.resetFields?.()
}

function buildPayload() {
  return {
    title: form.title.trim(),
    releaseDate: form.releaseDate || null,
    runtime: form.runtime != null ? form.runtime : null,
    posterUrl: form.posterUrl.trim() || null,
    overview: form.overview.trim() || null,
    source: form.source || 'movielens'
  }
}

async function submit() {
  await formRef.value?.validate().catch(() => Promise.reject())
  submitting.value = true
  try {
    const payload = buildPayload()
    if (editingId.value) {
      await adminApi.updateMovie(editingId.value, payload)
    } else {
      await adminApi.createMovie(payload)
    }
    dialogVisible.value = false
    await load()
  } finally {
    submitting.value = false
  }
}

async function onDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除影片「${row.title}」？此操作不可恢复。`, '删除确认', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }
  actionLoadingId.value = row.id
  try {
    await adminApi.deleteMovie(row.id)
    await load()
  } finally {
    actionLoadingId.value = null
  }
}

async function onDownloadTemplate() {
  templateLoading.value = true
  try {
    const blobData = await adminApi.downloadMovieImportTemplate()
    const blob = blobData instanceof Blob ? blobData : new Blob([blobData])
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = 'movie-import-template.xlsx'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  } finally {
    templateLoading.value = false
  }
}

function onPickImportFile() {
  importInputRef.value?.click()
}

async function onImportFileChange(event) {
  const target = event.target
  const file = target?.files?.[0]
  if (!file) return
  const lowerName = file.name.toLowerCase()
  if (!lowerName.endsWith('.xlsx')) {
    ElMessage.warning('仅支持 .xlsx 文件')
    target.value = ''
    return
  }

  importing.value = true
  try {
    const res = await adminApi.importMoviesExcel(file)
    const failedCount = res.failedCount || 0
    const insertedCount = res.insertedCount || 0
    const updatedCount = res.updatedCount || 0
    const neo4jStatus = res.neo4jSyncStatus || 'UNKNOWN'
    ElMessage.success(
      `导入完成：新增 ${insertedCount}，更新 ${updatedCount}，失败 ${failedCount}，图谱同步 ${neo4jStatus}`
    )
    await load()
  } finally {
    importing.value = false
    target.value = ''
  }
}

onMounted(() => {
  restore()
  Object.assign(filters, listState.filters)
  pagination.page = listState.pagination.page || 1
  pagination.size = listState.pagination.size || 20
  load()
})

watch(
  () => filters,
  (val) => {
    Object.assign(listState.filters, val)
  },
  { deep: true }
)

watch(
  () => ({ page: pagination.page, size: pagination.size }),
  (val) => {
    listState.pagination.page = val.page
    listState.pagination.size = val.size
  },
  { deep: true }
)
</script>

<style scoped>
.entity-page {
  max-width: 1280px;
}

.toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.toolbar-keyword {
  width: 220px;
  max-width: 100%;
}

.toolbar-source {
  width: 140px;
}

.advanced-card {
  margin-bottom: 16px;
}

.advanced-form :deep(.el-form-item) {
  margin-bottom: 14px;
}

.advanced-form :deep(.el-slider) {
  max-width: 560px;
}

.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.hidden-import-input {
  display: none;
}
</style>
