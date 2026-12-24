<script setup lang="ts">
import { AppResource } from '@/core/generated/app-resources'
import { t } from '@/core/i18n'
import { useTabState } from '@/pages/tab-state'

definePage({ style: { navigationBarTitleText: '设备' } })

const { state } = useTabState(AppResource.device)
</script>

<template>
  <view class="p-4">
    <load-state-view v-if="state" :state="state" />
    <tl-state-view v-else kind="empty" :title="t('device.list.empty')" />
  </view>
</template>
