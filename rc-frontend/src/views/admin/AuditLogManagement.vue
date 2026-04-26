<template>
  <div class="entity-page">
    <div class="toolbar">
      <el-input
        v-model="filters.keyword"
        class="toolbar-keyword"
        placeholder="搜索操作/对象/IP/操作者"
        clearable
        @keyup.enter="onSearch"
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
        <el-form-item label="管理员ID">
          <el-input-number v-model="filters.adminUserId" :min="1" :controls="false" style="width: 180px" />
        </el-form-item>
        <el-form-item label="操作类型">
          <el-input v-model="filters.action" placeholder="如 RESET_PASSWORD" style="width: 220px" clearable />
        </el-form-item>
        <el-form-item label="对象类型">
          <el-input v-model="filters.targetType" placeholder="如 USER/COMMENT/SYSTEM" style="width: 220px" clearable />
        </el-form-item>
        <el-form-item label="时间区间">
          <el-date-picker
            v-model="filters.timeRange"
            type="daterange"
            value-format="YYYY-MM-DD"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            unlink-panels
            clearable
          />
        </el-form-item>
        <el-form-item label="排序字段">
          <el-select v-model="filters.sortBy" style="width: 180px" @change="onSearch">
            <el-option label="创建时间" value="createdAt" />
            <el-option label="ID" value="id" />
            <el-option label="管理员ID" value="adminUserId" />
            <el-option label="操作类型" value="action" />
            <el-option label="对象类型" value="targetType" />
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
      </el-form>
    </el-card>

    <el-table v-loading="loading" :data="tableData" border stripe empty-text="暂无数据">
      <el-table-column prop="id" label="ID" width="84" />
      <el-table-column prop="adminUserId" label="管理员ID" width="110" />
      <el-table-column prop="adminUsername" label="管理员" width="120" show-overflow-tooltip />
      <el-table-column prop="action" label="操作" width="160" show-overflow-tooltip />
      <el-table-column prop="targetType" label="对象类型" width="120" />
      <el-table-column prop="targetId" label="对象ID" width="100" />
      <el-table-column prop="ip" label="IP" width="140" />
      <el-table-column label="元数据" min-width="260" show-overflow-tooltip>
        <template #default="{ row }">
          {{ row.metadata || '—' }}
        </template>
      </el-table-column>
      <el-table-column label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatAdminDateTime(row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="90" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="openDetail(row.id)">详情</el-button>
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

    <el-dialog v-model="detailVisible" title="审计日志详情" width="760px">
      <pre class="detail-json">{{ detailText }}</pre>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, watch } from 'vue'
import { adminApi } from '@/api/admin'
import { useAdminPagedList } from '@/composables/useAdminPagedList'
import { useAdminListState } from '@/composables/useAdminListState'
import { buildAdminParamsBySchema } from '@/utils/adminListParams'
import { formatAdminDateTime } from '@/utils/adminFormat'

const { loading, tableData, pagination, runFetch } = useAdminPagedList()
const loadFailed = ref(false)
const advancedVisible = ref(false)
const detailVisible = ref(false)
const detailText = ref('')

const filters = reactive({
  keyword: '',
  adminUserId: undefined,
  action: '',
  targetType: '',
  timeRange: [],
  sortBy: 'createdAt',
  sortOrder: 'desc'
})

const { state: listState, restore } = useAdminListState('admin:audit-logs:list', {
  filters: {
    keyword: '',
    adminUserId: undefined,
    action: '',
    targetType: '',
    timeRange: [],
    sortBy: 'createdAt',
    sortOrder: 'desc'
  },
  pagination: {
    page: 1,
    size: 20
  }
})

function buildParams() {
  const schema = [
    { filterKey: 'keyword', paramKey: 'keyword' },
    { filterKey: 'adminUserId', paramKey: 'adminUserId' },
    { filterKey: 'action', paramKey: 'action' },
    { filterKey: 'targetType', paramKey: 'targetType' },
    {
      filterKey: 'timeRange',
      paramKey: 'startTime',
      transform: (range) => (Array.isArray(range) && range[0] ? range[0] : null)
    },
    {
      filterKey: 'timeRange',
      paramKey: 'endTime',
      transform: (range) => (Array.isArray(range) && range[1] ? range[1] : null)
    },
    { filterKey: 'sortBy', paramKey: 'sortBy' },
    { filterKey: 'sortOrder', paramKey: 'sortOrder' }
  ]
  return buildAdminParamsBySchema({ pagination, filters, schema })
}

async function load() {
  try {
    await runFetch(() => adminApi.listAuditLogs(buildParams()))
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
  filters.adminUserId = undefined
  filters.action = ''
  filters.targetType = ''
  filters.timeRange = []
  filters.sortBy = 'createdAt'
  filters.sortOrder = 'desc'
  pagination.page = 1
  pagination.size = 20
  load()
}

async function openDetail(id) {
  const data = await adminApi.getAuditLog(id)
  detailText.value = JSON.stringify(data, null, 2)
  detailVisible.value = true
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
  (val) => Object.assign(listState.filters, val),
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
  width: 260px;
  max-width: 100%;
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

.detail-json {
  margin: 0;
  max-height: 420px;
  overflow: auto;
  background: #0b1220;
  color: #e5e7eb;
  border-radius: 8px;
  padding: 12px;
  font-size: 12px;
}
</style>
