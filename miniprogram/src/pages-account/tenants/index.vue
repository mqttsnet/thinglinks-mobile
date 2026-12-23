<script setup lang="ts">
import { t } from '@/core/i18n'
import { useSession } from '@/core/session'
import TenantCard from '@/features/tenant/components/tenant-card.vue'
import { useEnterTenant, useSetDefaultTenant, useTenants } from '@/features/tenant/queries'
import { stateKindOf } from '@/ui/load-state'

definePage({ style: { navigationBarTitleText: '我的企业' } })

const store = useSession()
const { data: tenants, isLoading, error, refetch } = useTenants()
const { mutate: enter } = useEnterTenant()
const { mutate: setDefault } = useSetDefaultTenant()
const joinOther = () => { uni.navigateTo({ url: '/pages-account/join-tenant/index' }) }
</script>

<template>
  <view class="flex flex-col gap-3 p-4">
    <tl-state-view v-if="isLoading" kind="loading" />
    <tl-state-view v-else-if="error" :kind="stateKindOf(error)" :message="error.message" :action="t('common.retry')" @action="refetch()" />
    <tl-state-view v-else-if="!tenants?.length" kind="empty" :title="t('tenant.none.title')" :message="t('tenant.none.message')" />
    <tenant-card
      v-for="tenant in tenants"
      v-else
      :key="tenant.id"
      :tenant="tenant"
      :current="tenant.id === store.session?.tenantId"
      @enter="enter(tenant.id)"
      @set-default="setDefault(tenant.id)"
    />
    <tl-button :text="t('tenant.list.joinOther')" variant="secondary" @press="joinOther" />
  </view>
</template>
