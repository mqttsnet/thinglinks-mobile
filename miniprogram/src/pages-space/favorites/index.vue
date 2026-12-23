<script setup lang="ts">
import type { SpaceDevice } from '@/features/space/service'
import { computed, ref, watch } from 'vue'
import { AppResource } from '@/core/generated/app-resources'
import { t } from '@/core/i18n'
import { moveItem } from '@/core/reorder'
import OrderButtons from '@/features/space/components/order-buttons.vue'
import { useFavorites, useSaveFavorites } from '@/features/space/device-queries'
import { deviceNameOf, MAX_FAVORITES } from '@/features/space/service'
import { useSpacePage } from '@/features/space/space-page'
import { toast } from '@/ui/feedback'
import { loadStateOf } from '@/ui/load-state'

definePage({ style: { navigationBarTitleText: '编辑常用设备' } })

const { id, space, access, state: spaceState } = useSpacePage()
const allowed = computed(() => !!access.value?.has(AppResource.home))
const { data: favorites, error, refetch } = useFavorites(id, { enabled: () => allowed.value })
const { mutate: save, isPending } = useSaveFavorites()

const state = computed(() => spaceState.value
  ?? (allowed.value ? loadStateOf({ data: favorites.value, error: error.value, retry: refetch }) : { kind: 'forbidden' as const }))

/** 设备标识，按显示顺序。只填一次，后台刷新不能覆盖正在调整的内容 */
const selected = ref<string[]>()
watch(favorites, (value) => { selected.value ??= value?.map(({ deviceIdentification }) => deviceIdentification) }, { immediate: true })

const devices = computed(() => new Map((space.value?.devices ?? []).map(device => [device.deviceIdentification, device])))
/** 已经离开空间的设备不再显示，保存时也不带上 */
const chosen = computed(() => (selected.value ?? []).flatMap(device => devices.value.get(device) ?? []))
const others = computed(() => [...devices.value.values()].filter(({ deviceIdentification }) => !selected.value?.includes(deviceIdentification)))
const idsOf = (list: SpaceDevice[]) => list.map(({ deviceIdentification }) => deviceIdentification)

function add(device: string) {
  if (chosen.value.length >= MAX_FAVORITES) toast(t('favorite.edit.limit', MAX_FAVORITES))
  else selected.value = [...idsOf(chosen.value), device]
}
const remove = (device: string) => { selected.value = idsOf(chosen.value).filter(item => item !== device) }
const move = (from: number, to: number) => { selected.value = moveItem(idsOf(chosen.value), from, to) }

const submit = () => save({ id: id.value, devices: idsOf(chosen.value) }, {
  async onSuccess() {
    await uni.navigateBack()
    toast(t('common.saved'))
  },
})
</script>

<template>
  <view class="p-4">
    <tl-state-view v-if="state" :kind="state.kind" :title="state.title" :message="state.message" :action="state.action" @action="state.run?.()" />
    <template v-else>
      <section-title :title="t('favorite.edit.selected')" />
      <tl-card v-if="chosen.length">
        <view v-for="(device, index) in chosen" :key="device.deviceIdentification" class="flex items-center py-1 pl-4 pr-1">
          <text class="favorites__name min-w-0 flex-1 text-primary">{{ deviceNameOf(device) }}</text>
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
          <view v-for="device in others" :key="device.deviceIdentification" class="favorites__other flex items-center gap-3 px-4 py-2" hover-class="bg-inset" role="button" :aria-label="`${t('favorite.add')} ${deviceNameOf(device)}`" @click="add(device.deviceIdentification)">
            <text class="favorites__name min-w-0 flex-1 text-primary">{{ deviceNameOf(device) }}</text>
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

<style>
.favorites__name {
  word-break: break-word;
}

.favorites__other {
  min-height: 96rpx;
}
</style>
