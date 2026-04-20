<template>
  <el-container class="admin-layout">
    <el-aside width="240px" class="admin-aside">
      <div class="brand">
        <span class="brand-title">RC 管理后台</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="admin-menu"
        router
        background-color="#1e293b"
        text-color="#cbd5e1"
        active-text-color="#38bdf8"
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><Odometer /></el-icon>
          <span>系统首页</span>
        </el-menu-item>

        <el-sub-menu index="group-users">
          <template #title>
            <el-icon><User /></el-icon>
            <span>用户与权限</span>
          </template>
          <el-menu-item index="/admin/users">用户管理</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="group-content">
          <template #title>
            <el-icon><Film /></el-icon>
            <span>影片与内容</span>
          </template>
          <el-menu-item index="/admin/movies">影片管理</el-menu-item>
          <el-menu-item index="/admin/genres">类型管理</el-menu-item>
          <el-menu-item index="/admin/directors">导演管理</el-menu-item>
          <el-menu-item index="/admin/actors">演员管理</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="group-interaction">
          <template #title>
            <el-icon><ChatDotRound /></el-icon>
            <span>互动数据</span>
          </template>
          <el-menu-item index="/admin/comments">评论管理</el-menu-item>
          <el-menu-item index="/admin/ratings">评分管理</el-menu-item>
          <el-menu-item index="/admin/favorites">收藏管理</el-menu-item>
          <el-menu-item index="/admin/audit-logs">审计日志</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="admin-header" height="56px">
        <div class="header-left">
          <span class="breadcrumb">{{ pageTitle }}</span>
        </div>
        <div class="header-right">
          <el-select
            v-model="themeMode"
            class="theme-select"
            size="small"
            @change="onThemeChange"
          >
            <el-option label="浅色" value="light" />
            <el-option label="深色" value="dark" />
            <el-option label="跟随系统" value="system" />
          </el-select>
          <span class="user-label">{{ adminStore.adminNickname }}</span>
          <el-button type="primary" link @click="onLogout">退出</el-button>
        </div>
      </el-header>
      <el-main class="admin-main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import {
  Odometer,
  User,
  Film,
  ChatDotRound
} from '@element-plus/icons-vue'
import { useAdminStore } from '@/stores/admin'

const route = useRoute()
const router = useRouter()
const adminStore = useAdminStore()

const activeMenu = computed(() => route.path)

const pageTitle = computed(() => route.meta.title || '管理后台')
const themeMode = computed({
  get: () => adminStore.themeMode,
  set: (val) => adminStore.setThemeMode(val)
})

function onThemeChange(mode) {
  adminStore.setThemeMode(mode)
}

onMounted(() => {
  adminStore.initTheme()
})

onBeforeUnmount(() => {
  adminStore.clearAdminThemeFromDom()
  adminStore.unbindSystemThemeListener()
})

async function onLogout() {
  try {
    await ElMessageBox.confirm('确定退出管理后台？', '提示', {
      type: 'warning',
      confirmButtonText: '退出',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }
  adminStore.logout()
  router.replace({ name: 'AdminLogin' })
}
</script>

<style scoped>
.admin-layout {
  min-height: 100vh;
}

.admin-aside {
  background: #1e293b;
  display: flex;
  flex-direction: column;
}

.brand {
  height: 56px;
  display: flex;
  align-items: center;
  padding: 0 16px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
}

.brand-title {
  color: #f8fafc;
  font-weight: 600;
  font-size: 15px;
}

.admin-menu {
  border-right: none;
  flex: 1;
}

.admin-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--admin-header-bg);
  border-bottom: 1px solid var(--admin-border);
  padding: 0 20px;
}

.breadcrumb {
  font-size: 16px;
  font-weight: 500;
  color: var(--admin-header-text);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.theme-select {
  width: 120px;
}

.user-label {
  color: var(--admin-user-text);
  font-size: 14px;
}

.admin-main {
  background: var(--admin-main-bg);
  padding: 20px;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.15s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
