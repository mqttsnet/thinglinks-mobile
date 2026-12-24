<script setup lang="ts">
import type { ConnectStatus } from '@/core/connect-status'
import { t } from '@/core/i18n'

defineProps<{ status: ConnectStatus }>()
</script>

<template>
  <view class="flex items-center gap-1 text-footnote text-secondary">
    <view class="h-2 w-2 shrink-0 rounded-full" :class="status === 'online' ? 'bg-ok-dot' : 'bg-muted'" />
    <text>{{ t(`device.status.${status}`) }}</text>
  </view>
</template>
