<script setup lang="ts">
import { appConfig } from '@/config'
import { isEnvironmentVisible } from '@/core/environment'
import { versionText } from './version-text'

/** 标出开发版和测试版，避免当成正式版。正式环境不显示 */
const { environment } = appConfig
</script>

<template>
  <view v-if="isEnvironmentVisible(environment)" class="py-3 text-center text-subhead text-tertiary">{{ versionText() }}</view>
</template>
