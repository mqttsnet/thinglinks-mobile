<script setup lang="ts">
import { computed } from 'vue'
import { AppResource } from '@/core/generated/app-resources'
import { t } from '@/core/i18n'
import SpaceCard from '@/features/space/components/space-card.vue'
import { homeSpaceOf, useHomeSpace } from '@/features/space/home-space'
import { useInvitationEntry } from '@/features/space/invitation-entry'
import { useSpaces } from '@/features/space/queries'
import { navigate } from '@/navigation'
import { useTabState } from '@/pages/tab-state'
import { useLoadState } from '@/ui/load-state'

definePage({ style: { navigationBarTitleText: '空间' } })

const { state: accessState, access } = useTabState(AppResource.home, AppResource.space)
const spacesQuery = useSpaces(() => !accessState.value)
const spaces = spacesQuery.data
const { scan } = useInvitationEntry()
const homeSpace = useHomeSpace()

const state = useLoadState(accessState, spacesQuery)
/** 没有首页权限时，不提首页正在显示哪个 */
const onHome = computed(() => access.value?.has(AppResource.home) ? homeSpaceOf(spaces.value ?? [], homeSpace.saved)?.id : undefined)
</script>

<template>
  <view class="flex flex-col gap-3 p-4">
    <load-state-view v-if="state" :state="state" />
    <template v-else>
      <view class="flex items-center justify-between px-1">
        <text class="text-sm text-secondary">{{ t('space.list.count', spaces?.length ?? 0) }}</text>
        <tl-icon-button icon="i-tl-scan" :label="t('scan.title')" @press="scan" />
      </view>
      <tl-state-view v-if="!spaces?.length" kind="empty" :title="t('home.space.empty')" />
      <space-card v-for="space in spaces" :key="space.id" :space="space" :on-home="space.id === onHome" @press="navigate('space/detail', { id: space.id })" />
      <view v-if="access?.has(AppResource.spaceAdd)" class="mt-3">
        <tl-button :text="t('space.create.title')" @press="navigate('space/form')" />
      </view>
    </template>
  </view>
</template>
