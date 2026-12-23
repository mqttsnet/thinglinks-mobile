<script setup lang="ts">
import type { SpaceDevice } from '../service'
import { connectStatusOf } from '@/core/connect-status'
import { deviceNameOf } from '../service'

defineProps<{ devices: SpaceDevice[] }>()
const emit = defineEmits<{ open: [device: string] }>()
</script>

<template>
  <view class="flex flex-col gap-2">
    <device-card
      v-for="device in devices"
      :key="device.deviceIdentification"
      :name="deviceNameOf(device)"
      :product="device.productName || undefined"
      :status="connectStatusOf(device.connectStatus)"
      navigates
      @press="emit('open', device.deviceIdentification)"
    />
  </view>
</template>
