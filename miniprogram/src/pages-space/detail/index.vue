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
import { openSpacePage } from '@/features/space/navigation'
import { whenGranted } from '@/features/space/permission'
import { useExitSpace, useSpaces } from '@/features/space/queries'
import { useSpacePage } from '@/features/space/space-page'
import { choose, confirm } from '@/ui/feedback'

definePage({ style: { navigationBarTitleText: '空间' } })

const { id, space, access, role, check, state } = useSpacePage()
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

const menu = computed(() => [
  { text: t('space.edit.title'), permission: check('edit'), run: () => openSpacePage('form', { id: id.value }) },
  { text: t('space.transfer.title'), permission: check('transfer'), run: () => openSpacePage('transfer', { id: id.value }) },
  { text: t('space.delete'), permission: check('delete'), run: () => exitSpace('delete') },
  { text: t('space.leave'), permission: check('leave'), run: () => exitSpace('leave') },
].filter(({ permission }) => permission !== 'hidden'))

async function openMenu() {
  const item = await choose(menu.value)
  if (item) whenGranted(item.permission, item.run)
}
</script>

<template>
  <view class="p-4">
    <tl-state-view v-if="state" :kind="state.kind" :title="state.title" :message="state.message" :action="state.action" @action="state.run?.()" />
    <template v-else-if="space">
      <space-hero :space="space" :role="role" :on-home="onHome" :menu="menu.length > 0" @show="homeSpace.show(id)" @menu="openMenu" />

      <view class="mt-3">
        <member-summary
          :members="space.members"
          :invite="check('manage-members')"
          @press="openSpacePage('members', { id })"
          @invite="whenGranted(check('manage-members'), () => openSpacePage('invite', { id }))"
        />
      </view>

      <view class="mt-3">
        <section-title
          :title="t('space.detail.rooms')"
          :action="check('edit') === 'hidden' ? undefined : t('room.manage')"
          :locked="check('edit') !== 'granted'"
          @action="whenGranted(check('edit'), () => openSpacePage('rooms', { id }))"
        />
        <room-grid v-if="grouped.rooms.length" :rooms="grouped.rooms" @open="openSpacePage('room', { id, room: $event })" />
        <view v-else class="px-1 text-sm text-secondary">{{ t('room.empty') }}</view>
      </view>

      <view class="mt-3">
        <section-title :title="t('space.detail.devices')" />
        <view v-if="!groups.length" class="px-1 text-sm text-secondary">{{ t('space.detail.devices.empty') }}</view>
        <view v-for="group in groups" :key="group.id" class="pb-3">
          <view class="px-1 pb-2 text-sm text-secondary">{{ group.name }}</view>
          <device-list :devices="group.devices" @open="openSpacePage('device', { id, device: $event })" />
        </view>
      </view>

      <view v-if="check('bind-device') !== 'hidden'" class="mt-3">
        <tl-card>
          <tl-list-row :title="t('space.bind.title')" navigates @press="whenGranted(check('bind-device'), () => openSpacePage('bind', { id }))">
            <template #leading>
              <view class="i-tl-link text-2xl text-brand" />
            </template>
            <template #trailing>
              <view v-if="check('bind-device') !== 'granted'" class="i-tl-lock text-tertiary" />
            </template>
          </tl-list-row>
        </tl-card>
      </view>
    </template>
  </view>
</template>
