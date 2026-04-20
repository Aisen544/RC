<template>
  <div class="placeholder-page">
    <el-empty :description="description">
      <template #default>
        <p class="sub">{{ subText }}</p>
        <el-tag type="info" size="small">第二阶段开发</el-tag>
      </template>
    </el-empty>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

const description = computed(
  () => route.meta.placeholderTitle || '功能开发中'
)

const subText = computed(
  () =>
    route.meta.placeholderHint ||
    '该页面为占位，后续将在此接入列表、筛选、分页等管理能力。'
)
</script>

<style scoped>
.placeholder-page {
  min-height: 320px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.sub {
  margin: 12px 0 16px;
  color: #909399;
  font-size: 14px;
  max-width: 420px;
  text-align: center;
  line-height: 1.6;
}
</style>
