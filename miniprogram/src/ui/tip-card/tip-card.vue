<script setup lang="ts">
/** 一段提示，不能点 */
defineProps<{ text: string }>()
</script>

<template>
  <tl-card tone="tint">
    <view class="flex items-center gap-3 p-4 text-subhead text-primary">
      <view class="i-tl-info shrink-0 text-title-l text-brand" />
      <text class="min-w-0 flex-1">{{ text }}</text>
    </view>
  </tl-card>
</template>
