<script setup lang="ts">
import type { ConnectStatus } from '@/core/connect-status'

defineProps<{ name: string, gateway?: boolean, status: ConnectStatus }>()
const emit = defineEmits<{ press: [] }>()
</script>

<template>
  <tl-card>
    <view class="device-tile flex flex-col gap-2 p-4" hover-class="bg-inset" role="button" @click="emit('press')">
      <view class="device-tile__icon flex items-center justify-center bg-brand-soft text-brand">
        <view :class="gateway ? 'i-tl-gateway' : 'i-tl-chip'" />
      </view>
      <view class="device-tile__name font-medium text-primary">{{ name }}</view>
      <connection-dot :status="status" />
    </view>
  </tl-card>
</template>

<style>
.device-tile__icon {
  width: 72rpx;
  height: 72rpx;
  font-size: 40rpx;
  border-radius: var(--tl-radius-s);
}

/* 固定占两行，同一排的卡片才一样高 */
.device-tile__name {
  display: -webkit-box;
  height: 2.8em;
  overflow: hidden;
  font-size: 30rpx;
  line-height: 1.4;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}
</style>
