<script setup lang="ts">
defineProps<{ title: string, detail?: string, navigates?: boolean }>()
const emit = defineEmits<{ press: [] }>()
</script>

<template>
  <view
    class="tl-list-row flex items-center gap-3 px-4 py-3"
    :hover-class="navigates ? 'bg-inset' : 'none'"
    :role="navigates ? 'button' : undefined"
    @click="navigates && emit('press')"
  >
    <slot name="leading" />
    <view class="min-w-0 flex-1">
      <view class="truncate text-primary">{{ title }}</view>
      <view v-if="detail" class="tl-list-row__detail truncate text-secondary">{{ detail }}</view>
    </view>
    <slot name="trailing" />
    <view v-if="navigates" class="i-tl-chevron-right text-tertiary" />
  </view>
</template>

<style>
.tl-list-row {
  min-height: 104rpx;
  font-size: 32rpx;
}

.tl-list-row__detail {
  margin-top: 4rpx;
  font-size: 26rpx;
}
</style>
