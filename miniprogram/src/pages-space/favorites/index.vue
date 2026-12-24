<script setup lang="ts">
import type { SpaceDevice } from '@/features/space/service'
import { computed, ref } from 'vue'
import { AppResource } from '@/core/generated/app-resources'
import { t } from '@/core/i18n'
import { moveItem } from '@/core/reorder'
import OrderButtons from '@/features/space/components/order-buttons.vue'
import { useFavorites, useSaveFavorites } from '@/features/space/device-queries'
import { deviceNameOf, MAX_FAVORITES } from '@/features/space/service'
import { useSpacePage } from '@/features/space/space-page'
import { backWithToast, toast } from '@/ui/feedback'
import { useLoadState } from '@/ui/load-state'
import { useOnce } from '@/ui/once'

definePage({ style: { navigationBarTitleText: '编辑常用设备' } })

const { id, space, access, state: spaceState } = useSpacePage()
const allowed = computed(() => !!access.value?.has(AppResource.home))
const favoritesQuery = useFavorites(id, { enabled: () => allowed.value })
const { mutate: save, isPending } = useSaveFavorites()

const denied = computed(() => allowed.value ? undefined : { kind: 'forbidden' as const })
const state = useLoadState(spaceState, denied, favoritesQuery)

const devices = computed(() => new Map((space.value?.devices ?? []).map(device => [device.deviceIdentification, device])))
const idsOf = (list: SpaceDevice[]) => list.map(({ deviceIdentification }) => deviceIdentification)

/** 设备标识，按显示顺序 */
const selected = ref<string[]>([])
useOnce(() => favoritesQuery.data.value, (value) => { selected.value = idsOf(value) })
/** 已经离开空间的设备不再显示，保存时也不带上 */
const chosen = computed(() => selected.value.flatMap(device => devices.value.get(device) ?? []))
const others = computed(() => [...devices.value.values()].filter(({ deviceIdentification }) => !selected.value.includes(deviceIdentification)))

function add(device: string) {
  if (chosen.value.length >= MAX_FAVORITES) toast(t('favorite.edit.limit', MAX_FAVORITES))
  else selected.value = [...idsOf(chosen.value), device]
}
const remove = (device: string) => { selected.value = idsOf(chosen.value).filter(item => item !== device) }
const move = (from: number, to: number) => { selected.value = moveItem(idsOf(chosen.value), from, to) }

const submit = () => save({ id: id.value, devices: idsOf(chosen.value) }, { onSuccess: () => backWithToast(t('common.saved')) })
</script>

<template>
  <view class="p-4">
    <load-state-view v-if="state" :state="state" />
    <template v-else>
      <section-title :title="t('favorite.edit.selected')" />
      <tl-card v-if="chosen.length">
        <view v-for="(device, index) in chosen" :key="device.deviceIdentification" class="flex items-center py-1 pl-4 pr-1">
          <text class="min-w-0 flex-1 text-primary break-word">{{ deviceNameOf(device) }}</text>
          <order-buttons :name="deviceNameOf(device)" :index="index" :count="chosen.length" @move="move(index, $event)" />
          <tl-icon-button icon="i-tl-close" :label="`${t('favorite.remove')} ${deviceNameOf(device)}`" @press="remove(device.deviceIdentification)" />
        </view>
      </tl-card>
      <tl-card v-else tone="tint">
        <view class="p-4 text-center text-primary">{{ t('home.favorites.empty') }}</view>
      </tl-card>
      <view class="px-1 pt-2 text-sm text-secondary">{{ t('favorite.edit.limit', MAX_FAVORITES) }}</view>

      <view class="mt-3">
        <section-title :title="t('favorite.edit.others')" />
        <tl-card v-if="others.length">
          <view v-for="device in others" :key="device.deviceIdentification" class="min-h-12 flex items-center gap-3 px-4 py-2" hover-class="bg-inset" role="button" :aria-label="`${t('favorite.add')} ${deviceNameOf(device)}`" @click="add(device.deviceIdentification)">
            <text class="min-w-0 flex-1 text-primary break-word">{{ deviceNameOf(device) }}</text>
            <view class="i-tl-plus shrink-0 text-xl text-brand" />
          </view>
        </tl-card>
        <view v-else class="px-1 text-sm text-secondary">{{ t('favorite.edit.others.empty') }}</view>
      </view>

      <view class="mt-6">
        <tl-button :text="t('common.save')" :loading="isPending" @press="submit" />
      </view>
    </template>
  </view>
</template>
