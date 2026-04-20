<template>
  <div class="entity-page">
    <div class="toolbar">
      <el-input
        v-model="filters.keyword"
        class="toolbar-keyword"
        placeholder="搜索用户ID / 影片ID"
        clearable
        @keyup.enter="onSearch"
      />
      <el-select v-model="filters.sortBy" style="width: 140px" @change="onSearch">
        <el-option label="收藏时间" value="createdAt" />
        <el-option label="ID" value="id" />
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
      <el-button v-if="loadFailed" type="warning" @click="load">重试加载</el-button>
      <el-button type="success" @click="openCreate">新建收藏</el-button>
    </div>

    <el-table v-loading="loading" :data="tableData" border stripe empty-text="暂无数据">
      <el-table-column prop="id" label="ID" width="88" />
      <el-table-column prop="userId" label="用户ID" width="100" />
      <el-table-column prop="movieId" label="影片ID" width="100" />
      <el-table-column label="收藏时间" min-width="168">
        <template #default="{ row }">
          {{ formatAdminDateTime(row.createdAt) }}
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
          <el-button type="primary" link :disabled="isSoftDeleted(row) || actionLoadingId === row.id" @click="openEdit(row)">
            编辑
          </el-button>
          <el-button type="danger" link :disabled="isSoftDeleted(row) || actionLoadingId === row.id" @click="onDelete(row)">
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
      :title="editingId ? '编辑收藏' : '新建收藏'"
      width="440px"
      destroy-on-close
      @closed="onDialogClosed"
    >
      <p v-if="editingId" class="hint">修改用户或影片会清空软删标记（与后端 update 一致）。</p>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="用户ID" prop="userId">
          <el-input-number v-model="form.userId" :min="1" :controls="true" style="width: 100%" />
        </el-form-item>
        <el-form-item label="影片ID" prop="movieId">
          <el-input-number v-model="form.movieId" :min="1" :controls="true" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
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
  sortBy: 'createdAt',
  sortOrder: 'desc',
  includeDeleted: false
})
const loadFailed = ref(false)
const actionLoadingId = ref(null)

const dialogVisible = ref(false)
const editingId = ref(null)
const submitting = ref(false)
const formRef = ref()
const form = reactive({
  userId: undefined,
  movieId: undefined
})

const rules = {
  userId: [{ required: true, message: '请输入用户ID', trigger: 'change' }],
  movieId: [{ required: true, message: '请输入影片ID', trigger: 'change' }]
}

async function load() {
  try {
    await runFetch(() =>
      adminApi.listFavorites({
        page: pagination.page,
        size: pagination.size,
        keyword: filters.keyword.trim() || undefined,
        sortBy: filters.sortBy,
        sortOrder: filters.sortOrder,
        includeDeleted: filters.includeDeleted
      })
    )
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
  filters.sortBy = 'createdAt'
  filters.sortOrder = 'desc'
  filters.includeDeleted = false
  pagination.page = 1
  pagination.size = 20
  load()
}

function openCreate() {
  editingId.value = null
  form.userId = undefined
  form.movieId = undefined
  dialogVisible.value = true
}

function openEdit(row) {
  if (isSoftDeleted(row)) return
  editingId.value = row.id
  form.userId = row.userId
  form.movieId = row.movieId
  dialogVisible.value = true
}

function onDialogClosed() {
  editingId.value = null
  formRef.value?.resetFields?.()
}

async function submit() {
  await formRef.value?.validate().catch(() => Promise.reject())
  submitting.value = true
  try {
    const payload = {
      userId: form.userId,
      movieId: form.movieId
    }
    if (editingId.value) {
      await adminApi.updateFavorite(editingId.value, payload)
    } else {
      await adminApi.createFavorite(payload)
    }
    dialogVisible.value = false
    await load()
  } finally {
    submitting.value = false
  }
}

async function onDelete(row) {
  if (isSoftDeleted(row)) return
  try {
    await ElMessageBox.confirm(`确定软删除收藏记录（ID ${row.id}）？`, '删除确认', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }
  actionLoadingId.value = row.id
  try {
    await adminApi.deleteFavorite(row.id)
    await load()
  } finally {
    actionLoadingId.value = null
  }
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
  color: #909399;
  font-size: 13px;
  line-height: 1.5;
}
</style>
