<script setup lang="ts">
import { t } from '@/core/i18n'
import { useDelayed } from '@/core/delayed'

/** 首次加载时的占位，300 毫秒内加载好的不出现。rows 是几行文字或几张卡片 */
withDefaults(defineProps<{ shape?: 'text' | 'card' | 'circle', rows?: number }>(), { shape: 'text', rows: 3 })
const visible = useDelayed(300)
</script>

<template>
  <view v-if="visible" class="tl-skeleton flex flex-col gap-3" role="img" :aria-label="t('state.loading')">
    <view v-if="shape === 'circle'" class="tl-skeleton__block tl-skeleton__circle bg-track" />
    <template v-else>
      <!-- 最后一行短一些，像一段文字 -->
      <view v-for="row in rows" :key="row" class="tl-skeleton__block bg-track" :class="[`tl-skeleton__${shape}`, { 'tl-skeleton__last': shape === 'text' && row > 1 && row === rows }]" />
    </template>
  </view>
</template>

<style>
.tl-skeleton__block {
  animation: tl-skeleton 1200ms ease-in-out infinite alternate;
}

.tl-skeleton__text {
  height: 32rpx;
  border-radius: 8rpx;
}

.tl-skeleton__last {
  width: 60%;
}

.tl-skeleton__card {
  height: 208rpx;
  border-radius: var(--tl-radius-l);
}

.tl-skeleton__circle {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
}

@keyframes tl-skeleton {
  from { opacity: 1; }
  to { opacity: 0.5; }
}

@media (prefers-reduced-motion: reduce) {
  .tl-skeleton__block {
    animation: none;
  }
}
</style>
