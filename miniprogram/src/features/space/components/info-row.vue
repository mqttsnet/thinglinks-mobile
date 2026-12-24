<script setup lang="ts">
/** 名称和值成对的一行，值可以换行。copyable 时点一下复制 */
defineProps<{ label: string, value: string, copyable?: boolean }>()
const emit = defineEmits<{ copy: [] }>()
</script>

<template>
  <view class="flex min-h-11 items-center gap-3 px-4 py-3 text-callout" :hover-class="copyable ? 'bg-inset' : 'none'" :role="copyable ? 'button' : undefined" @click="copyable && emit('copy')">
    <text class="shrink-0 text-secondary">{{ label }}</text>
    <text class="min-w-0 flex-1 text-right text-primary break-word">{{ value }}</text>
    <view v-if="copyable" class="i-tl-copy shrink-0 text-brand" />
  </view>
</template>
