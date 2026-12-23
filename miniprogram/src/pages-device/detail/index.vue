<script setup lang="ts">
import { t } from '@/core/i18n'

definePage({ style: { navigationBarTitleText: '设备详情' } })
</script>

<template>
  <view class="p-4">
    <tl-state-view kind="empty" :title="t('device.panel.empty')" />
  </view>
</template>
