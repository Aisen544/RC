<template>
  <div class="rating-input">
    <el-rate
      v-model="ratingValue"
      allow-half
      show-score
      score-template="{value}"
      @change="handleRate"
    />
    <span v-if="ratingValue" class="rating-text">{{ getRatingText(ratingValue) }}</span>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const emit = defineEmits(['change'])

const ratingValue = ref(0)

const handleRate = (value) => {
  emit('change', value)
  ElMessage.success(`评分成功：${value}分`)
}

const getRatingText = (rating) => {
  if (rating >= 4.5) return '力荐'
  if (rating >= 4) return '推荐'
  if (rating >= 3.5) return '还行'
  if (rating >= 3) return '一般'
  if (rating >= 2) return '较差'
  return '很差'
}
</script>

<style scoped>
.rating-input {
  display: flex;
  align-items: center;
  gap: 12px;
}

.rating-text {
  font-size: 14px;
  color: #606266;
}
</style>