<script setup lang="ts">
import { t } from '@/core/i18n'

/** 小程序的导航栏是系统的，不能放按钮，所以空间名称和添加放在页面顶部 */
defineProps<{ name: string }>()
const emit = defineEmits<{ switch: [], add: [] }>()
</script>

<template>
  <view class="home-header flex items-center justify-between gap-2">
    <view class="home-header__name flex min-w-0 items-center gap-1 font-semibold text-primary" role="button" :aria-label="`${name}，${t('home.switchSpace')}`" @click="emit('switch')">
      <text class="truncate">{{ name }}</text>
      <view class="i-tl-chevron-down shrink-0 text-secondary" />
    </view>
    <tl-icon-button icon="i-tl-plus" :label="t('home.add')" @press="emit('add')" />
  </view>
</template>

<style>
.home-header__name {
  min-height: 88rpx;
  padding-left: var(--tl-space-1);
  font-size: 40rpx;
}
</style>
