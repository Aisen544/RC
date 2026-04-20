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
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="admin-header" height="56px">
        <div class="header-left">
          <span class="breadcrumb">{{ pageTitle }}</span>
        </div>
        <div class="header-right">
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
import { computed } from 'vue'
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
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  padding: 0 20px;
}

.breadcrumb {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-label {
  color: #606266;
  font-size: 14px;
}

.admin-main {
  background: #f5f7fa;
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
