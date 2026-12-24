<script setup lang="ts">
/** icon 写前面图标的类名，其他内容放进 leading 插槽。locked 显示小锁，点了由外面说明原因 */
defineProps<{ title: string, detail?: string, icon?: string, navigates?: boolean, locked?: boolean }>()
const emit = defineEmits<{ press: [] }>()
</script>

<template>
  <view
    class="flex min-h-13 items-center gap-3 px-4 py-3 text-body"
    :hover-class="navigates ? 'bg-inset' : 'none'"
    :role="navigates ? 'button' : undefined"
    @click="navigates && emit('press')"
  >
    <view v-if="icon" class="shrink-0 text-2xl text-brand" :class="icon" />
    <slot name="leading" />
    <view class="min-w-0 flex-1">
      <view class="truncate text-primary">{{ title }}</view>
      <view v-if="detail" class="mt-4rpx truncate text-footnote text-secondary">{{ detail }}</view>
    </view>
    <slot name="trailing" />
    <view v-if="locked" class="i-tl-lock text-tertiary" />
    <view v-if="navigates" class="i-tl-chevron-right text-tertiary" />
  </view>
</template>
