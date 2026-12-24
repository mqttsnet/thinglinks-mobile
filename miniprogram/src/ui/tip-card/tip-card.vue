<script setup lang="ts">
/** 一段提示，不能点 */
defineProps<{ text: string }>()
</script>

<template>
  <tl-card tone="tint">
    <view class="flex items-center gap-3 p-4 text-sm text-primary">
      <view class="i-tl-info shrink-0 text-xl text-brand" />
      <text class="min-w-0 flex-1">{{ text }}</text>
    </view>
  </tl-card>
</template>
