<script setup lang="ts">
import { computed } from 'vue'
import { AppResource } from '@/core/generated/app-resources'
import { t } from '@/core/i18n'
import SpaceCard from '@/features/space/components/space-card.vue'
import { homeSpaceOf, useHomeSpace } from '@/features/space/home-space'
import { useInvitationEntry } from '@/features/space/invitation-entry'
import { openSpacePage } from '@/features/space/navigation'
import { useSpaces } from '@/features/space/queries'
import { useTabState } from '@/pages/tab-state'
import { loadStateOf } from '@/ui/load-state'

definePage({ style: { navigationBarTitleText: '空间' } })

const { state: accessState, access } = useTabState(AppResource.home, AppResource.space)
const { data: spaces, error, refetch } = useSpaces(() => !accessState.value)
const { scan } = useInvitationEntry()
const homeSpace = useHomeSpace()

const state = computed(() => accessState.value ?? loadStateOf({ data: spaces.value, error: error.value, retry: refetch }))
/** 没有首页权限时，不提首页正在显示哪个 */
const onHome = computed(() => access.value?.has(AppResource.home) ? homeSpaceOf(spaces.value ?? [], homeSpace.saved)?.id : undefined)
</script>

<template>
  <view class="flex flex-col gap-3 p-4">
    <tl-state-view v-if="state" :kind="state.kind" :title="state.title" :message="state.message" :action="state.action" @action="state.run?.()" />
    <template v-else>
      <view class="flex items-center justify-between px-1">
        <text class="text-sm text-secondary">{{ t('space.list.count', spaces?.length ?? 0) }}</text>
        <tl-icon-button icon="i-tl-scan" :label="t('scan.title')" @press="scan" />
      </view>
      <tl-state-view v-if="!spaces?.length" kind="empty" :title="t('home.space.empty')" />
      <space-card v-for="space in spaces" :key="space.id" :space="space" :on-home="space.id === onHome" @press="openSpacePage('detail', { id: space.id })" />
      <view v-if="access?.has(AppResource.spaceAdd)" class="mt-3">
        <tl-button :text="t('space.create.title')" @press="openSpacePage('form')" />
      </view>
    </template>
  </view>
</template>
