<script setup lang="ts">
import { computed, watch } from 'vue'
import { t } from '@/core/i18n'
import DeviceList from '@/features/space/components/device-list.vue'
import { devicesByRoom } from '@/features/space/devices'
import { openSpacePage } from '@/features/space/navigation'
import { useSpacePage } from '@/features/space/space-page'

definePage({ style: { navigationBarTitleText: '房间' } })

const { id, params, space, state } = useSpacePage()
const item = computed(() => devicesByRoom(space.value?.rooms ?? [], space.value?.devices ?? []).rooms.find(({ room }) => room.id === params.value.room))
watch(() => item.value?.room.roomName, (title) => { if (title) uni.setNavigationBarTitle({ title }) }, { immediate: true })
</script>

<template>
  <view class="p-4">
    <tl-state-view v-if="state" :kind="state.kind" :title="state.title" :message="state.message" :action="state.action" @action="state.run?.()" />
    <tl-state-view v-else-if="!item?.devices.length" kind="empty" :title="t('room.devices.empty')" />
    <device-list v-else :devices="item.devices" @open="openSpacePage('device', { id, device: $event })" />
  </view>
</template>
