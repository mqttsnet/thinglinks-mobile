<script setup lang="ts">
import { appConfig } from '@/config'
import { isEnvironmentVisible } from '@/core/environment'
import { t } from '@/core/i18n'

/** 标出开发版和测试版，避免当成正式版。正式环境不显示 */
const { environment, version } = appConfig
const text = isEnvironmentVisible(environment) ? t(environment === 'dev' ? 'environment.dev' : 'environment.test', version) : ''
</script>

<template>
  <view v-if="text" class="py-3 text-center text-sm text-tertiary">{{ text }}</view>
</template>
