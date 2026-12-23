<script setup lang="ts">
/** hero：重点卡，每屏最多一张；tint、warn：提示卡 */
withDefaults(defineProps<{ tone?: 'plain' | 'hero' | 'tint' | 'warn' }>(), { tone: 'plain' })
</script>

<template>
  <view class="tl-card" :class="`tl-card--${tone}`">
    <slot />
  </view>
</template>

<style>
.tl-card {
  overflow: hidden;
  border-radius: var(--tl-radius-l);
}

.tl-card--plain {
  background: var(--tl-color-surface-card);
  box-shadow: 0 0 4rpx var(--tl-color-border), 0 16rpx 40rpx -8rpx var(--tl-color-border);
}

/* 里面的文字和图标都变成白色，页面不用另外处理；次要按钮、头像和 brand 标签变成白底深字 */
.tl-card--hero {
  --tl-color-text-primary: var(--tl-color-brand-on);
  --tl-color-text-secondary: var(--tl-color-brand-on);
  --tl-color-text-tertiary: var(--tl-color-brand-on);
  --tl-color-brand-soft: var(--tl-color-brand-on);
  --tl-color-brand: var(--tl-color-hero-end);
  --tl-color-surface-inset: var(--tl-color-hero-end);

  color: var(--tl-color-brand-on);
  background: linear-gradient(135deg, var(--tl-color-hero-start), var(--tl-color-hero-end));
}

.tl-card--tint {
  background: var(--tl-color-brand-soft);
}

.tl-card--warn {
  background: var(--tl-color-warn-soft);
}

/* 深色背景上看不出阴影，只会显得发灰 */
@media (prefers-color-scheme: dark) {
  .tl-card--plain {
    box-shadow: none;
  }
}
</style>
