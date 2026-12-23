<script setup lang="ts">
import type { RoomDevices } from '../devices'
import type { SpaceDevice } from '../service'
import { t } from '@/core/i18n'
import { statusCountsOf } from '../devices'

defineProps<{ rooms: RoomDevices<SpaceDevice>[] }>()
const emit = defineEmits<{ open: [room: string] }>()

const summaryOf = (devices: SpaceDevice[]) => devices.length ? t('room.devices', devices.length, statusCountsOf(devices).online) : t('room.devices.empty')
</script>

<template>
  <view class="grid grid-cols-2 gap-3">
    <tl-card v-for="{ room, devices } in rooms" :key="room.id">
      <view class="room-grid__room p-4" hover-class="bg-inset" role="button" @click="emit('open', room.id)">
        <view class="flex items-center gap-2">
          <view class="i-tl-door shrink-0 text-xl text-brand" />
          <text class="truncate font-medium text-primary">{{ room.roomName }}</text>
        </view>
        <view class="mt-1 text-sm text-secondary">{{ summaryOf(devices) }}</view>
      </view>
    </tl-card>
  </view>
</template>

<style>
.room-grid__room {
  min-height: 120rpx;
}
</style>
