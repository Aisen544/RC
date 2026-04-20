<template>
  <div class="entity-page">
    <div class="toolbar">
      <el-input
        v-model="filters.keyword"
        class="toolbar-keyword"
        placeholder="搜索用户ID / 影片ID / 分值"
        clearable
        @keyup.enter="onSearch"
      />
      <el-select v-model="filters.sortBy" style="width: 140px" @change="onSearch">
        <el-option label="评分时间" value="timestamp" />
        <el-option label="ID" value="id" />
        <el-option label="分值" value="rating" />
        <el-option label="用户ID" value="userId" />
        <el-option label="影片ID" value="movieId" />
      </el-select>
      <el-select v-model="filters.sortOrder" style="width: 100px" @change="onSearch">
        <el-option label="降序" value="desc" />
        <el-option label="升序" value="asc" />
      </el-select>
      <el-checkbox v-model="filters.includeDeleted" @change="onIncludeDeletedChange">
        包含已删除
      </el-checkbox>
      <el-button type="primary" :loading="loading" @click="onSearch">查询</el-button>
      <el-button @click="onReset">重置</el-button>
      <el-button type="success" @click="openCreate">新建评分</el-button>
    </div>

    <el-table v-loading="loading" :data="tableData" border stripe empty-text="暂无数据">
      <el-table-column prop="id" label="ID" width="100" />
      <el-table-column prop="userId" label="用户ID" width="100" />
      <el-table-column prop="movieId" label="影片ID" width="100" />
      <el-table-column label="分值" width="100">
        <template #default="{ row }">
          {{ row.rating != null ? String(row.rating) : '—' }}
        </template>
      </el-table-column>
      <el-table-column label="时间" min-width="168">
        <template #default="{ row }">
          {{ formatAdminDateTime(row.timestamp) }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="88">
        <template #default="{ row }">
          <el-tag v-if="isSoftDeleted(row)" type="info" size="small">已删除</el-tag>
          <el-tag v-else type="success" size="small">正常</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="删除时间" min-width="168">
        <template #default="{ row }">
          {{ formatAdminDateTime(row.deletedAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link :disabled="isSoftDeleted(row)" @click="openEdit(row)">
            改分
          </el-button>
          <el-button type="danger" link :disabled="isSoftDeleted(row)" @click="onDelete(row)">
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
      v-model="createVisible"
      title="新建评分"
      width="440px"
      destroy-on-close
      @closed="onCreateClosed"
    >
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="100px">
        <el-form-item label="用户ID" prop="userId">
          <el-input-number v-model="createForm.userId" :min="1" :controls="true" style="width: 100%" />
        </el-form-item>
        <el-form-item label="影片ID" prop="movieId">
          <el-input-number v-model="createForm.movieId" :min="1" :controls="true" style="width: 100%" />
        </el-form-item>
        <el-form-item label="分值" prop="rating">
          <el-input-number
            v-model="createForm.rating"
            :min="0.5"
            :max="5"
            :step="0.5"
            :precision="1"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCreate">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="editVisible"
      title="修改分值"
      width="400px"
      destroy-on-close
      @closed="onEditClosed"
    >
      <p v-if="editRow" class="hint">记录 ID：{{ editRow.id }}（用户与影片不可改）</p>
      <el-form ref="editFormRef" :model="editForm" :rules="editRules" label-width="88px">
        <el-form-item label="分值" prop="rating">
          <el-input-number
            v-model="editForm.rating"
            :min="0.5"
            :max="5"
            :step="0.5"
            :precision="1"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessageBox } from 'element-plus'
import { adminApi } from '@/api/admin'
import { useAdminPagedList } from '@/composables/useAdminPagedList'
import { formatAdminDateTime, isSoftDeleted } from '@/utils/adminFormat'

const { loading, tableData, pagination, runFetch } = useAdminPagedList()

const filters = reactive({
  keyword: '',
  sortBy: 'timestamp',
  sortOrder: 'desc',
  includeDeleted: false
})

const createVisible = ref(false)
const editVisible = ref(false)
const submitting = ref(false)
const editRow = ref(null)

const createFormRef = ref()
const createForm = reactive({
  userId: undefined,
  movieId: undefined,
  rating: 4
})

const createRules = {
  userId: [{ required: true, message: '请输入用户ID', trigger: 'change' }],
  movieId: [{ required: true, message: '请输入影片ID', trigger: 'change' }],
  rating: [{ required: true, message: '请输入分值', trigger: 'change' }]
}

const editFormRef = ref()
const editForm = reactive({
  rating: 4
})

const editRules = {
  rating: [{ required: true, message: '请输入分值', trigger: 'change' }]
}

async function load() {
  await runFetch(() =>
    adminApi.listRatings({
      page: pagination.page,
      size: pagination.size,
      keyword: filters.keyword.trim() || undefined,
      sortBy: filters.sortBy,
      sortOrder: filters.sortOrder,
      includeDeleted: filters.includeDeleted
    })
  )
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
  filters.sortBy = 'timestamp'
  filters.sortOrder = 'desc'
  filters.includeDeleted = false
  pagination.page = 1
  pagination.size = 20
  load()
}

function openCreate() {
  createForm.userId = undefined
  createForm.movieId = undefined
  createForm.rating = 4
  createVisible.value = true
}

function onCreateClosed() {
  createFormRef.value?.resetFields?.()
}

function openEdit(row) {
  if (isSoftDeleted(row)) return
  editRow.value = row
  const r = row.rating != null ? Number(row.rating) : 4
  editForm.rating = Number.isFinite(r) ? r : 4
  editVisible.value = true
}

function onEditClosed() {
  editRow.value = null
  editFormRef.value?.resetFields?.()
}

async function submitCreate() {
  await createFormRef.value?.validate().catch(() => Promise.reject())
  submitting.value = true
  try {
    await adminApi.createRating({
      userId: createForm.userId,
      movieId: createForm.movieId,
      rating: createForm.rating
    })
    createVisible.value = false
    await load()
  } finally {
    submitting.value = false
  }
}

async function submitEdit() {
  await editFormRef.value?.validate().catch(() => Promise.reject())
  if (!editRow.value) return
  submitting.value = true
  try {
    await adminApi.updateRating(editRow.value.id, {
      rating: editForm.rating
    })
    editVisible.value = false
    await load()
  } finally {
    submitting.value = false
  }
}

async function onDelete(row) {
  if (isSoftDeleted(row)) return
  try {
    await ElMessageBox.confirm(`确定软删除评分记录 ID ${row.id}？`, '删除确认', {
      type: 'warning'
    })
  } catch {
    return
  }
  await adminApi.deleteRating(row.id)
  await load()
}

onMounted(() => {
  load()
})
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
  width: 240px;
  max-width: 100%;
}

.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.hint {
  margin-bottom: 12px;
  color: #606266;
  font-size: 13px;
}
</style>
