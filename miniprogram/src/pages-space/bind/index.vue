<script setup lang="ts">
import { onReachBottom } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { useDebounced } from '@/core/debounced'
import { t } from '@/core/i18n'
import { useBindableDevices } from '@/features/space/device-queries'
import { deviceNameOf } from '@/features/space/service'
import { useSpacePage } from '@/features/space/space-page'
import { loadStateOf } from '@/ui/load-state'

definePage({ style: { navigationBarTitleText: '绑定企业设备' } })

const input = ref('')
const keyword = useDebounced(input)

const { id, check, state } = useSpacePage('bind-device')
const { devices, error, refetch, hasNextPage, isFetchingNextPage, isFetchNextPageError, fetchNextPage, bound, bind, binding } = useBindableDevices(id, keyword, () => check('bind-device') === 'granted')
const listState = computed(() => loadStateOf({ data: devices.value, error: error.value, retry: refetch }))

function loadMore() {
  if (hasNextPage.value && !isFetchingNextPage.value) fetchNextPage()
}
onReachBottom(loadMore)

function bindDevice(device: string) {
  if (!binding.value && !bound.has(device)) bind(device)
}
</script>

<template>
  <view class="flex flex-col gap-3 p-4">
    <tl-state-view v-if="state" :kind="state.kind" :title="state.title" :message="state.message" :action="state.action" @action="state.run?.()" />
    <template v-else>
      <tl-text-field v-model="input" :placeholder="t('space.bind.search')" />
      <tl-card tone="tint">
        <view class="flex items-center gap-3 p-4 text-sm text-primary">
          <view class="i-tl-info shrink-0 text-xl text-brand" />
          <text class="min-w-0 flex-1">{{ t('space.bind.hint') }}</text>
        </view>
      </tl-card>
      <tl-state-view v-if="listState" :kind="listState.kind" :title="listState.title" :message="listState.message" :action="listState.action" @action="listState.run?.()" />
      <tl-state-view v-else-if="!devices?.length" kind="empty" :title="t('space.bind.empty')" />
      <template v-else>
        <tl-card>
          <tl-list-row v-for="device in devices" :key="device.deviceIdentification" :title="deviceNameOf(device)" :detail="device.deviceIdentification">
            <template #leading>
              <view class="i-tl-chip text-2xl text-brand" />
            </template>
            <template #trailing>
              <view v-if="bound.has(device.deviceIdentification)" class="bind__state flex shrink-0 items-center justify-end gap-1 text-sm text-ok">
                <view class="i-tl-check" />
                <text>{{ t('space.bind.done') }}</text>
              </view>
              <view v-else class="bind__state flex shrink-0 items-center justify-end" role="button" :aria-label="`${t('space.bind.action')} ${deviceNameOf(device)}`" @click="bindDevice(device.deviceIdentification)">
                <wd-loading v-if="binding === device.deviceIdentification" size="36rpx" />
                <tl-tag v-else :text="t('space.bind.action')" tone="brand" />
              </view>
            </template>
          </tl-list-row>
        </tl-card>
        <view v-if="isFetchingNextPage" class="flex justify-center py-3">
          <wd-loading size="40rpx" />
        </view>
        <tl-button v-else-if="isFetchNextPageError" :text="t('common.retry')" variant="secondary" @press="loadMore" />
      </template>
    </template>
  </view>
</template>

<style>
.bind__state {
  min-width: 88rpx;
  min-height: 88rpx;
}
</style>
