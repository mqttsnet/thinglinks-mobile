<script setup lang="ts">
/** 页面里的一块没有内容时用，整页都没有内容时用 tl-state-view。icon 写图标的类名，按钮放进默认插槽 */
defineProps<{ icon: string, text: string }>()
</script>

<template>
  <tl-card tone="tint">
    <view class="flex flex-col items-center gap-3 px-4 py-6 text-center">
      <view class="text-display-s text-brand" :class="icon" />
      <view class="text-primary">{{ text }}</view>
      <slot />
    </view>
  </tl-card>
</template>
