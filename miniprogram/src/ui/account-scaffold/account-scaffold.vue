<script setup lang="ts">
/** 登录类页面的版式：上面是标志和插图，下面一张表单卡片 */
defineProps<{ illustration: 'sign-in' | 'code' | 'bind-mobile' }>()
</script>

<template>
  <view class="account-scaffold px-4 pb-6">
    <view class="account-scaffold__top">
      <tl-logo-mark />
      <view class="account-scaffold__art" :class="`tl-illustration-${illustration}`" aria-hidden="true" />
    </view>
    <view class="account-scaffold__card flex flex-col gap-4 bg-card">
      <slot />
    </view>
  </view>
</template>

<style>
.account-scaffold {
  background: linear-gradient(var(--tl-color-brand-soft), var(--tl-color-surface-page) 660rpx);
}

.account-scaffold__top {
  position: relative;
  height: 300rpx;
  padding-top: var(--tl-space-3);
}

.account-scaffold__art {
  position: absolute;
  right: -12rpx;
  bottom: -18rpx;
  width: 524rpx;
  height: 276rpx;
  background-repeat: no-repeat;
  background-size: contain;
}

.account-scaffold__card {
  position: relative;
  padding: var(--tl-space-5) var(--tl-space-4);
  border-radius: 48rpx;
}
</style>
