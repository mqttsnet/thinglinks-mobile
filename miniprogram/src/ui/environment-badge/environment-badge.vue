<script setup lang="ts">
import { appConfig } from '@/config'
import { isEnvironmentVisible } from '@/core/environment'
import { t } from '@/core/i18n'

/** 标出开发版和测试版，避免当成正式版。正式环境不显示 */
const { environment, version } = appConfig
</script>

<template>
  <view v-if="isEnvironmentVisible(environment)" class="py-3 text-center text-sm text-tertiary">{{ t(environment === 'dev' ? 'environment.dev' : 'environment.test', version) }}</view>
</template>
