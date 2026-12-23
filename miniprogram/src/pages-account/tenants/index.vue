<script setup lang="ts">
import { computed } from 'vue'
import { t } from '@/core/i18n'
import { useSession } from '@/core/session'
import TenantCard from '@/features/tenant/components/tenant-card.vue'
import { useEnterTenant, useSetDefaultTenant, useTenants } from '@/features/tenant/queries'
import { loadStateOf } from '@/ui/load-state'

definePage({ style: { navigationBarTitleText: '我的企业' } })

const store = useSession()
const { data: tenants, error, refetch } = useTenants()
const { mutate: enter } = useEnterTenant()
const { mutate: setDefault } = useSetDefaultTenant()

const isCurrent = (id: string) => id === store.session?.tenantId
/** 当前企业放在最前面，其余保持服务端的顺序 */
const sorted = computed(() => [...tenants.value ?? []].sort((a, b) => Number(isCurrent(b.id)) - Number(isCurrent(a.id))))
const state = computed(() => loadStateOf({ data: tenants.value, error: error.value, retry: refetch }))
const joinOther = () => { uni.navigateTo({ url: '/pages-account/join-tenant/index' }) }
</script>

<template>
  <view class="flex flex-col gap-3 p-4">
    <tl-state-view v-if="state" :kind="state.kind" :title="state.title" :message="state.message" :action="state.action" @action="state.run?.()" />
    <tl-state-view v-else-if="!sorted.length" kind="empty" :title="t('tenant.none.title')" :message="t('tenant.none.message')" />
    <tenant-card
      v-for="tenant in sorted"
      v-else
      :key="tenant.id"
      :tenant="tenant"
      :current="isCurrent(tenant.id)"
      @enter="enter(tenant.id)"
      @set-default="setDefault(tenant.id)"
    />
    <view class="mt-3">
      <tl-button :text="t('tenant.list.joinOther')" variant="secondary" @press="joinOther" />
    </view>
  </view>
</template>
