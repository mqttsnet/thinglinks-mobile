<script setup lang="ts">
import { t } from '@/core/i18n'

definePage({ style: { navigationBarTitleText: '设备' } })
</script>

<template>
  <view class="p-4">
    <tl-state-view kind="empty" :title="t('device.list.empty')" />
  </view>
</template>
