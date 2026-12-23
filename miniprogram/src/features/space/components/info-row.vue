<script setup lang="ts">
/** 名称和值成对的一行，值可以换行。copyable 时点一下复制 */
defineProps<{ label: string, value: string, copyable?: boolean }>()
const emit = defineEmits<{ copy: [] }>()
</script>

<template>
  <view class="info-row flex items-center gap-3 px-4 py-3" :hover-class="copyable ? 'bg-inset' : 'none'" :role="copyable ? 'button' : undefined" @click="copyable && emit('copy')">
    <text class="shrink-0 text-secondary">{{ label }}</text>
    <text class="info-row__value min-w-0 flex-1 text-right text-primary">{{ value }}</text>
    <view v-if="copyable" class="i-tl-copy shrink-0 text-brand" />
  </view>
</template>

<style>
.info-row {
  min-height: 88rpx;
  font-size: 30rpx;
}

.info-row__value {
  word-break: break-word;
}
</style>
