<script setup lang="ts">
import type { JoinableTenant } from '@/features/tenant/service'
import { ref } from 'vue'
import { useDebounced } from '@/core/debounced'
import { t } from '@/core/i18n'
import TenantMark from '@/features/tenant/components/tenant-mark.vue'
import { useJoinableTenants, useJoinTenant } from '@/features/tenant/queries'
import { usePageTitle } from '@/navigation'
import { confirm } from '@/ui/feedback'
import { useLoadState } from '@/ui/load-state'

usePageTitle(() => t('tenant.join.title'))

const input = ref('')
const keyword = useDebounced(input)

const tenantsQuery = useJoinableTenants(keyword)
const tenants = tenantsQuery.data
const state = useLoadState(tenantsQuery)
const { mutate: join } = useJoinTenant()

async function choose({ id, name }: JoinableTenant) {
  if (await confirm(t('tenant.join.confirm', name), { action: t('tenant.join.action') })) join(id)
}
</script>

<template>
  <screen-scaffold gap="l">
    <tl-text-field v-model="input" :placeholder="t('tenant.join.search')" />
    <load-state-view v-if="state" :state="state" />
    <tl-state-view v-else-if="!tenants?.length" kind="empty" :title="t('tenant.join.empty')" />
    <view v-else class="flex flex-col gap-3">
      <tl-card v-for="tenant in tenants" :key="tenant.id">
        <view class="flex items-center gap-3 p-4" hover-class="bg-inset" role="button" @click="choose(tenant)">
          <tenant-mark :name="tenant.name" />
          <view class="min-w-0 flex-1">
            <view class="text-headline font-medium text-primary break-word">{{ tenant.name }}</view>
            <view v-if="tenant.describe" class="mt-1 text-subhead text-secondary">{{ tenant.describe }}</view>
          </view>
          <view class="i-tl-chevron-right shrink-0 text-tertiary" />
        </view>
      </tl-card>
    </view>
  </screen-scaffold>
</template>
