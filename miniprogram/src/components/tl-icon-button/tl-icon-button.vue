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
    class="tl-icon-button flex items-center justify-center text-secondary"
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

<style>
.tl-icon-button {
  flex-shrink: 0;
  width: 88rpx;
  height: 88rpx;
  font-size: 40rpx;
  border-radius: 50%;
}
</style>
