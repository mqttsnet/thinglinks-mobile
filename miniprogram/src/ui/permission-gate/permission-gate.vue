<script setup lang="ts">
import type { SystemPermission } from '@/platform/permission'
import { t } from '@/core/i18n'
import { usePermissionGate } from './use-permission-gate'

/** 用到权限的内容放进默认插槽，允许后才显示。没有允许时可以做的其他事放进 extra */
const props = defineProps<{ permission: SystemPermission, title: string, message: string }>()
const { status, resolve } = usePermissionGate(props.permission)
</script>

<template>
  <slot v-if="status === 'granted' || status === 'limited'" />
  <view v-else-if="status">
    <tl-state-view v-if="status === 'unsupported'" kind="forbidden" :title="t('permission.unsupported')" />
    <tl-state-view v-else kind="forbidden" :title="title" :message="message" :action="t(status === 'blocked' ? 'common.settings' : 'permission.allow')" @action="resolve" />
    <slot name="extra" />
  </view>
</template>
