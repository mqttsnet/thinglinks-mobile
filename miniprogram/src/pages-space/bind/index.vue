<script setup lang="ts">
import { onReachBottom } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { useDebounced } from '@/core/debounced'
import { t } from '@/core/i18n'
import { useBindableDevices } from '@/features/space/device-queries'
import { deviceNameOf } from '@/features/space/service'
import { useSpacePage } from '@/features/space/space-page'
import { usePageTitle } from '@/navigation'
import { useLoadState } from '@/ui/load-state'

usePageTitle(() => t('space.bind.title'))

const input = ref('')
const keyword = useDebounced(input)

const { id, check, state } = useSpacePage('bind-device')
const list = useBindableDevices(id, keyword, () => check('bind-device') === 'granted')
const { data: devices, loadMore, isLoadingMore, isLoadMoreError, bound, bind, binding } = list
const listState = useLoadState(list)

onReachBottom(loadMore)

function bindDevice(device: string) {
  if (!binding.value && !bound.has(device)) bind(device)
}
</script>

<template>
  <view class="flex flex-col gap-3 p-4">
    <load-state-view v-if="state" :state="state" />
    <template v-else>
      <tl-text-field v-model="input" :placeholder="t('space.bind.search')" />
      <tip-card :text="t('space.bind.hint')" />
      <load-state-view v-if="listState" :state="listState" />
      <tl-state-view v-else-if="!devices?.length" kind="empty" :title="t('space.bind.empty')" />
      <template v-else>
        <tl-card>
          <tl-list-row v-for="device in devices" :key="device.deviceIdentification" :title="deviceNameOf(device)" :detail="device.deviceIdentification" icon="i-tl-chip">
            <template #trailing>
              <view v-if="bound.has(device.deviceIdentification)" class="min-h-11 min-w-11 flex shrink-0 items-center justify-end gap-1 text-sm text-ok">
                <view class="i-tl-check" />
                <text>{{ t('space.bind.done') }}</text>
              </view>
              <view v-else class="min-h-11 min-w-11 flex shrink-0 items-center justify-end text-brand" role="button" :aria-label="`${t('space.bind.action')} ${deviceNameOf(device)}`" @click="bindDevice(device.deviceIdentification)">
                <tl-loading v-if="binding === device.deviceIdentification" />
                <tl-tag v-else :text="t('space.bind.action')" tone="brand" />
              </view>
            </template>
          </tl-list-row>
        </tl-card>
        <view v-if="isLoadingMore" class="flex justify-center py-3 text-brand">
          <tl-loading />
        </view>
        <tl-button v-else-if="isLoadMoreError" :text="t('common.retry')" variant="secondary" @press="loadMore" />
      </template>
    </template>
  </view>
</template>
