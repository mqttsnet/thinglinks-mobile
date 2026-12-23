<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{ name: string, size?: 's' | 'm' | 'l' }>(), { size: 'm' })

/** 表情等字符占两个编码单元，不能用下标取 */
const initial = computed(() => Array.from(props.name.trim())[0] ?? '')
</script>

<template>
  <!-- 名称在旁边另有文字，读屏跳过 -->
  <view class="tl-avatar bg-brand-soft text-brand" :class="`tl-avatar--${size}`" aria-hidden="true">{{ initial }}</view>
</template>

<style>
.tl-avatar {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  width: 80rpx;
  height: 80rpx;
  font-size: 32rpx;
  font-weight: 600;
  line-height: 1;
  border-radius: 50%;
}

.tl-avatar--s {
  width: 56rpx;
  height: 56rpx;
  font-size: 24rpx;
}

.tl-avatar--l {
  width: 112rpx;
  height: 112rpx;
  font-size: 44rpx;
}
</style>
