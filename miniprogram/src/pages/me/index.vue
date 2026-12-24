<script setup lang="ts">
import type { Language } from '@/core/language'
import { computed } from 'vue'
import { useMenuPages } from '@/app/menu-pages'
import { AppResource } from '@/core/generated/app-resources'
import { t } from '@/core/i18n'
import { useSession } from '@/core/session'
import { useSignOut } from '@/features/auth/sign-out'
import { useSpaces } from '@/features/space/queries'
import TenantMark from '@/features/tenant/components/tenant-mark.vue'
import { useTenants } from '@/features/tenant/queries'
import { maskMobile, useMe } from '@/features/user/queries'
import { navigate } from '@/navigation'
import TabScaffold from '@/pages/components/tab-scaffold.vue'
import { useTabPage } from '@/pages/tab-page'
import { useLanguage } from '@/platform/language'
import { loadStateOf } from '@/ui/load-state'

const SYSTEM = 'system'

const store = useSession()
// “我的”不受资源权限限制，只有没登录时不显示内容
const { state: tabState, access, refresh } = useTabPage('me')
const meQuery = useMe()
const me = meQuery.data
const { data: tenants } = useTenants()
const signOut = useSignOut()
const menus = useMenuPages()

const state = computed(() => store.session ? loadStateOf(meQuery) : tabState.value)

const name = computed(() => me.value?.nickName || t('auth.mobile.label'))
/** 名称还没取到时不显示，不能误报成没有企业 */
const tenantName = computed(() => store.session?.tenantId
  ? tenants.value?.find(({ id }) => id === store.session?.tenantId)?.name ?? ''
  : t('tenant.none.title'))

const { data: spaces } = useSpaces(() => !!access.value?.has(AppResource.space))
const numbers = computed(() => access.value?.has(AppResource.space) && spaces.value && [
  { key: 'spaces', value: spaces.value.length, text: t('me.spaces') },
  { key: 'devices', value: spaces.value.reduce((total, { deviceCount }) => total + deviceCount, 0), text: t('me.devices') },
])

const setting = useLanguage()
/** 语言的名称用它自己的文字，切错了也认得出来 */
const languages = computed(() => [{ value: SYSTEM, text: t('me.language.system') }, { value: 'zh-CN', text: '简体中文' }, { value: 'en-US', text: 'English' }])
const chooseLanguage = (value: string) => setting.choose(value === SYSTEM ? undefined : value as Language)
</script>

<template>
  <tab-scaffold page="me">
    <view class="flex flex-col gap-3">
      <load-state-view v-if="state" :state="state" />
      <tl-card v-else tone="hero">
        <view class="flex flex-col gap-4 p-4">
          <view class="flex items-center gap-3">
            <tl-avatar :name="name" size="l" />
            <view class="min-w-0 flex-1">
              <view class="text-title-m font-semibold break-word">{{ name }}</view>
              <view v-if="me?.mobile" class="mt-1 text-subhead">{{ maskMobile(me.mobile) }}</view>
            </view>
          </view>
          <view class="flex items-center gap-3 p-3 bg-inset radius-m" hover-class="opacity-80" role="button" @click="navigate('account/tenants')">
            <tenant-mark :name="tenantName" />
            <view class="min-w-0 flex-1">
              <view class="text-subhead">{{ t('me.tenant') }}</view>
              <view class="font-medium break-word">{{ tenantName }}</view>
            </view>
            <tl-tag :text="t('tenant.switch')" tone="brand" />
          </view>
        </view>
      </tl-card>

      <!-- 企业没有给他开通功能时，在这里说明 -->
      <tl-card v-if="access?.isEmpty" tone="warn">
        <view class="flex items-center gap-3 p-4" role="button" @click="refresh()">
          <view class="i-tl-lock shrink-0 text-title-l text-warn" />
          <view class="min-w-0 flex-1">
            <view class="font-medium text-primary">{{ t('access.empty.title') }}</view>
            <view class="mt-1 text-subhead text-secondary">{{ t('access.empty.message') }}</view>
          </view>
          <text class="shrink-0 text-subhead text-brand">{{ t('common.refresh') }}</text>
        </view>
      </tl-card>

      <tl-card v-if="numbers">
        <view class="flex py-4">
          <view v-for="number in numbers" :key="number.key" class="flex-1 text-center">
            <view class="text-number font-bold leading-number text-primary tabular-nums">{{ number.value }}</view>
            <view class="text-subhead text-secondary">{{ number.text }}</view>
          </view>
        </view>
      </tl-card>

      <tl-card v-if="menus.entries.length">
        <tl-list-row v-for="entry in menus.entries" :key="entry.page" :title="entry.text" :icon="entry.icon" navigates @press="navigate(entry.page)" />
      </tl-card>

      <tl-card>
        <choice-row :title="t('me.language')" icon="i-tl-globe" :options="languages" :model-value="setting.chosen ?? SYSTEM" @update:model-value="chooseLanguage" />
        <tl-list-row :title="t('about.title')" icon="i-tl-info" navigates @press="navigate('account/about')" />
      </tl-card>

      <view v-if="store.session" class="mt-3">
        <tl-button :text="t('auth.signOut')" variant="danger" @press="signOut" />
      </view>
      <environment-badge />
    </view>
  </tab-scaffold>
</template>
