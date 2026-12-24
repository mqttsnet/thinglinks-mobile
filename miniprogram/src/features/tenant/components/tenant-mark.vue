<script setup lang="ts">
import { computed } from 'vue'

/** 企业的首字方块。名称在旁边另有文字，读屏跳过 */
const props = defineProps<{ name: string, disabled?: boolean }>()

const initial = computed(() => Array.from(props.name.trim())[0] ?? '')
</script>

<template>
  <view class="flex h-11 w-11 shrink-0 items-center justify-center text-title-s font-semibold leading-none radius-m" :class="disabled ? 'bg-inset text-tertiary' : 'bg-brand-soft text-brand'" aria-hidden="true">{{ initial }}</view>
</template>
