<script setup lang="ts">
import { computed } from 'vue'
import { AppResource } from '@/core/generated/app-resources'
import { t } from '@/core/i18n'
import { useSession } from '@/core/session'
import { useSignOut } from '@/features/auth/sign-out'
import { openSpacePage } from '@/features/space/navigation'
import { useSpaces } from '@/features/space/queries'
import TenantMark from '@/features/tenant/components/tenant-mark.vue'
import { useTenants } from '@/features/tenant/queries'
import { maskMobile, useMe } from '@/features/user/queries'
import { useTabState } from '@/pages/tab-state'
import { loadStateOf } from '@/ui/load-state'

definePage({ style: { navigationBarTitleText: '我的' } })

const store = useSession()
// “我的”不受资源权限限制，只有没登录时不显示内容
const { state: tabState, access, refresh } = useTabState()
const { data: me, error, refetch } = useMe()
const { data: tenants } = useTenants()
const signOut = useSignOut()

const state = computed(() => store.session ? loadStateOf({ data: me.value, error: error.value, retry: refetch }) : tabState.value)

const name = computed(() => me.value?.nickName || t('auth.mobile.label'))
/** 名称还没取到时不显示，不能误报成没有企业 */
const tenantName = computed(() => store.session?.tenantId
  ? tenants.value?.find(({ id }) => id === store.session?.tenantId)?.name ?? ''
  : t('tenant.none.title'))
const openTenants = () => { uni.navigateTo({ url: '/pages-account/tenants/index' }) }

const { data: spaces } = useSpaces(() => !!access.value?.has(AppResource.space))
const numbers = computed(() => spaces.value && [
  { key: 'spaces', value: spaces.value.length, text: t('me.spaces') },
  { key: 'devices', value: spaces.value.reduce((total, { deviceCount }) => total + deviceCount, 0), text: t('me.devices') },
])
</script>

<template>
  <view class="flex flex-col gap-3 p-4">
    <tl-state-view v-if="state" :kind="state.kind" :title="state.title" :message="state.message" :action="state.action" @action="state.run?.()" />
    <tl-card v-else tone="hero">
      <view class="flex flex-col gap-4 p-4">
        <view class="flex items-center gap-3">
          <tl-avatar :name="name" size="l" />
          <view class="min-w-0 flex-1">
            <view class="me__name font-semibold">{{ name }}</view>
            <view v-if="me?.mobile" class="mt-1 text-sm">{{ maskMobile(me.mobile) }}</view>
          </view>
        </view>
        <view class="me__tenant flex items-center gap-3 bg-inset p-3" hover-class="opacity-80" role="button" @click="openTenants">
          <tenant-mark :name="tenantName" />
          <view class="min-w-0 flex-1">
            <view class="text-sm">{{ t('me.tenant') }}</view>
            <view class="me__tenant-name font-medium">{{ tenantName }}</view>
          </view>
          <tl-tag :text="t('tenant.switch')" tone="brand" />
        </view>
      </view>
    </tl-card>

    <!-- 企业没有给他开通功能时，在这里说明 -->
    <tl-card v-if="access?.isEmpty" tone="warn">
      <view class="flex items-center gap-3 p-4" role="button" @click="refresh()">
        <view class="i-tl-lock shrink-0 text-xl text-warn" />
        <view class="min-w-0 flex-1">
          <view class="font-medium text-primary">{{ t('access.empty.title') }}</view>
          <view class="mt-1 text-sm text-secondary">{{ t('access.empty.message') }}</view>
        </view>
        <text class="shrink-0 text-sm text-brand">{{ t('common.refresh') }}</text>
      </view>
    </tl-card>

    <template v-if="access?.has(AppResource.space)">
      <tl-card v-if="numbers">
        <view class="flex py-4">
          <view v-for="number in numbers" :key="number.key" class="flex-1 text-center">
            <view class="me__number font-bold text-primary">{{ number.value }}</view>
            <view class="text-sm text-secondary">{{ number.text }}</view>
          </view>
        </view>
      </tl-card>
      <tl-card>
        <tl-list-row :title="t('space.list.title')" navigates @press="openSpacePage('list')">
          <template #leading>
            <view class="i-tl-layers text-2xl text-brand" />
          </template>
        </tl-list-row>
      </tl-card>
    </template>

    <view v-if="store.session" class="mt-3">
      <tl-button :text="t('auth.signOut')" variant="danger" @press="signOut" />
    </view>
    <environment-badge />
  </view>
</template>

<style>
.me__name {
  font-size: 38rpx;
}

.me__name,
.me__tenant-name {
  word-break: break-word;
}

.me__tenant {
  border-radius: var(--tl-radius-m);
}

.me__number {
  font-size: 44rpx;
  font-variant-numeric: tabular-nums;
  line-height: 1.3;
}
</style>
