<script setup lang="ts">
import { t } from '@/core/i18n'

/** 加载中的圆圈，颜色跟随外层的文字 */
withDefaults(defineProps<{ size?: 's' | 'l' }>(), { size: 's' })
</script>

<template>
  <view class="tl-loading" :class="`tl-loading--${size}`" role="img" :aria-label="t('state.loading')" />
</template>

<style>
.tl-loading {
  box-sizing: border-box;
  flex-shrink: 0;
  width: 36rpx;
  height: 36rpx;
  border: 4rpx solid currentcolor;
  border-right-color: transparent;
  border-radius: 50%;
  animation: tl-loading 800ms linear infinite;
}

.tl-loading--l {
  width: 56rpx;
  height: 56rpx;
  border-width: 6rpx;
}

@keyframes tl-loading {
  to { transform: rotate(360deg); }
}
</style>
