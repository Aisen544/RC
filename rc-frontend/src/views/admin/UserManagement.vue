<template>
  <div class="user-management">
    <div class="toolbar">
      <el-input
        v-model="filters.keyword"
        class="toolbar-keyword"
        placeholder="搜索用户名 / 昵称 / 邮箱"
        clearable
        @clear="onSearch"
        @keyup.enter="onSearch"
      />
      <div class="toolbar-sort">
        <span class="label">排序字段</span>
        <el-select v-model="filters.sortBy" style="width: 140px" @change="onSearch">
          <el-option label="创建时间" value="createdAt" />
          <el-option label="用户名" value="username" />
          <el-option label="邮箱" value="email" />
          <el-option label="更新时间" value="updatedAt" />
        </el-select>
        <el-select v-model="filters.sortOrder" style="width: 100px" @change="onSearch">
          <el-option label="降序" value="desc" />
          <el-option label="升序" value="asc" />
        </el-select>
      </div>
      <el-checkbox v-model="filters.includeDeleted" @change="onIncludeDeletedChange">
        包含已删除
      </el-checkbox>
      <el-button type="primary" :loading="loading" @click="onSearch">查询</el-button>
      <el-button @click="onReset">重置</el-button>
      <el-button v-if="loadFailed" type="warning" @click="load">重试加载</el-button>
    </div>

    <el-table
      v-loading="loading"
      :data="tableData"
      border
      stripe
      style="width: 100%"
      empty-text="暂无数据"
    >
      <el-table-column prop="id" label="ID" width="72" />
      <el-table-column prop="username" label="用户名" min-width="120" show-overflow-tooltip />
      <el-table-column prop="nickname" label="昵称" min-width="100" show-overflow-tooltip />
      <el-table-column prop="email" label="邮箱" min-width="160" show-overflow-tooltip />
      <el-table-column label="角色" width="88">
        <template #default="{ row }">
          <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'" size="small">
            {{ row.role || 'USER' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="140">
        <template #default="{ row }">
          <el-tag v-if="isSoftDeleted(row)" type="info" size="small">已删除</el-tag>
          <template v-else>
            <el-tag v-if="row.isDisabled" type="warning" size="small">已禁用</el-tag>
            <el-tag v-else type="success" size="small">正常</el-tag>
          </template>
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
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button
            v-if="!isSoftDeleted(row) && !row.isDisabled"
            type="warning"
            link
            :disabled="actionLoadingId === row.id"
            @click="onDisable(row)"
          >
            禁用
          </el-button>
          <el-button
            v-if="!isSoftDeleted(row) && row.isDisabled"
            type="success"
            link
            :disabled="actionLoadingId === row.id"
            @click="onEnable(row)"
          >
            启用
          </el-button>
          <el-button
            type="primary"
            link
            :disabled="isSoftDeleted(row) || actionLoadingId === row.id"
            @click="openResetDialog(row)"
          >
            重置密码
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
      v-model="resetVisible"
      title="重置密码"
      width="420px"
      destroy-on-close
      @closed="onResetDialogClosed"
    >
      <p v-if="resetTarget" class="reset-hint">
        用户：<strong>{{ resetTarget.username }}</strong>
      </p>
      <el-form
        ref="resetFormRef"
        :model="resetForm"
        :rules="resetRules"
        label-width="100px"
      >
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="resetForm.newPassword"
            type="password"
            show-password
            autocomplete="new-password"
            placeholder="至少 6 位"
          />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="resetForm.confirmPassword"
            type="password"
            show-password
            autocomplete="new-password"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resetVisible = false">取消</el-button>
        <el-button type="primary" :loading="resetSubmitting" @click="submitReset">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, watch } from 'vue'
import { ElMessageBox } from 'element-plus'
import { adminApi } from '@/api/admin'
import { useAdminPagedList } from '@/composables/useAdminPagedList'
import { useAdminListState } from '@/composables/useAdminListState'
import { buildAdminListParams } from '@/utils/adminListParams'
import { formatAdminDateTime, isSoftDeleted } from '@/utils/adminFormat'

const actionLoadingId = ref(null)
const { loading, tableData, pagination, runFetch } = useAdminPagedList()
const loadFailed = ref(false)

const filters = reactive({
  keyword: '',
  sortBy: 'createdAt',
  sortOrder: 'desc',
  includeDeleted: false
})

const resetVisible = ref(false)
const resetSubmitting = ref(false)
const resetTarget = ref(null)
const resetFormRef = ref()
const resetForm = reactive({
  newPassword: '',
  confirmPassword: ''
})

const resetRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    {
      min: 6,
      message: '密码至少 6 位',
      trigger: 'blur'
    }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (_rule, val, cb) => {
        if (val !== resetForm.newPassword) {
          cb(new Error('两次输入不一致'))
        } else {
          cb()
        }
      },
      trigger: 'blur'
    }
  ]
}

const { state: listState, restore } = useAdminListState('admin:users:list', {
  filters: {
    keyword: '',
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
  return buildAdminListParams({
    pagination,
    filters,
    mapping: {
      keyword: 'keyword',
      sortBy: 'sortBy',
      sortOrder: 'sortOrder',
      includeDeleted: 'includeDeleted'
    }
  })
}

async function load() {
  try {
    await runFetch(() => adminApi.getUsers(buildParams()))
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

async function onDisable(row) {
  try {
    await ElMessageBox.confirm(`确定禁用用户「${row.username}」？`, '禁用用户', {
      type: 'warning',
      confirmButtonText: '禁用',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }
  actionLoadingId.value = row.id
  try {
    await adminApi.disableUser(row.id)
    await load()
  } finally {
    actionLoadingId.value = null
  }
}

async function onEnable(row) {
  try {
    await ElMessageBox.confirm(`确定启用用户「${row.username}」？`, '启用用户', {
      type: 'info',
      confirmButtonText: '启用',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }
  actionLoadingId.value = row.id
  try {
    await adminApi.enableUser(row.id)
    await load()
  } finally {
    actionLoadingId.value = null
  }
}

function openResetDialog(row) {
  resetTarget.value = row
  resetForm.newPassword = ''
  resetForm.confirmPassword = ''
  resetVisible.value = true
}

function onResetDialogClosed() {
  resetTarget.value = null
  resetFormRef.value?.resetFields?.()
}

async function submitReset() {
  await resetFormRef.value?.validate().catch(() => Promise.reject())
  if (!resetTarget.value) return
  resetSubmitting.value = true
  try {
    await adminApi.resetUserPassword(resetTarget.value.id, {
      newPassword: resetForm.newPassword
    })
    resetVisible.value = false
    await load()
  } finally {
    resetSubmitting.value = false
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
.user-management {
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

.toolbar-sort {
  display: flex;
  align-items: center;
  gap: 8px;
}

.toolbar-sort .label {
  font-size: 14px;
  color: #606266;
  white-space: nowrap;
}

.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.reset-hint {
  margin-bottom: 12px;
  color: #606266;
  font-size: 14px;
}
</style>
