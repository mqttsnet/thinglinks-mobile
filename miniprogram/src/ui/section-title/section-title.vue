<script setup lang="ts">
/** 一组内容的标题，右侧可以带一个文字操作。locked 表示空间身份不够，点了由外面提示 */
defineProps<{ title: string, action?: string, locked?: boolean }>()
const emit = defineEmits<{ action: [] }>()
</script>

<template>
  <view class="min-h-11 flex items-center justify-between gap-3 px-1 text-body">
    <view class="font-semibold text-primary">{{ title }}</view>
    <view v-if="action" class="min-h-11 min-w-11 flex shrink-0 items-center justify-end gap-1 text-subhead text-brand" role="button" @click="emit('action')">
      <view v-if="locked" class="i-tl-lock text-tertiary" />
      <text>{{ action }}</text>
    </view>
  </view>
</template>
