<script setup lang="ts">
import { computed } from 'vue'
import { t } from '@/core/i18n'

const props = defineProps<{ canCreate?: boolean }>()
const emit = defineEmits<{ create: [], scan: [], enter: [] }>()

const options = computed(() => [
  ...(props.canCreate ? [{ key: 'create', icon: 'i-tl-plus', title: t('space.create.title'), detail: t('home.empty.create.detail') }] : []),
  { key: 'scan', icon: 'i-tl-scan', title: t('tenant.none.scan'), detail: t('home.empty.scan.detail') },
  { key: 'enter', icon: 'i-tl-key', title: t('space.join.title'), detail: t('home.empty.join.detail') },
])

function select(key: string) {
  if (key === 'create') emit('create')
  else if (key === 'scan') emit('scan')
  else emit('enter')
}
</script>

<template>
  <guide-scaffold illustration="space-empty" :title="t('home.empty.title')" :message="t('home.empty.message')" :options="options" @select="select" />
</template>
