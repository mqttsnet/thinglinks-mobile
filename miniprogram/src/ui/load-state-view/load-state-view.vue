<script setup lang="ts">
import type { LoadState } from '@/ui/load-state'

/**
 * 内容还不能显示时的状态，由 useLoadState 得到。
 * 小程序会先算好插槽里的内容，不管显示不显示，所以内容不放进来，写在后面的 v-else 里
 */
defineProps<{ state: LoadState }>()
</script>

<template>
  <tl-state-view :kind="state.kind" :title="state.title" :message="state.message" :action="state.action" @action="state.run?.()" />
</template>
