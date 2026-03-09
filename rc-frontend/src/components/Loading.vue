<template>
  <div class="loading-container">
    <el-icon class="is-loading" :size="40">
      <Loading />
    </el-icon>
    <p>{{ text }}</p>
  </div>
</template>

<script setup>
import { Loading } from '@element-plus/icons-vue'

defineProps({
  text: {
    type: String,
    default: '加载中...'
  }
})
</script>

<style scoped>
.loading-container {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 40px 0;
  color: #909399;
}

.loading-container p {
  margin-top: 16px;
  font-size: 14px;
}
</style>