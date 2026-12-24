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
        <view class="mx-auto h-302rpx max-w-full w-576rpx bg-contain bg-center bg-no-repeat" :class="`tl-illustration-${illustration}`" aria-hidden="true" />
        <view class="mt-2 text-title-m font-semibold text-primary" role="heading">{{ title }}</view>
        <view class="mt-1 text-subhead text-secondary">{{ message }}</view>
      </view>
    </tl-card>
    <tl-card v-for="option in options" :key="option.key">
      <view class="flex items-center gap-3 p-4" hover-class="bg-inset" role="button" @click="emit('select', option.key)">
        <view class="h-11 w-11 flex shrink-0 items-center justify-center text-number bg-brand-soft text-brand radius-m">
          <view :class="option.icon" />
        </view>
        <view class="min-w-0 flex-1">
          <view class="text-body font-medium text-primary">{{ option.title }}</view>
          <view class="mt-1 text-subhead text-secondary">{{ option.detail }}</view>
        </view>
        <view class="i-tl-chevron-right text-tertiary" />
      </view>
    </tl-card>
    <slot />
  </view>
</template>
