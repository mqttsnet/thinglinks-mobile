<script setup lang="ts">
const props = withDefaults(defineProps<{
  text: string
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
    class="tl-button flex items-center justify-center gap-2 px-5 text-center font-medium"
    :class="[styles[variant], { 'opacity-40': disabled }]"
    hover-class="tl-button--pressed"
    role="button"
    :aria-label="text"
    :aria-disabled="disabled || loading"
    @click="press"
  >
    <wd-loading v-if="loading" size="36rpx" color="currentColor" />
    <text>{{ text }}</text>
  </view>
</template>

<style>
.tl-button {
  min-height: 96rpx;
  font-size: 32rpx;
  border-radius: var(--tl-radius-m);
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
