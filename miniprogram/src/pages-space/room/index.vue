<script setup lang="ts">
import { computed } from 'vue'
import { t } from '@/core/i18n'
import DeviceList from '@/features/space/components/device-list.vue'
import { devicesByRoom } from '@/features/space/devices'
import { useSpacePage } from '@/features/space/space-page'
import { navigate, usePageParams, usePageTitle } from '@/navigation'

definePage({ style: { navigationBarTitleText: '房间' } })

const { id, space, state } = useSpacePage()
const params = usePageParams<'space/room'>()
const item = computed(() => devicesByRoom(space.value?.rooms ?? [], space.value?.devices ?? []).rooms.find(({ room }) => room.id === params.value?.room))
usePageTitle(() => item.value?.room.roomName)
</script>

<template>
  <view class="p-4">
    <load-state-view v-if="state" :state="state" />
    <tl-state-view v-else-if="!item?.devices.length" kind="empty" :title="t('room.devices.empty')" />
    <device-list v-else :devices="item.devices" @open="navigate('space/device', { id, device: $event })" />
  </view>
</template>
