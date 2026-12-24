<script setup lang="ts">
import { AppResource } from '@/core/generated/app-resources'
import { t } from '@/core/i18n'
import TabScaffold from '@/pages/components/tab-scaffold.vue'
import { useTabPage } from '@/pages/tab-page'

const { state } = useTabPage('alarms', AppResource.alarm)
</script>

<template>
  <tab-scaffold page="alarms">
    <load-state-view v-if="state" :state="state" />
    <tl-state-view v-else kind="empty" :title="t('alarm.list.empty')" />
  </tab-scaffold>
</template>
