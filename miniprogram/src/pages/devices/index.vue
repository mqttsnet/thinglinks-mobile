<script setup lang="ts">
import { AppResource } from '@/core/generated/app-resources'
import { t } from '@/core/i18n'
import { useTabState } from '@/pages/tab-state'

definePage({ style: { navigationBarTitleText: '设备' } })

const { state } = useTabState(AppResource.device)
</script>

<template>
  <view class="p-4">
    <tl-state-view v-if="state" :kind="state.kind" :title="state.title" :message="state.message" :action="state.action" @action="state.run?.()" />
    <tl-state-view v-else kind="empty" :title="t('device.list.empty')" />
  </view>
</template>
