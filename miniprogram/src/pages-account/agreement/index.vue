<script setup lang="ts">
import { onLoad } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { appConfig } from '@/config'
import { t } from '@/core/i18n'

definePage({ style: { navigationBarTitleText: '协议' } })

const url = ref('')
onLoad((query) => {
  const isTerms = query?.type === 'terms'
  url.value = appConfig.agreements[isTerms ? 'terms' : 'privacy']
  uni.setNavigationBarTitle({ title: t(isTerms ? 'privacy.terms' : 'privacy.policy') })
})
</script>

<template>
  <web-view v-if="url" :src="url" />
</template>
