<template>
  <div class="entity-page">
    <div class="toolbar">
      <el-input
        v-model="filters.keyword"
        class="toolbar-keyword"
        placeholder="搜索内容 / 用户ID / 影片ID"
        clearable
        @keyup.enter="onSearch"
      />
      <el-input-number
        v-model="filters.movieId"
        class="toolbar-num"
        :min="1"
        :controls="false"
        placeholder="影片ID"
      />
      <el-input-number
        v-model="filters.userId"
        class="toolbar-num"
        :min="1"
        :controls="false"
        placeholder="用户ID"
      />
      <el-button @click="advancedVisible = !advancedVisible">
        {{ advancedVisible ? '收起高级筛选' : '高级筛选' }}
      </el-button>
      <el-button type="primary" :loading="loading" @click="onSearch">查询</el-button>
      <el-button @click="onReset">重置</el-button>
      <el-button v-if="loadFailed" type="warning" @click="load">重试加载</el-button>
    </div>

    <el-card v-show="advancedVisible" class="advanced-card" shadow="never">
      <el-form :model="filters" label-width="96px" class="advanced-form">
        <el-form-item label="排序字段">
          <el-select v-model="filters.sortBy" style="width: 180px" @change="onSearch">
            <el-option label="创建时间" value="createdAt" />
            <el-option label="ID" value="id" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序方式">
          <el-segmented
            v-model="filters.sortOrder"
            :options="[
              { label: '降序', value: 'desc' },
              { label: '升序', value: 'asc' }
            ]"
            @change="onSearch"
          />
        </el-form-item>
        <el-form-item label="数据范围">
          <el-checkbox v-model="filters.includeDeleted" @change="onIncludeDeletedChange">
            包含已删除
          </el-checkbox>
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
      <el-table-column prop="id" label="ID" width="88" />
      <el-table-column prop="movieId" label="影片ID" width="96" />
      <el-table-column prop="userId" label="用户ID" width="96" />
      <el-table-column prop="userNickname" label="用户" min-width="100" show-overflow-tooltip />
      <el-table-column label="内容" min-width="220" show-overflow-tooltip>
        <template #default="{ row }">
          {{ row.content }}
        </template>
      </el-table-column>
      <el-table-column label="创建时间" min-width="168">
        <template #default="{ row }">
          {{ formatAdminDateTime(row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="删除时间" min-width="168">
        <template #default="{ row }">
          {{ formatAdminDateTime(row.deletedAt) }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="88">
        <template #default="{ row }">
          <el-tag v-if="isSoftDeleted(row)" type="info" size="small">已删除</el-tag>
          <el-tag v-else type="success" size="small">正常</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button
            type="danger"
            link
            :disabled="isSoftDeleted(row) || actionLoadingId === row.id"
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
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, watch } from 'vue'
import { ElMessageBox } from 'element-plus'
import { adminApi } from '@/api/admin'
import { useAdminPagedList } from '@/composables/useAdminPagedList'
import { useAdminListState } from '@/composables/useAdminListState'
import { buildAdminParamsBySchema } from '@/utils/adminListParams'
import { formatAdminDateTime, isSoftDeleted } from '@/utils/adminFormat'

const { loading, tableData, pagination, runFetch } = useAdminPagedList()

const filters = reactive({
  keyword: '',
  movieId: undefined,
  userId: undefined,
  sortBy: 'createdAt',
  sortOrder: 'desc',
  includeDeleted: false
})

const actionLoadingId = ref(null)
const loadFailed = ref(false)
const advancedVisible = ref(false)
const { state: listState, restore } = useAdminListState('admin:comments:list', {
  filters: {
    keyword: '',
    movieId: undefined,
    userId: undefined,
    sortBy: 'createdAt',
    sortOrder: 'desc',
    includeDeleted: false
  },
  pagination: {
    page: 1,
    size: 20
  }
})

function buildParams() {
  const filterSchema = [
    { filterKey: 'keyword', paramKey: 'keyword' },
    { filterKey: 'movieId', paramKey: 'movieId' },
    { filterKey: 'userId', paramKey: 'userId' },
    { filterKey: 'sortBy', paramKey: 'sortBy' },
    { filterKey: 'sortOrder', paramKey: 'sortOrder' },
    { filterKey: 'includeDeleted', paramKey: 'includeDeleted' }
  ]
  return buildAdminParamsBySchema({
    pagination,
    filters,
    schema: filterSchema
  })
}

async function load() {
  try {
    await runFetch(() => adminApi.listComments(buildParams()))
    loadFailed.value = false
  } catch {
    loadFailed.value = true
  }
}

function onSearch() {
  pagination.page = 1
  load()
}

function onIncludeDeletedChange() {
  pagination.page = 1
  load()
}

function onPageSizeChange() {
  pagination.page = 1
  load()
}

function onReset() {
  filters.keyword = ''
  filters.movieId = undefined
  filters.userId = undefined
  filters.sortBy = 'createdAt'
  filters.sortOrder = 'desc'
  filters.includeDeleted = false
  pagination.page = 1
  pagination.size = 20
  load()
}

async function onDelete(row) {
  if (isSoftDeleted(row)) return
  try {
    await ElMessageBox.confirm(
      `确定软删除该条评论（ID ${row.id}）？`,
      '删除确认',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
  } catch {
    return
  }
  actionLoadingId.value = row.id
  try {
    await adminApi.deleteComment(row.id)
    await load()
  } finally {
    actionLoadingId.value = null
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

.toolbar-num {
  width: 120px;
}

.advanced-card {
  margin-bottom: 16px;
}

.advanced-form :deep(.el-form-item) {
  margin-bottom: 14px;
}

.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
