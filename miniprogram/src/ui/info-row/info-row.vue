<script setup lang="ts">
import { t } from '@/core/i18n'

/** 名称和值成对的一行，值可以换行。copyable 时点一下复制 */
defineProps<{ label: string, value: string, copyable?: boolean }>()
const emit = defineEmits<{ copy: [] }>()
</script>

<template>
  <view
    class="box-border flex min-h-11 items-center gap-3 px-4 py-3 text-callout"
    :hover-class="copyable ? 'bg-inset' : 'none'"
    :role="copyable ? 'button' : undefined"
    :aria-label="copyable ? `${label} ${value} ${t('common.copy')}` : undefined"
    @click="copyable && emit('copy')"
  >
    <view class="min-w-0 flex flex-1 flex-wrap gap-x-3">
      <text class="shrink-0 text-secondary">{{ label }}</text>
      <text class="flex-text text-right text-primary break-word">{{ value }}</text>
    </view>
    <view v-if="copyable" class="i-tl-copy shrink-0 text-brand" />
  </view>
</template>
