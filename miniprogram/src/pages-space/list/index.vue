<script setup lang="ts">
import { computed } from 'vue'
import { useMenuPages } from '@/app/menu-pages'
import { AppResource } from '@/core/generated/app-resources'
import { t } from '@/core/i18n'
import { useAccessState } from '@/features/access/access-state'
import SpaceCard from '@/features/space/components/space-card.vue'
import { homeSpaceOf, useHomeSpace } from '@/features/space/home-space'
import { useInvitationEntry } from '@/features/space/invitation-entry'
import { useSpaces } from '@/features/space/queries'
import { navigate, usePageTitle } from '@/navigation'
import { useLoadState } from '@/ui/load-state'

const { titleOf } = useMenuPages()
// 从“我的”进来，管理员可能改过名称。首页的菜单里也能进来，那时可能没有这个入口
usePageTitle(() => titleOf('space/list') ?? t('space.list.title'))

const { state: accessState, access } = useAccessState(AppResource.home, AppResource.space)
const spacesQuery = useSpaces(() => !accessState.value)
const spaces = spacesQuery.data
const { scan } = useInvitationEntry()
const homeSpace = useHomeSpace()

const state = useLoadState(accessState, spacesQuery)
/** 没有首页时，不提首页正在显示哪个 */
const onHome = computed(() => access.value?.hasHome ? homeSpaceOf(spaces.value ?? [], homeSpace.saved)?.id : undefined)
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
