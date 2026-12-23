<script setup lang="ts">
import { t } from '@/core/i18n'
import { useSession } from '@/core/session'
import { useSpaces } from '@/features/space/queries'
import { stateKindOf } from '@/ui/load-state'

definePage({ type: 'home', style: { navigationBarTitleText: '首页' } })

const store = useSession()
const { data: spaces, isLoading, error, refetch } = useSpaces()
</script>

<template>
  <view class="p-4">
    <tl-state-view v-if="!store.session" kind="signed-out" :message="t('home.signedOut.message')" />
    <tl-state-view v-else-if="!store.session.tenantId" kind="empty" :title="t('home.noTenant.title')" :message="t('home.noTenant.message')" />
    <tl-state-view v-else-if="isLoading" kind="loading" />
    <tl-state-view v-else-if="error" :kind="stateKindOf(error)" :message="error.message" :action="t('common.retry')" @action="refetch()" />
    <tl-state-view v-else-if="!spaces?.length" kind="empty" :title="t('home.space.empty')" />
    <tl-card v-else>
      <tl-list-row v-for="space in spaces" :key="space.id" :title="space.spaceName" :detail="t('home.space.detail', space.deviceCount, space.memberCount)" />
    </tl-card>
  </view>
</template>
