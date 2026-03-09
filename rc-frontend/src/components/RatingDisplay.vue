<template>
  <div class="rating-display">
    <el-rate
      v-model="displayValue"
      disabled
      show-score
      text-color="#ff9900"
      score-template="{value}"
    />
    <span class="count">{{ ratingCount }}人评分</span>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  rating: {
    type: Number,
    default: 0
  },
  ratingCount: {
    type: Number,
    default: 0
  }
})

const displayValue = computed(() => props.rating / 1)
</script>

<style scoped>
.rating-display {
  display: flex;
  align-items: center;
  gap: 12px;
}

.count {
  font-size: 12px;
  color: #909399;
}
</style>