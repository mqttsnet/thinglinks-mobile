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
import { guarded } from '@/features/space/permission'
import { useSpace, useSpaces } from '@/features/space/queries'
import { spaceRoleOf } from '@/features/space/role'
import NoTenant from '@/features/tenant/components/no-tenant.vue'
import { useEnterFirstTenant } from '@/features/tenant/queries'
import { navigate } from '@/navigation'
import { useTabState } from '@/pages/tab-state'
import { choose } from '@/ui/feedback'
import { useLoadState } from '@/ui/load-state'

definePage({ type: 'home', style: { navigationBarTitleText: '首页' } })

const store = useSession()
const { state: tabState, access, refresh } = useTabState(AppResource.home, AppResource.space)
const { mutate: enterFirstTenant } = useEnterFirstTenant()
const signOut = useSignOut()
const { scan } = useInvitationEntry()

const homeSpace = useHomeSpace()
const spacesQuery = useSpaces(() => !tabState.value)
const spaces = spacesQuery.data
const current = computed(() => homeSpaceOf(spaces.value ?? [], homeSpace.saved))
const currentId = computed(() => current.value?.id)

// 概览和常用设备各自请求，一个失败不影响另一个
const spaceQuery = useSpace(currentId, { background: true })
const space = spaceQuery.data
const canUseHome = computed(() => !!access.value?.has(AppResource.home))
const favoritesQuery = useFavorites(currentId, { background: true, enabled: () => canUseHome.value })
const favorites = favoritesQuery.data

const state = useLoadState(tabState, spacesQuery)
const spaceState = useLoadState(spaceQuery)
const favoritesState = useLoadState(favoritesQuery)
const bind = computed(() => guarded(access.value?.check('bind-device', spaceRoleOf(space.value?.memberType)) ?? 'hidden', () => navigate('space/bind', { id: currentId.value! })))
const canCreate = computed(() => !!access.value?.has(AppResource.spaceAdd))

async function openMenu() {
  const item = await choose(homeMenuOf(spaces.value ?? [], currentId.value, !!access.value?.has(AppResource.space)))
  if (item?.type === 'space') homeSpace.show(item.id)
  else if (item) navigate(item.type === 'switch-tenant' ? 'account/tenants' : 'space/list')
}

async function openAddMenu() {
  const item = await choose([
    { text: t('scan.title'), run: scan },
    ...(canCreate.value ? [{ text: t('space.create.title'), run: () => navigate('space/form') }] : []),
    { text: t('space.join.title'), run: () => navigate('space/join') },
  ])
  item?.run()
}
</script>

<template>
  <view class="p-4">
    <no-tenant v-if="store.session && !store.session.tenantId" @join="navigate('account/join-tenant')" @scan="scan" @refresh="enterFirstTenant()" @sign-out="signOut" />
    <tl-state-view v-else-if="access?.isEmpty" kind="forbidden" :title="t('access.empty.title')" :message="t('access.empty.message')" :action="t('common.refresh')" @action="refresh()" />
    <load-state-view v-else-if="state" :state="state" />
    <no-space v-else-if="!current" :can-create="canCreate" @create="navigate('space/form')" @scan="scan" @enter="navigate('space/join')" />
    <view v-else class="flex flex-col gap-3">
      <home-header :name="current.spaceName" @switch="openMenu" @add="openAddMenu" />
      <tl-card v-if="spaceState">
        <load-state-view :state="spaceState" />
      </tl-card>
      <empty-card v-else-if="space && !space.devices.length" icon="i-tl-devices" :text="t('home.device.empty')">
        <tl-button v-if="bind.visible" :text="t('space.bind.title')" @press="bind.press" />
      </empty-card>
      <device-overview v-else-if="space" :devices="space.devices" />
      <favorite-devices
        v-if="canUseHome && (!space || space.devices.length)"
        :devices="favorites"
        :state="favoritesState"
        @edit="navigate('space/favorites', { id: current.id })"
        @open="navigate('space/device', { id: current.id, device: $event })"
      />
    </view>
  </view>
</template>
