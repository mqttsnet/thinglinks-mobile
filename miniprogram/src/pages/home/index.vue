<script setup lang="ts">
import { computed } from 'vue'
import { AppResource } from '@/core/generated/app-resources'
import { t } from '@/core/i18n'
import { useSession } from '@/core/session'
import { useSignOut } from '@/features/auth/sign-out'
import DeviceOverview from '@/features/space/components/device-overview.vue'
import FavoriteDevices from '@/features/space/components/favorite-devices.vue'
import HomeHeader from '@/features/space/components/home-header.vue'
import NoSpace from '@/features/space/components/no-space.vue'
import { useFavorites } from '@/features/space/device-queries'
import { homeMenuOf, homeSpaceOf, useHomeSpace } from '@/features/space/home-space'
import { useInvitationEntry } from '@/features/space/invitation-entry'
import { openSpacePage } from '@/features/space/navigation'
import { whenGranted } from '@/features/space/permission'
import { useSpace, useSpaces } from '@/features/space/queries'
import { spaceRoleOf } from '@/features/space/role'
import NoTenant from '@/features/tenant/components/no-tenant.vue'
import { useEnterFirstTenant } from '@/features/tenant/queries'
import { useTabState } from '@/pages/tab-state'
import { choose } from '@/ui/feedback'
import { loadStateOf } from '@/ui/load-state'

definePage({ type: 'home', style: { navigationBarTitleText: '首页' } })

const store = useSession()
const { state: tabState, access, refresh } = useTabState(AppResource.home, AppResource.space)
const { mutate: enterFirstTenant } = useEnterFirstTenant()
const signOut = useSignOut()
const { scan } = useInvitationEntry()

const homeSpace = useHomeSpace()
const { data: spaces, error: spacesError, refetch: refetchSpaces } = useSpaces(() => !tabState.value)
const current = computed(() => homeSpaceOf(spaces.value ?? [], homeSpace.saved))
const currentId = computed(() => current.value?.id)

// 概览和常用设备各自请求，一个失败不影响另一个
const { data: space, error: spaceError, refetch: refetchSpace } = useSpace(currentId, { onHome: true })
const canUseHome = computed(() => !!access.value?.has(AppResource.home))
const { data: favorites, error: favoritesError, refetch: refetchFavorites } = useFavorites(currentId, { onHome: true, enabled: () => canUseHome.value })

const state = computed(() => tabState.value ?? loadStateOf({ data: spaces.value, error: spacesError.value, retry: refetchSpaces }))
const spaceState = computed(() => loadStateOf({ data: space.value, error: spaceError.value, retry: refetchSpace }))
const favoritesState = computed(() => loadStateOf({ data: favorites.value, error: favoritesError.value, retry: refetchFavorites }))
const bind = computed(() => access.value?.check('bind-device', spaceRoleOf(space.value?.memberType)) ?? 'hidden')
const canCreate = computed(() => !!access.value?.has(AppResource.spaceAdd))

const openAccountPage = (page: 'join-tenant' | 'tenants') => { uni.navigateTo({ url: `/pages-account/${page}/index` }) }

async function openMenu() {
  const item = await choose(homeMenuOf(spaces.value ?? [], currentId.value, !!access.value?.has(AppResource.space)))
  if (item?.type === 'space') homeSpace.show(item.id)
  else if (item?.type === 'switch-tenant') openAccountPage('tenants')
  else if (item) openSpacePage('list')
}

async function openAddMenu() {
  const item = await choose([
    { text: t('scan.title'), run: scan },
    ...(canCreate.value ? [{ text: t('space.create.title'), run: () => openSpacePage('form') }] : []),
    { text: t('space.join.title'), run: () => openSpacePage('join') },
  ])
  item?.run()
}
</script>

<template>
  <view class="p-4">
    <no-tenant v-if="store.session && !store.session.tenantId" @join="openAccountPage('join-tenant')" @scan="scan" @refresh="enterFirstTenant()" @sign-out="signOut" />
    <tl-state-view v-else-if="access?.isEmpty" kind="forbidden" :title="t('access.empty.title')" :message="t('access.empty.message')" :action="t('common.refresh')" @action="refresh()" />
    <tl-state-view v-else-if="state" :kind="state.kind" :title="state.title" :message="state.message" :action="state.action" @action="state.run?.()" />
    <no-space v-else-if="!current" :can-create="canCreate" @create="openSpacePage('form')" @scan="scan" @enter="openSpacePage('join')" />
    <view v-else class="flex flex-col gap-3">
      <home-header :name="current.spaceName" @switch="openMenu" @add="openAddMenu" />
      <tl-card v-if="spaceState">
        <tl-state-view :kind="spaceState.kind" :title="spaceState.title" :message="spaceState.message" :action="spaceState.action" @action="spaceState.run?.()" />
      </tl-card>
      <tl-card v-else-if="space && !space.devices.length" tone="tint">
        <view class="flex flex-col items-center gap-3 px-4 py-6 text-center">
          <view class="i-tl-devices text-2xl text-brand" />
          <view class="text-primary">{{ t('home.device.empty') }}</view>
          <tl-button v-if="bind !== 'hidden'" :text="t('space.bind.title')" @press="whenGranted(bind, () => openSpacePage('bind', { id: current!.id }))" />
        </view>
      </tl-card>
      <device-overview v-else-if="space" :devices="space.devices" />
      <favorite-devices
        v-if="canUseHome && (!space || space.devices.length)"
        :devices="favorites"
        :state="favoritesState"
        @edit="openSpacePage('favorites', { id: current.id })"
        @open="openSpacePage('device', { id: current.id, device: $event })"
      />
    </view>
  </view>
</template>
