<script setup lang="ts">
import type { ConnectStatus } from '@/core/connect-status'
import { computed } from 'vue'
import { t } from '@/core/i18n'

const props = defineProps<{ status: ConnectStatus }>()

const labels = {
  online: { text: t('device.status.online'), dot: 'bg-ok-dot' },
  offline: { text: t('device.status.offline'), dot: 'bg-muted' },
  unconnected: { text: t('device.status.unconnected'), dot: 'bg-muted' },
  unknown: { text: t('device.status.unknown'), dot: 'bg-muted' },
}
const state = computed(() => labels[props.status])
</script>

<template>
  <view class="connection-dot flex items-center gap-1 text-secondary">
    <view class="h-2 w-2 shrink-0 rounded-full" :class="state.dot" />
    <text>{{ state.text }}</text>
  </view>
</template>

<style>
.connection-dot {
  font-size: 26rpx;
}
</style>
