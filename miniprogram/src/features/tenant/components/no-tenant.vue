<script setup lang="ts">
import { t } from '@/core/i18n'

const emit = defineEmits<{ join: [], scan: [], refresh: [], signOut: [] }>()

const options = [
  { key: 'join', icon: 'i-tl-building', title: t('tenant.join.title'), detail: t('tenant.none.join.detail') },
  { key: 'scan', icon: 'i-tl-scan', title: t('tenant.none.scan'), detail: t('tenant.none.scan.detail') },
  { key: 'refresh', icon: 'i-tl-refresh', title: t('common.refresh'), detail: t('tenant.none.refresh.detail') },
]

function select(key: string) {
  if (key === 'join') emit('join')
  else if (key === 'scan') emit('scan')
  else emit('refresh')
}
</script>

<template>
  <guide-scaffold illustration="tenant" :title="t('tenant.none.title')" :message="t('tenant.none.message')" :options="options" @select="select">
    <view class="py-3 text-center text-danger" role="button" @click="emit('signOut')">{{ t('auth.signOut') }}</view>
  </guide-scaffold>
</template>
