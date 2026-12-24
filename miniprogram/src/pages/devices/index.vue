<script setup lang="ts">
import { AppResource } from '@/core/generated/app-resources'
import { t } from '@/core/i18n'
import TabScaffold from '@/pages/components/tab-scaffold.vue'
import { useTabPage } from '@/pages/tab-page'

const { state } = useTabPage('devices', AppResource.device)
</script>

<template>
  <tab-scaffold page="devices">
    <load-state-view v-if="state" :state="state" />
    <tl-state-view v-else kind="empty" :title="t('device.list.empty')" />
  </tab-scaffold>
</template>
