<script setup lang="ts">
import type { JoinableTenant } from '@/features/tenant/service'
import { onUnmounted, ref, watch } from 'vue'
import { t } from '@/core/i18n'
import { useJoinableTenants, useJoinTenant } from '@/features/tenant/queries'
import { confirm } from '@/ui/feedback'
import { stateKindOf } from '@/ui/load-state'

definePage({ style: { navigationBarTitleText: '选择企业' } })

const input = ref('')
const keyword = ref('')
let timer: ReturnType<typeof setTimeout> | undefined
// 停止输入后再搜索
watch(input, (value) => {
  clearTimeout(timer)
  timer = setTimeout(() => { keyword.value = value.trim() }, 300)
})
onUnmounted(() => clearTimeout(timer))

const { data: tenants, isLoading, error, refetch } = useJoinableTenants(keyword)
const { mutate: join } = useJoinTenant()

async function choose({ id, name }: JoinableTenant) {
  if (await confirm(t('tenant.join.confirm', name), t('tenant.join.action'))) join(id)
}
</script>

<template>
  <view class="flex flex-col gap-4 p-4">
    <tl-text-field v-model="input" :placeholder="t('tenant.join.search')" />
    <tl-state-view v-if="isLoading" kind="loading" />
    <tl-state-view v-else-if="error" :kind="stateKindOf(error)" :message="error.message" :action="t('common.retry')" @action="refetch()" />
    <tl-state-view v-else-if="!tenants?.length" kind="empty" :title="t('tenant.join.empty')" />
    <tl-card v-else>
      <tl-list-row v-for="tenant in tenants" :key="tenant.id" :title="tenant.name" :detail="tenant.describe || undefined" navigates @press="choose(tenant)">
        <template #leading>
          <view class="i-tl-building text-2xl text-brand" />
        </template>
      </tl-list-row>
    </tl-card>
  </view>
</template>
