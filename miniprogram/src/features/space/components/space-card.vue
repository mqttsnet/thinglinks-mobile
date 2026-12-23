<script setup lang="ts">
import type { SpaceSummary } from '../service'
import { computed } from 'vue'
import { t } from '@/core/i18n'
import { roleToneOf, spaceRoleOf } from '../role'
import SpaceThumb from './space-thumb.vue'

/** onHome：首页正在显示这个空间 */
const props = defineProps<{ space: SpaceSummary, onHome?: boolean }>()
const emit = defineEmits<{ press: [] }>()

const role = computed(() => spaceRoleOf(props.space.memberType))
</script>

<template>
  <tl-card>
    <view class="flex items-center gap-3 p-3" hover-class="bg-inset" role="button" @click="emit('press')">
      <space-thumb />
      <view class="min-w-0 flex-1">
        <view class="flex items-center gap-1 text-primary">
          <text class="space-card__name font-medium">{{ space.spaceName }}</text>
          <view v-if="onHome" class="i-tl-home shrink-0 text-brand" role="img" :aria-label="t('space.list.onHome')" />
        </view>
        <view class="mt-1 text-sm text-secondary">{{ t('space.list.detail', space.deviceCount, space.memberCount) }}</view>
        <view class="mt-2 flex">
          <tl-tag :text="t(`space.role.${role}`)" :tone="roleToneOf(role)" />
        </view>
      </view>
      <view class="i-tl-chevron-right shrink-0 text-tertiary" />
    </view>
  </tl-card>
</template>

<style>
.space-card__name {
  font-size: 34rpx;
  word-break: break-word;
}
</style>
