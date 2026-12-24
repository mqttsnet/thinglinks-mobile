<script setup lang="ts">
import { t } from '@/core/i18n'

/** icon 写文字前面图标的类名，加载时换成圆圈 */
const props = withDefaults(defineProps<{
  text: string
  icon?: string
  variant?: 'primary' | 'secondary' | 'danger'
  loading?: boolean
  disabled?: boolean
}>(), { variant: 'primary' })
const emit = defineEmits<{ press: [] }>()

const styles = {
  primary: 'bg-brand-fill text-brand-on',
  secondary: 'bg-brand-soft text-brand',
  danger: 'bg-danger-soft text-danger',
}

function press() {
  if (!props.disabled && !props.loading) emit('press')
}
</script>

<template>
  <view
    class="tl-button box-border flex min-h-12 items-center justify-center gap-2 px-5 py-2 text-center text-body font-medium radius-m"
    :class="[styles[variant], { 'opacity-40': disabled }]"
    hover-class="tl-button--pressed"
    role="button"
    :aria-label="loading ? `${text} ${t('state.loading')}` : text"
    :aria-disabled="disabled || loading"
    @click="press"
  >
    <tl-loading v-if="loading" />
    <view v-else-if="icon" class="shrink-0" :class="icon" aria-hidden="true" />
    <text>{{ text }}</text>
  </view>
</template>

<style>
.tl-button {
  transition: transform 120ms ease-out;
}

.tl-button--pressed {
  transform: scale(0.97);
}

@media (prefers-reduced-motion: reduce) {
  .tl-button {
    transition: none;
  }
}
</style>
