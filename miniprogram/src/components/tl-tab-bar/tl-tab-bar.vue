<script setup lang="ts">
import { useLargeText } from '@/core/large-text'

/** 固定在底部的标签栏，自己占住高度，不会盖住内容。icon 写图标的类名 */
defineProps<{ items: { key: string, text: string, icon: string }[], selected: string }>()
const emit = defineEmits<{ select: [key: string] }>()
const large = useLargeText()
</script>

<template>
  <view class="tl-tab-bar">
    <view class="tl-tab-bar__items fixed bottom-0 left-0 right-0 flex bg-card" role="tablist">
      <view
        v-for="item in items"
        :key="item.key"
        class="flex min-w-0 flex-1 flex-col items-center justify-center px-1"
        :class="item.key === selected ? 'font-semibold text-brand' : 'text-secondary'"
        role="tab"
        :aria-selected="item.key === selected"
        @click="emit('select', item.key)"
      >
        <view class="text-number" :class="item.icon" aria-hidden="true" />
        <view class="mt-4rpx w-full truncate text-center" :class="large ? 'text-callout' : 'text-caption'">{{ item.text }}</view>
      </view>
    </view>
  </view>
</template>

<style>
.tl-tab-bar,
.tl-tab-bar__items {
  box-sizing: border-box;
  height: calc(112rpx + env(safe-area-inset-bottom));
}

.tl-tab-bar__items {
  z-index: 10;
  padding-bottom: env(safe-area-inset-bottom);
  border-top: 1px solid var(--tl-color-border);
}
</style>
