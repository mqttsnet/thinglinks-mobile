<script setup lang="ts">
import { textScaleStyle, useTextScale } from '@/core/text-scale'

/** 登录类页面的版式：上面是标志和插图，下面一张表单卡片 */
defineProps<{ illustration: 'sign-in' | 'code' | 'bind-mobile' }>()
const scale = useTextScale()
</script>

<template>
  <view class="account-scaffold px-4 pb-6 text-body" :style="textScaleStyle(scale)">
    <view class="relative h-300rpx pt-3">
      <tl-logo-mark />
      <view class="account-scaffold__art absolute h-276rpx w-524rpx bg-contain bg-no-repeat" :class="`tl-illustration-${illustration}`" aria-hidden="true" />
    </view>
    <view class="relative flex flex-col gap-4 rounded-48rpx px-4 py-5 bg-card">
      <slot />
    </view>
  </view>
</template>

<style>
.account-scaffold {
  background: linear-gradient(var(--tl-color-brand-soft), var(--tl-color-surface-page) 660rpx);
}

.account-scaffold__art {
  right: -12rpx;
  bottom: -18rpx;
}
</style>
