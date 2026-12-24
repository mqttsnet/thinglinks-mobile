<script setup lang="ts">
/** icon 写图标的类名，例如 i-tl-plus；label 只给读屏用 */
const props = defineProps<{ icon: string, label: string, disabled?: boolean }>()
const emit = defineEmits<{ press: [] }>()

function press() {
  if (!props.disabled) emit('press')
}
</script>

<template>
  <view
    class="flex h-11 w-11 shrink-0 items-center justify-center rounded-full text-title-l text-secondary"
    :class="{ 'opacity-30': disabled }"
    :hover-class="disabled ? 'none' : 'bg-inset'"
    role="button"
    :aria-label="label"
    :aria-disabled="disabled"
    @click.stop="press"
  >
    <view :class="icon" />
  </view>
</template>
