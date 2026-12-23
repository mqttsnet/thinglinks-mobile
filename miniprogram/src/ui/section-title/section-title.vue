<script setup lang="ts">
/** 一组内容的标题，右侧可以带一个文字操作。locked 表示空间身份不够，点了由外面提示 */
defineProps<{ title: string, action?: string, locked?: boolean }>()
const emit = defineEmits<{ action: [] }>()
</script>

<template>
  <view class="section-title flex items-center justify-between gap-3 px-1">
    <view class="font-semibold text-primary">{{ title }}</view>
    <view v-if="action" class="section-title__action flex items-center justify-end gap-1 text-brand" role="button" @click="emit('action')">
      <view v-if="locked" class="i-tl-lock text-tertiary" />
      <text>{{ action }}</text>
    </view>
  </view>
</template>

<style>
.section-title {
  min-height: 88rpx;
  font-size: 32rpx;
}

.section-title__action {
  flex-shrink: 0;
  min-width: 88rpx;
  min-height: 88rpx;
  font-size: 28rpx;
}
</style>
