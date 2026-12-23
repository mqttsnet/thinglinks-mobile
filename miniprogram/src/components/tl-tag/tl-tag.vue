<script setup lang="ts">
withDefaults(defineProps<{ text: string, tone?: 'neutral' | 'brand' | 'ok' | 'warn' }>(), { tone: 'neutral' })

const styles = {
  neutral: 'bg-inset text-secondary',
  brand: 'bg-brand-soft text-brand',
  ok: 'bg-ok-soft text-ok',
  warn: 'bg-warn-soft text-warn',
}
</script>

<template>
  <view class="tl-tag" :class="styles[tone]">{{ text }}</view>
</template>

<style>
.tl-tag {
  display: inline-block;
  padding: 4rpx 16rpx;
  font-size: 24rpx;
  font-weight: 500;
  line-height: 1.5;
  white-space: nowrap;
  border-radius: 999rpx;
}
</style>
