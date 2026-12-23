<script setup lang="ts">
import { computed } from 'vue'
import { AppResource } from '@/core/generated/app-resources'
import { t } from '@/core/i18n'
import { useSession } from '@/core/session'
import { useSignOut } from '@/features/auth/sign-out'
import { useTenants } from '@/features/tenant/queries'
import { maskMobile, useMe } from '@/features/user/queries'
import { useTabState } from '@/pages/tab-state'
import { stateKindOf } from '@/ui/load-state'

definePage({ style: { navigationBarTitleText: '我的' } })

const store = useSession()
const { state } = useTabState(AppResource.mine)
const { data: me, isLoading, error, refetch } = useMe()
const { data: tenants } = useTenants()
const signOut = useSignOut()

const tenantName = computed(() => store.session?.tenantId
  ? tenants.value?.find(({ id }) => id === store.session?.tenantId)?.name
  : t('tenant.none.title'))
const openTenants = () => { uni.navigateTo({ url: '/pages-account/tenants/index' }) }
</script>

<template>
  <view class="flex flex-col gap-4 p-4">
    <!-- 没有企业时也能看个人资料 -->
    <tl-state-view v-if="state && (!store.session || store.session.tenantId)" :kind="state.kind" :title="state.title" :message="state.message" :action="state.action" @action="state.run?.()" />
    <tl-state-view v-else-if="isLoading" kind="loading" />
    <tl-state-view v-else-if="error" :kind="stateKindOf(error)" :message="error.message" :action="t('common.retry')" @action="refetch()" />
    <tl-card v-else-if="me">
      <tl-list-row :title="me.nickName || t('auth.mobile.label')" :detail="me.mobile ? maskMobile(me.mobile) : undefined">
        <template #leading>
          <view class="i-tl-user text-2xl text-brand" />
        </template>
      </tl-list-row>
    </tl-card>
    <account-actions v-if="store.session" :tenant="tenantName" @tenants="openTenants" @sign-out="signOut" />
  </view>
</template>
