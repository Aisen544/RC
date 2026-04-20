<template>
  <div class="admin-login-page">
    <el-card class="login-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>管理后台登录</span>
        </div>
      </template>
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        @submit.prevent
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="form.username"
            placeholder="管理员用户名"
            clearable
            autocomplete="username"
          />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            show-password
            autocomplete="current-password"
            @keyup.enter="onSubmit"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            class="submit-btn"
            :loading="loading"
            @click="onSubmit"
          >
            登录
          </el-button>
          <el-button link type="primary" @click="goHome">返回前台</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAdminStore } from '@/stores/admin'

const route = useRoute()
const router = useRouter()
const adminStore = useAdminStore()

const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function resolveRedirect() {
  const r = route.query.redirect
  if (typeof r === 'string' && r.startsWith('/admin') && r !== '/admin/login') {
    return r
  }
  return '/admin'
}

async function onSubmit() {
  await formRef.value?.validate().catch(() => false)
  loading.value = true
  try {
    await adminStore.login({
      username: form.username.trim(),
      password: form.password
    })
    ElMessage.success('登录成功')
    await router.replace(resolveRedirect())
  } catch (e) {
    // 错误已在 axios 拦截器提示
  } finally {
    loading.value = false
  }
}

function goHome() {
  router.push({ name: 'Home' })
}
</script>

<style scoped>
.admin-login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1e293b 0%, #0f172a 100%);
  padding: 24px;
}

.login-card {
  width: 100%;
  max-width: 420px;
}

.card-header {
  font-size: 18px;
  font-weight: 600;
}

.submit-btn {
  width: 100%;
  margin-bottom: 8px;
}
</style>
