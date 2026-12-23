<script setup lang="ts">
import { t } from '@/core/i18n'

definePage({ style: { navigationBarTitleText: '告警' } })
</script>

<template>
  <view class="p-4">
    <tl-state-view kind="empty" :title="t('alarm.list.empty')" />
  </view>
</template>
