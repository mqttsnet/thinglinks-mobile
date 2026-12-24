<script setup lang="ts">
import { computed } from 'vue'
import { AppResource } from '@/core/generated/app-resources'
import { t } from '@/core/i18n'
import DeviceList from '@/features/space/components/device-list.vue'
import MemberSummary from '@/features/space/components/member-summary.vue'
import RoomGrid from '@/features/space/components/room-grid.vue'
import SpaceHero from '@/features/space/components/space-hero.vue'
import { devicesByRoom } from '@/features/space/devices'
import { homeSpaceOf, useHomeSpace } from '@/features/space/home-space'
import { useExitSpace, useSpaces } from '@/features/space/queries'
import { useSpacePage } from '@/features/space/space-page'
import { navigate } from '@/navigation'
import { choose, confirm } from '@/ui/feedback'

definePage({ style: { navigationBarTitleText: '空间' } })

const { id, space, access, role, guard, state } = useSpacePage()
const { mutate: exit } = useExitSpace()

const homeSpace = useHomeSpace()
const { data: spaces } = useSpaces(() => !state.value)
/** 没有首页权限，或者空间列表还没取到时不显示和首页有关的内容 */
const onHome = computed(() => {
  if (!access.value?.has(AppResource.home) || !spaces.value) return undefined
  return homeSpaceOf(spaces.value, homeSpace.saved)?.id === id.value ? 'yes' : 'no'
})

const grouped = computed(() => devicesByRoom(space.value?.rooms ?? [], space.value?.devices ?? []))
/** 设备按房间分组，空房间不列，没有分配的放最后 */
const groups = computed(() => [
  ...grouped.value.rooms.map(({ room, devices }) => ({ id: room.id, name: room.roomName, devices })),
  { id: '', name: t('space.detail.unassigned'), devices: grouped.value.unassigned },
].filter(({ devices }) => devices.length))

async function exitSpace(action: 'leave' | 'delete') {
  if (await confirm(t(`space.${action}.confirm`), { danger: true })) exit({ id: id.value, action }, { onSuccess: () => uni.navigateBack() })
}

const edit = guard('edit', () => navigate('space/form', { id: id.value }))
const editRooms = guard('edit', () => navigate('space/rooms', { id: id.value }))
const invite = guard('manage-members', () => navigate('space/invite', { id: id.value }))
const bind = guard('bind-device', () => navigate('space/bind', { id: id.value }))
const transfer = guard('transfer', () => navigate('space/transfer', { id: id.value }))
const remove = guard('delete', () => exitSpace('delete'))
const leave = guard('leave', () => exitSpace('leave'))

const menu = computed(() => [
  { text: t('space.edit.title'), ...edit.value },
  { text: t('space.transfer.title'), ...transfer.value },
  { text: t('space.delete'), ...remove.value },
  { text: t('space.leave'), ...leave.value },
].filter(({ visible }) => visible))
const openMenu = async () => (await choose(menu.value))?.press()
</script>

<template>
  <view class="p-4">
    <load-state-view v-if="state" :state="state" />
    <template v-else-if="space">
      <space-hero :space="space" :role="role" :on-home="onHome" :menu="menu.length > 0" @show="homeSpace.show(id)" @menu="openMenu" />

      <view class="mt-3">
        <member-summary :members="space.members" :invite="invite" @press="navigate('space/members', { id })" />
      </view>

      <view class="mt-3">
        <section-title :title="t('space.detail.rooms')" :action="editRooms.visible ? t('room.manage') : undefined" :locked="editRooms.locked" @action="editRooms.press" />
        <room-grid v-if="grouped.rooms.length" :rooms="grouped.rooms" @open="navigate('space/room', { id, room: $event })" />
        <view v-else class="px-1 text-sm text-secondary">{{ t('room.empty') }}</view>
      </view>

      <view class="mt-3">
        <section-title :title="t('space.detail.devices')" />
        <view v-if="!groups.length" class="px-1 text-sm text-secondary">{{ t('space.detail.devices.empty') }}</view>
        <view v-for="group in groups" :key="group.id" class="pb-3">
          <view class="px-1 pb-2 text-sm text-secondary">{{ group.name }}</view>
          <device-list :devices="group.devices" @open="navigate('space/device', { id, device: $event })" />
        </view>
      </view>

      <view v-if="bind.visible" class="mt-3">
        <tl-card>
          <tl-list-row :title="t('space.bind.title')" icon="i-tl-link" navigates :locked="bind.locked" @press="bind.press" />
        </tl-card>
      </view>
    </template>
  </view>
</template>
