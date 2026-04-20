<template>
  <div class="entity-page">
    <div class="toolbar">
      <el-input
        v-model="filters.keyword"
        class="toolbar-keyword"
        placeholder="搜索名称 / 描述"
        clearable
        @keyup.enter="onSearch"
      />
      <el-select v-model="filters.sortBy" style="width: 120px" @change="onSearch">
        <el-option label="名称" value="name" />
        <el-option label="ID" value="id" />
      </el-select>
      <el-select v-model="filters.sortOrder" style="width: 100px" @change="onSearch">
        <el-option label="升序" value="asc" />
        <el-option label="降序" value="desc" />
      </el-select>
      <el-checkbox v-model="filters.includeDeleted" @change="onIncludeDeletedChange">
        包含已删除
      </el-checkbox>
      <el-button type="primary" :loading="loading" @click="onSearch">查询</el-button>
      <el-button @click="onReset">重置</el-button>
      <el-button type="success" @click="openCreate">新建类型</el-button>
    </div>

    <el-table v-loading="loading" :data="tableData" border stripe empty-text="暂无数据">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="名称" min-width="140" show-overflow-tooltip />
      <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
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
          <el-button
            type="primary"
            link
            :disabled="isSoftDeleted(row)"
            @click="openEdit(row)"
          >
            编辑
          </el-button>
          <el-button
            type="danger"
            link
            :disabled="isSoftDeleted(row)"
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
      :title="editingId ? '编辑类型' : '新建类型'"
      width="480px"
      destroy-on-close
      @closed="onDialogClosed"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="88px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="500" show-word-limit />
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
  sortBy: 'name',
  sortOrder: 'asc',
  includeDeleted: false
})

const dialogVisible = ref(false)
const editingId = ref(null)
const submitting = ref(false)
const formRef = ref()
const form = reactive({
  name: '',
  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }]
}

async function load() {
  await runFetch(() =>
    adminApi.listGenres({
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
  filters.sortBy = 'name'
  filters.sortOrder = 'asc'
  filters.includeDeleted = false
  pagination.page = 1
  pagination.size = 20
  load()
}

function openCreate() {
  editingId.value = null
  form.name = ''
  form.description = ''
  dialogVisible.value = true
}

function openEdit(row) {
  if (isSoftDeleted(row)) return
  editingId.value = row.id
  form.name = row.name || ''
  form.description = row.description || ''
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
      name: form.name.trim(),
      description: form.description.trim() || null
    }
    if (editingId.value) {
      await adminApi.updateGenre(editingId.value, payload)
    } else {
      await adminApi.createGenre(payload)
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
    await ElMessageBox.confirm(`确定软删除类型「${row.name}」？`, '删除确认', {
      type: 'warning'
    })
  } catch {
    return
  }
  await adminApi.deleteGenre(row.id)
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
  width: 220px;
  max-width: 100%;
}

.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
