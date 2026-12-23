<script setup lang="ts">
import { computed } from 'vue'

/** 企业的首字方块。名称在旁边另有文字，读屏跳过 */
const props = defineProps<{ name: string, disabled?: boolean }>()

const initial = computed(() => Array.from(props.name.trim())[0] ?? '')
</script>

<template>
  <view class="tenant-mark flex items-center justify-center font-semibold" :class="disabled ? 'bg-inset text-tertiary' : 'bg-brand-soft text-brand'" aria-hidden="true">{{ initial }}</view>
</template>

<style>
.tenant-mark {
  flex-shrink: 0;
  width: 88rpx;
  height: 88rpx;
  font-size: 36rpx;
  line-height: 1;
  border-radius: var(--tl-radius-m);
}
</style>
