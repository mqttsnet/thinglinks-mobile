<script setup lang="ts">
import { appConfig } from '@/config'
import { t } from '@/core/i18n'
import { navigate, usePageTitle } from '@/navigation'
import { versionText } from '@/ui/environment-badge/version-text'

usePageTitle(() => t('about.title'))

/** 没有配置地址时不显示 */
const { terms, privacy } = appConfig.agreements
</script>

<template>
  <screen-scaffold>
    <view class="flex flex-col items-center gap-2 py-5 text-center">
      <view aria-hidden="true">
        <tl-logo-mark />
      </view>
      <view class="text-title-l font-semibold text-primary" role="heading">ThingLinks</view>
      <view class="text-subhead text-secondary">{{ versionText() }}</view>
    </view>
    <tl-card>
      <tl-list-row v-if="terms" :title="t('privacy.terms')" navigates @press="navigate('account/agreement', { type: 'terms' })" />
      <tl-list-row v-if="privacy" :title="t('privacy.policy')" navigates @press="navigate('account/agreement', { type: 'privacy' })" />
      <tl-list-row :title="t('about.licenses')" navigates @press="navigate('account/licenses')" />
    </tl-card>
  </screen-scaffold>
</template>
