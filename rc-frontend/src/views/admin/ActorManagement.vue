<template>
  <div class="entity-page">
    <div class="toolbar">
      <el-input
        v-model="filters.keyword"
        class="toolbar-keyword"
        placeholder="搜索姓名 / 国籍 / 简介"
        clearable
        @keyup.enter="onSearch"
      />
      <el-select v-model="filters.sortBy" style="width: 140px" @change="onSearch">
        <el-option label="姓名" value="name" />
        <el-option label="ID" value="id" />
        <el-option label="出生日期" value="birthDate" />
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
      <el-button type="success" @click="openCreate">新建演员</el-button>
    </div>

    <el-table v-loading="loading" :data="tableData" border stripe empty-text="暂无数据">
      <el-table-column prop="id" label="ID" width="72" />
      <el-table-column prop="name" label="姓名" min-width="120" show-overflow-tooltip />
      <el-table-column label="出生日期" width="120">
        <template #default="{ row }">
          {{ formatBirth(row.birthDate) }}
        </template>
      </el-table-column>
      <el-table-column prop="nationality" label="国籍" width="100" show-overflow-tooltip />
      <el-table-column prop="gender" label="性别" width="80" show-overflow-tooltip />
      <el-table-column prop="bio" label="简介" min-width="140" show-overflow-tooltip />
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
            编辑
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
      v-model="dialogVisible"
      :title="editingId ? '编辑演员' : '新建演员'"
      width="520px"
      destroy-on-close
      @closed="onDialogClosed"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="88px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="出生日期" prop="birthDate">
          <el-date-picker
            v-model="form.birthDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="可选"
            style="width: 100%"
            clearable
          />
        </el-form-item>
        <el-form-item label="国籍" prop="nationality">
          <el-input v-model="form.nationality" maxlength="80" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-input v-model="form.gender" maxlength="20" placeholder="如：男 / 女" />
        </el-form-item>
        <el-form-item label="简介" prop="bio">
          <el-input v-model="form.bio" type="textarea" :rows="3" maxlength="2000" show-word-limit />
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
  birthDate: '',
  nationality: '',
  gender: '',
  bio: ''
})

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}

function formatBirth(val) {
  if (val == null || val === '') return '—'
  if (typeof val === 'string') return val.slice(0, 10)
  return String(val)
}

async function load() {
  await runFetch(() =>
    adminApi.listActors({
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

function buildPayload() {
  return {
    name: form.name.trim(),
    birthDate: form.birthDate || null,
    nationality: form.nationality.trim() || null,
    gender: form.gender.trim() || null,
    bio: form.bio.trim() || null
  }
}

function openCreate() {
  editingId.value = null
  form.name = ''
  form.birthDate = ''
  form.nationality = ''
  form.gender = ''
  form.bio = ''
  dialogVisible.value = true
}

function openEdit(row) {
  if (isSoftDeleted(row)) return
  editingId.value = row.id
  form.name = row.name || ''
  form.birthDate = row.birthDate ? String(row.birthDate).slice(0, 10) : ''
  form.nationality = row.nationality || ''
  form.gender = row.gender || ''
  form.bio = row.bio || ''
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
    const payload = buildPayload()
    if (editingId.value) {
      await adminApi.updateActor(editingId.value, payload)
    } else {
      await adminApi.createActor(payload)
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
    await ElMessageBox.confirm(`确定软删除演员「${row.name}」？`, '删除确认', {
      type: 'warning'
    })
  } catch {
    return
  }
  await adminApi.deleteActor(row.id)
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
