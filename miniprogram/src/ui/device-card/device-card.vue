<script setup lang="ts">
import type { ConnectStatus } from '@/core/connect-status'

defineProps<{ name: string, product?: string, status: ConnectStatus, navigates?: boolean }>()
const emit = defineEmits<{ press: [] }>()
</script>

<template>
  <tl-card>
    <tl-list-row :title="name" :detail="product" icon="i-tl-chip" :navigates="navigates" @press="emit('press')">
      <template #trailing>
        <connection-dot :status="status" />
      </template>
    </tl-list-row>
  </tl-card>
</template>
