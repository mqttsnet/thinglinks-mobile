<script setup lang="ts">
import { computed } from 'vue'
import { badgeTextOf } from './badge-text'

/** 数量角标。不传 count 时只显示圆点，圆点读屏会跳过，意思要由旁边的文字说明 */
const props = defineProps<{ count?: number }>()
const text = computed(() => props.count === undefined ? '' : badgeTextOf(props.count))
</script>

<template>
  <view v-if="count === undefined" class="tl-badge--dot" aria-hidden="true" />
  <view v-else-if="text" class="tl-badge text-caption font-semibold tabular-nums">{{ text }}</view>
</template>

<style>
/* 深色时底色变浅，文字跟着变深，两种都看得清。尺寸按字号算，字变大时一起变 */
.tl-badge {
  box-sizing: border-box;
  display: inline-block;
  min-width: 1.6em;
  height: 1.6em;
  padding: 0 0.4em;
  line-height: 1.6;
  color: var(--tl-color-surface-card);
  text-align: center;
  white-space: nowrap;
  background: var(--tl-color-danger-text);
  border-radius: 0.8em;
}

.tl-badge--dot {
  display: inline-block;
  width: 16rpx;
  height: 16rpx;
  background: var(--tl-color-danger-dot);
  border-radius: 50%;
}
</style>
