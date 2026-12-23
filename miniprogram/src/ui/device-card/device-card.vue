<script setup lang="ts">
import type { ConnectStatus } from '@/core/connect-status'

defineProps<{ name: string, product?: string, status: ConnectStatus, navigates?: boolean }>()
const emit = defineEmits<{ press: [] }>()
</script>

<template>
  <tl-card>
    <tl-list-row :title="name" :detail="product" :navigates="navigates" @press="emit('press')">
      <template #leading>
        <view class="i-tl-chip text-brand text-2xl" />
      </template>
      <template #trailing>
        <connection-dot :status="status" />
      </template>
    </tl-list-row>
  </tl-card>
</template>
