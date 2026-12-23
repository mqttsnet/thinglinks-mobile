<script setup lang="ts">
import type { SpaceRole } from '../role'
import type { SpaceDetail } from '../service'
import { computed } from 'vue'
import { t } from '@/core/i18n'
import { statusCountsOf } from '../devices'
import SpaceThumb from './space-thumb.vue'

/** onHome 不传表示没有首页，不显示和首页有关的内容 */
const props = defineProps<{ space: SpaceDetail, role: SpaceRole, onHome?: 'yes' | 'no', menu?: boolean }>()
const emit = defineEmits<{ show: [], menu: [] }>()

const numbers = computed(() => {
  const { online, total } = statusCountsOf(props.space.devices)
  return [
    { key: 'online', value: `${online}/${total}`, text: t('space.detail.online') },
    { key: 'rooms', value: `${props.space.rooms.length}`, text: t('space.detail.rooms') },
    { key: 'members', value: `${props.space.members.length}`, text: t('space.detail.members') },
  ]
})
</script>

<template>
  <tl-card tone="hero">
    <view class="flex flex-col gap-4 p-4">
      <view class="flex items-start gap-3">
        <space-thumb />
        <view class="min-w-0 flex-1">
          <view class="space-hero__name font-semibold">{{ space.spaceName }}</view>
          <view class="mt-1 text-sm">{{ t('space.detail.role', t(`space.role.${role}`)) }}</view>
          <view v-if="space.fullName" class="mt-1 text-sm">{{ space.fullName }}</view>
          <view v-if="space.remark" class="mt-1 text-sm">{{ space.remark }}</view>
        </view>
        <view v-if="menu" class="space-hero__menu">
          <tl-icon-button icon="i-tl-more" :label="t('common.more')" @press="emit('menu')" />
        </view>
      </view>
      <view class="flex gap-2">
        <view v-for="number in numbers" :key="number.key" class="min-w-0 flex-1">
          <view class="space-hero__number font-bold">{{ number.value }}</view>
          <view class="text-sm">{{ number.text }}</view>
        </view>
      </view>
      <view v-if="onHome === 'yes'" class="flex items-center gap-1 text-sm">
        <view class="i-tl-home shrink-0" />
        <text>{{ t('space.list.onHome') }}</text>
      </view>
      <tl-button v-else-if="onHome === 'no'" :text="t('space.detail.showOnHome')" variant="secondary" @press="emit('show')" />
    </view>
  </tl-card>
</template>

<style>
.space-hero__name {
  font-size: 36rpx;
  word-break: break-word;
}

.space-hero__number {
  font-size: 44rpx;
  font-variant-numeric: tabular-nums;
  line-height: 1.3;
}

/* 图标和卡片边缘对齐，按钮的热区比图标大一圈 */
.space-hero__menu {
  margin: -20rpx -20rpx 0 0;
}
</style>
