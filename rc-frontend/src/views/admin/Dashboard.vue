<template>
  <div class="admin-dashboard">
    <h2 class="page-title">系统首页</h2>
    <p class="hint">
      欢迎使用管理后台。左侧树状菜单可进入各业务模块（当前为占位页，后续将接入真实管理功能）。
    </p>
    <el-row :gutter="16" class="cards">
      <el-col :xs="24" :sm="12" :md="8">
        <el-card shadow="never">
          <div class="card-title">会话</div>
          <div class="card-body">
            当前管理员：<strong>{{ adminStore.adminNickname }}</strong>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="8">
        <el-card shadow="never">
          <div class="card-title">角色</div>
          <div class="card-body">
            {{ adminStore.adminInfo?.role || '—' }}
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="8">
        <el-card shadow="never">
          <div class="card-title">说明</div>
          <div class="card-body text-muted">
            第二阶段将接入：用户、类型、导演、演员、评分、收藏等管理页。
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { useAdminStore } from '@/stores/admin'

const adminStore = useAdminStore()
</script>

<style scoped>
.admin-dashboard {
  max-width: 960px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px;
}

.hint {
  margin: 16px 0 24px;
  color: #606266;
  line-height: 1.6;
}

.cards {
  margin-top: 8px;
}

.card-title {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}

.card-body {
  font-size: 15px;
}

.text-muted {
  color: #606266;
  font-size: 14px;
  line-height: 1.5;
}
</style>
