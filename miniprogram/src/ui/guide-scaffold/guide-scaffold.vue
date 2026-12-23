<script setup lang="ts">
/** 引导类页面的版式：插图和说明，下面是几个大选项。选项之外的内容放进默认插槽 */
defineProps<{
  illustration: 'tenant' | 'space-empty' | 'space-ready'
  title: string
  message: string
  /** icon 写图标的类名，例如 i-tl-scan */
  options: { key: string, icon: string, title: string, detail: string }[]
}>()
const emit = defineEmits<{ select: [key: string] }>()
</script>

<template>
  <view class="flex flex-col gap-3">
    <tl-card tone="tint">
      <view class="px-4 pb-5 pt-3 text-center">
        <view class="guide-scaffold__art" :class="`tl-illustration-${illustration}`" aria-hidden="true" />
        <view class="guide-scaffold__title font-semibold text-primary">{{ title }}</view>
        <view class="mt-1 text-sm text-secondary">{{ message }}</view>
      </view>
    </tl-card>
    <tl-card v-for="option in options" :key="option.key">
      <view class="flex items-center gap-3 p-4" hover-class="bg-inset" role="button" @click="emit('select', option.key)">
        <view class="guide-scaffold__icon flex shrink-0 items-center justify-center bg-brand-soft text-brand">
          <view :class="option.icon" />
        </view>
        <view class="min-w-0 flex-1">
          <view class="guide-scaffold__option font-medium text-primary">{{ option.title }}</view>
          <view class="mt-1 text-sm text-secondary">{{ option.detail }}</view>
        </view>
        <view class="i-tl-chevron-right text-tertiary" />
      </view>
    </tl-card>
    <slot />
  </view>
</template>

<style>
.guide-scaffold__art {
  width: 576rpx;
  max-width: 100%;
  height: 302rpx;
  margin: 0 auto;
  background-repeat: no-repeat;
  background-position: center;
  background-size: contain;
}

.guide-scaffold__title {
  margin-top: var(--tl-space-2);
  font-size: 38rpx;
}

.guide-scaffold__icon {
  width: 88rpx;
  height: 88rpx;
  font-size: 44rpx;
  border-radius: var(--tl-radius-m);
}

.guide-scaffold__option {
  font-size: 32rpx;
}
</style>
