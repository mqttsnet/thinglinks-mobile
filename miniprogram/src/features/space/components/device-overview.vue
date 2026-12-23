<script setup lang="ts">
import type { SpaceDevice } from '../service'
import { computed } from 'vue'
import { t } from '@/core/i18n'
import { statusCountsOf } from '../devices'

const props = defineProps<{ devices: SpaceDevice[] }>()

const counts = computed(() => statusCountsOf(props.devices))
/** 数字要单独放大，所以把文案从数字的位置拆开 */
const online = t('home.overview.online', '\n').split('\n')
const parts = computed(() => [
  { key: 'online', count: counts.value.online, text: t('home.overview.legend.online', counts.value.online), bar: 'device-overview__bar--online', dot: 'bg-ok-dot' },
  { key: 'offline', count: counts.value.offline, text: t('home.overview.legend.offline', counts.value.offline), bar: 'device-overview__bar--offline', dot: 'bg-muted' },
  { key: 'unconnected', count: counts.value.unconnected, text: t('home.overview.legend.unconnected', counts.value.unconnected), bar: 'device-overview__bar--unconnected', dot: 'device-overview__dot--unconnected' },
])
</script>

<template>
  <tl-card>
    <view class="p-4">
      <view class="flex items-baseline gap-1 text-primary">
        <text v-if="online[0]">{{ online[0] }}</text>
        <text class="device-overview__count font-bold">{{ counts.online }}</text>
        <text class="flex-1 font-medium">{{ online[1] }}</text>
        <text class="text-sm text-secondary">{{ t('home.overview.total', counts.total) }}</text>
      </view>
      <view class="device-overview__bars mt-3 flex" role="img" :aria-label="parts.map(({ text }) => text).join('，')">
        <template v-for="part in parts" :key="part.key">
          <view v-if="part.count" class="device-overview__bar" :class="part.bar" :style="{ flexGrow: part.count }" />
        </template>
      </view>
      <!-- 比例条已经读过这三个数 -->
      <view class="mt-3 flex flex-wrap gap-4 text-sm text-secondary" aria-hidden="true">
        <view v-for="part in parts" :key="part.key" class="flex items-center gap-1">
          <view class="h-2 w-2 shrink-0 rounded-full" :class="part.dot" />
          <text>{{ part.text }}</text>
        </view>
      </view>
    </view>
  </tl-card>
</template>

<style>
.device-overview__count {
  font-size: 72rpx;
  font-variant-numeric: tabular-nums;
  line-height: 1.1;
}

.device-overview__bars {
  gap: 4rpx;
  height: 16rpx;
}

.device-overview__bar {
  flex-basis: 0;
  min-width: 16rpx;
  border-radius: 8rpx;
}

.device-overview__bar--online {
  background: var(--tl-color-ok-dot);
}

.device-overview__bar--offline {
  background: var(--tl-color-muted-dot);
}

/* 空心表示从来没有连接过，和离线区分开 */
.device-overview__bar--unconnected,
.device-overview__dot--unconnected {
  box-shadow: inset 0 0 0 3rpx var(--tl-color-muted-dot);
}
</style>
