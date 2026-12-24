<script setup lang="ts">
/** icon 写前面图标的类名，其他内容放进 leading 插槽。locked 是不能操作的原因，显示成小锁，点了由外面提示 */
defineProps<{ title: string, detail?: string, icon?: string, navigates?: boolean, locked?: string }>()
const emit = defineEmits<{ press: [] }>()
</script>

<template>
  <view
    class="box-border flex min-h-13 items-center gap-3 px-4 py-3 text-body"
    :hover-class="navigates ? 'bg-inset' : 'none'"
    :role="navigates ? 'button' : undefined"
    @click="navigates && emit('press')"
  >
    <view v-if="icon" class="shrink-0 text-display-s text-brand" :class="icon" />
    <slot name="leading" />
    <view class="min-w-0 flex flex-1 flex-wrap items-center gap-x-3 gap-y-1">
      <view class="flex-text break-word">
        <view class="text-primary">{{ title }}</view>
        <view v-if="detail" class="mt-4rpx text-footnote text-secondary">{{ detail }}</view>
      </view>
      <slot name="trailing" />
    </view>
    <view v-if="locked" class="i-tl-lock text-tertiary" role="img" :aria-label="locked" />
    <view v-if="navigates" class="i-tl-chevron-right text-tertiary" />
  </view>
</template>
