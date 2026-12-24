<script setup lang="ts">
import type { RoomDevices } from '@/features/space/devices'
import type { SpaceDevice, SpaceRoom } from '@/features/space/service'
import { computed, ref } from 'vue'
import { t } from '@/core/i18n'
import { moveItem } from '@/core/reorder'
import OrderButtons from '@/features/space/components/order-buttons.vue'
import RoomEditor from '@/features/space/components/room-editor.vue'
import { devicesByRoom, statusCountsOf } from '@/features/space/devices'
import { useDeleteRoom, useMoveRoom, useSaveRoom } from '@/features/space/queries'
import { useSpacePage } from '@/features/space/space-page'
import { choose, confirm } from '@/ui/feedback'

definePage({ style: { navigationBarTitleText: '房间管理' } })

const { id, space, state } = useSpacePage('edit')
const { mutate: save, isPending: saving } = useSaveRoom()
const { mutate: move, isPending: moving } = useMoveRoom()
const { mutate: remove } = useDeleteRoom()

/** 正在改哪个房间的名称，空字符串是新建 */
const editing = ref<string>()
/** 正在保存的顺序。保存失败就丢掉，恢复原来的 */
const pending = ref<SpaceRoom[]>()
const rooms = computed(() => devicesByRoom(pending.value ?? space.value?.rooms ?? [], space.value?.devices ?? []).rooms)

const summaryOf = (devices: SpaceDevice[]) => devices.length ? t('room.devices', devices.length, statusCountsOf(devices).online) : t('room.devices.empty')

const saveRoom = (name: string) => save({ id: id.value, roomId: editing.value || undefined, name }, { onSuccess: () => { editing.value = undefined } })

function moveRoom(from: number, to: number) {
  if (moving.value) return
  const list = rooms.value.map(({ room }) => room)
  pending.value = moveItem(list, from, to)
  move({ id: id.value, roomId: list[from].id, index: to }, { onSettled: () => { pending.value = undefined } })
}

async function openMenu({ room, devices }: RoomDevices<SpaceDevice>) {
  const item = await choose([{ text: t('room.rename') }, { text: t('room.delete') }])
  if (!item) return
  if (item.text === t('room.rename')) {
    editing.value = room.id
    return
  }
  const message = devices.length ? t('room.delete.confirmWithDevices', room.roomName, devices.length) : t('room.delete.confirm', room.roomName)
  if (await confirm(message, { action: t('common.delete'), danger: true })) remove({ id: id.value, roomId: room.id })
}
</script>

<template>
  <view class="flex flex-col gap-3 p-4">
    <tl-state-view v-if="state" :kind="state.kind" :title="state.title" :message="state.message" :action="state.action" @action="state.run?.()" />
    <template v-else>
      <tl-card v-if="!rooms.length" tone="tint">
        <view class="flex flex-col items-center gap-2 px-4 py-6 text-center">
          <view class="i-tl-door text-2xl text-brand" />
          <view class="text-primary">{{ t('room.empty') }}</view>
        </view>
      </tl-card>
      <view v-for="(item, index) in rooms" :key="item.room.id">
        <room-editor v-if="editing === item.room.id" :name="item.room.roomName" :saving="saving" @save="saveRoom" @cancel="editing = undefined" />
        <tl-card v-else>
          <view class="flex items-center py-2 pl-4 pr-1">
            <view class="min-w-0 flex-1">
              <view class="rooms__name text-primary">{{ item.room.roomName }}</view>
              <view class="mt-1 text-sm text-secondary">{{ summaryOf(item.devices) }}</view>
            </view>
            <order-buttons :name="item.room.roomName" :index="index" :count="rooms.length" :disabled="moving" @move="moveRoom(index, $event)" />
            <tl-icon-button icon="i-tl-more" :label="`${t('common.more')} ${item.room.roomName}`" @press="openMenu(item)" />
          </view>
        </tl-card>
      </view>
      <room-editor v-if="editing === ''" :saving="saving" @save="saveRoom" @cancel="editing = undefined" />
      <view v-else class="mt-3">
        <tl-button :text="t('room.create')" @press="editing = ''" />
      </view>
    </template>
  </view>
</template>

<style>
.rooms__name {
  word-break: break-word;
}
</style>
