<script setup lang="ts">
import type { ConnectStatus } from '@/core/connect-status'

defineProps<{ name: string, gateway?: boolean, status: ConnectStatus }>()
const emit = defineEmits<{ press: [] }>()
</script>

<template>
  <tl-card>
    <view class="flex flex-col gap-2 p-4" hover-class="bg-inset" role="button" @click="emit('press')">
      <view class="h-9 w-9 flex items-center justify-center text-title-l bg-brand-soft text-brand radius-s">
        <view :class="gateway ? 'i-tl-gateway' : 'i-tl-chip'" />
      </view>
      <view class="device-tile__name text-callout font-medium text-primary">{{ name }}</view>
      <connection-dot :status="status" />
    </view>
  </tl-card>
</template>

<style>
/* 固定占两行，同一排的卡片才一样高 */
.device-tile__name {
  display: -webkit-box;
  height: 2.8em;
  overflow: hidden;
  line-height: 1.4;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}
</style>
