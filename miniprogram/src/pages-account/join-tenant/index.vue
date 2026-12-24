<script setup lang="ts">
import type { JoinableTenant } from '@/features/tenant/service'
import { ref } from 'vue'
import { useDebounced } from '@/core/debounced'
import { t } from '@/core/i18n'
import TenantMark from '@/features/tenant/components/tenant-mark.vue'
import { useJoinableTenants, useJoinTenant } from '@/features/tenant/queries'
import { confirm } from '@/ui/feedback'
import { stateKindOf } from '@/ui/load-state'

definePage({ style: { navigationBarTitleText: '选择企业' } })

const input = ref('')
const keyword = useDebounced(input)

const { data: tenants, isLoading, error, refetch } = useJoinableTenants(keyword)
const { mutate: join } = useJoinTenant()

async function choose({ id, name }: JoinableTenant) {
  if (await confirm(t('tenant.join.confirm', name), { action: t('tenant.join.action') })) join(id)
}
</script>

<template>
  <view class="flex flex-col gap-4 p-4">
    <tl-text-field v-model="input" :placeholder="t('tenant.join.search')" />
    <tl-state-view v-if="isLoading" kind="loading" />
    <tl-state-view v-else-if="error" :kind="stateKindOf(error)" :message="error.message" :action="t('common.retry')" @action="refetch()" />
    <tl-state-view v-else-if="!tenants?.length" kind="empty" :title="t('tenant.join.empty')" />
    <view v-else class="flex flex-col gap-3">
      <tl-card v-for="tenant in tenants" :key="tenant.id">
        <view class="flex items-center gap-3 p-4" hover-class="bg-inset" role="button" @click="choose(tenant)">
          <tenant-mark :name="tenant.name" />
          <view class="min-w-0 flex-1">
            <view class="join-tenant__name font-medium text-primary">{{ tenant.name }}</view>
            <view v-if="tenant.describe" class="mt-1 text-sm text-secondary">{{ tenant.describe }}</view>
          </view>
          <view class="i-tl-chevron-right shrink-0 text-tertiary" />
        </view>
      </tl-card>
    </view>
  </view>
</template>

<style>
.join-tenant__name {
  font-size: 34rpx;
  word-break: break-word;
}
</style>
