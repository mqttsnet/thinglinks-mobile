<script setup lang="ts">
import type { ConnectStatus } from '@/core/connect-status'
import { computed } from 'vue'
import { t } from '@/core/i18n'

const props = defineProps<{ name: string, product?: string, status: ConnectStatus, navigates?: boolean }>()
const emit = defineEmits<{ press: [] }>()

const labels = {
  online: { text: t('device.status.online'), dot: 'bg-ok-dot' },
  offline: { text: t('device.status.offline'), dot: 'bg-muted' },
  unconnected: { text: t('device.status.unconnected'), dot: 'bg-muted' },
  unknown: { text: t('device.status.unknown'), dot: 'bg-muted' },
}
const state = computed(() => labels[props.status])
</script>

<template>
  <tl-card>
    <tl-list-row :title="name" :detail="product" :navigates="navigates" @press="emit('press')">
      <template #leading>
        <view class="i-tl-chip text-brand text-2xl" />
      </template>
      <template #trailing>
        <view class="device-card__state flex items-center gap-1 text-secondary">
          <view class="h-2 w-2 rounded-full" :class="state.dot" />
          <text>{{ state.text }}</text>
        </view>
      </template>
    </tl-list-row>
  </tl-card>
</template>

<style>
.device-card__state {
  font-size: 26rpx;
}
</style>
