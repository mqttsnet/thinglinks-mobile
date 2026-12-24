<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{ name: string, size?: 's' | 'm' | 'l' }>(), { size: 'm' })

/** 表情等字符占两个编码单元，不能用下标取 */
const initial = computed(() => Array.from(props.name.trim())[0] ?? '')

const sizes = { s: 'h-7 w-7 text-caption', m: 'h-10 w-10 text-body', l: 'h-14 w-14 text-number' }
</script>

<template>
  <!-- 名称在旁边另有文字，读屏跳过 -->
  <view class="flex shrink-0 items-center justify-center rounded-full bg-brand-soft font-semibold leading-none text-brand" :class="sizes[size]" aria-hidden="true">{{ initial }}</view>
</template>
