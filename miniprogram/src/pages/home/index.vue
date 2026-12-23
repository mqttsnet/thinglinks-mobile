<script setup lang="ts">
import { AppResource } from '@/core/generated/app-resources'
import { t } from '@/core/i18n'
import { useSession } from '@/core/session'
import { useSignOut } from '@/features/auth/sign-out'
import { useSpaces } from '@/features/space/queries'
import NoTenant from '@/features/tenant/components/no-tenant.vue'
import { useEnterFirstTenant } from '@/features/tenant/queries'
import { useTabState } from '@/pages/tab-state'
import { stateKindOf } from '@/ui/load-state'

definePage({ type: 'home', style: { navigationBarTitleText: '首页' } })

const store = useSession()
const { state, access, refresh } = useTabState(AppResource.home, AppResource.space)
const { data: spaces, isLoading, error, refetch } = useSpaces(() => !state.value)
const { mutate: enterFirstTenant, isPending: refreshing } = useEnterFirstTenant()
const signOut = useSignOut()

const open = (url: string) => { uni.navigateTo({ url }) }
</script>

<template>
  <view class="p-4">
    <no-tenant
      v-if="store.session && !store.session.tenantId"
      :refreshing="refreshing"
      @join="open('/pages-account/join-tenant/index')"
      @refresh="enterFirstTenant()"
      @sign-out="signOut"
    />
    <tl-state-view v-else-if="access?.isEmpty" kind="forbidden" :title="t('access.empty.title')" :message="t('access.empty.message')" :action="t('common.refresh')" @action="refresh()" />
    <tl-state-view v-else-if="state" :kind="state.kind" :title="state.title" :message="state.message" :action="state.action" @action="state.run?.()" />
    <tl-state-view v-else-if="isLoading" kind="loading" />
    <tl-state-view v-else-if="error" :kind="stateKindOf(error)" :message="error.message" :action="t('common.retry')" @action="refetch()" />
    <view v-else class="flex flex-col gap-4">
      <tl-state-view v-if="!spaces?.length" kind="empty" :title="t('home.space.empty')" />
      <tl-card v-else>
        <tl-list-row
          v-for="space in spaces"
          :key="space.id"
          :title="space.spaceName"
          :detail="t('home.space.detail', space.deviceCount, space.memberCount)"
          navigates
          @press="open(`/pages-space/detail/index?id=${space.id}`)"
        />
      </tl-card>
      <tl-card>
        <tl-list-row v-if="access?.has(AppResource.spaceAdd)" :title="t('space.create.title')" navigates @press="open('/pages-space/form/index')">
          <template #leading>
            <view class="i-tl-plus text-xl text-brand" />
          </template>
        </tl-list-row>
        <tl-list-row :title="t('space.join.title')" navigates @press="open('/pages-space/join/index')">
          <template #leading>
            <view class="i-tl-user-plus text-xl text-brand" />
          </template>
        </tl-list-row>
      </tl-card>
    </view>
  </view>
</template>
