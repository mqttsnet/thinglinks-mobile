<script setup lang="ts">
import { computed } from 'vue'
import { appConfig } from '@/config'
import { t } from '@/core/i18n'
import { usePageParams, usePageTitle } from '@/navigation'

definePage({ style: { navigationBarTitleText: '协议' } })

const params = usePageParams<'account/agreement'>()
const type = computed(() => params.value?.type)
const url = computed(() => type.value && appConfig.agreements[type.value])
usePageTitle(() => type.value && t(type.value === 'terms' ? 'privacy.terms' : 'privacy.policy'))
</script>

<template>
  <web-view v-if="url" :src="url" />
</template>
