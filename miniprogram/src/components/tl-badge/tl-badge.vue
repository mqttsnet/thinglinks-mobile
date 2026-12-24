<script setup lang="ts">
import { computed } from 'vue'
import { useLargeText } from '@/core/large-text'
import { badgeTextOf } from './badge-text'

/** 数量角标。不传 count 时只显示圆点，圆点读屏会跳过，意思要由旁边的文字说明 */
const props = defineProps<{ count?: number }>()
const large = useLargeText()
const text = computed(() => props.count === undefined ? '' : badgeTextOf(props.count))
</script>

<template>
  <view v-if="count === undefined" class="tl-badge--dot" aria-hidden="true" />
  <view v-else-if="text" class="tl-badge" :class="{ 'tl-badge--large': large }">{{ text }}</view>
</template>

<style>
/* 深色时底色变浅，文字跟着变深，两种都看得清 */
.tl-badge {
  box-sizing: border-box;
  display: inline-block;
  min-width: 36rpx;
  height: 36rpx;
  padding: 0 10rpx;
  font-size: 22rpx;
  font-weight: 600;
  font-variant-numeric: tabular-nums;
  line-height: 36rpx;
  color: var(--tl-color-surface-card);
  text-align: center;
  white-space: nowrap;
  background: var(--tl-color-danger-text);
  border-radius: 18rpx;
}

.tl-badge--large {
  min-width: 48rpx;
  height: 48rpx;
  font-size: 30rpx;
  line-height: 48rpx;
  border-radius: 24rpx;
}

.tl-badge--dot {
  display: inline-block;
  width: 16rpx;
  height: 16rpx;
  background: var(--tl-color-danger-dot);
  border-radius: 50%;
}
</style>
