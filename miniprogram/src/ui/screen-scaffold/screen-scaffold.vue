<script setup lang="ts">
import { textScaleStyle, useTextScale } from '@/core/text-scale'

/** 页面的根：统一边距和各块的间隔，文字跟着用户选的字号放大。导航栏是系统的 */
withDefaults(defineProps<{ gap?: 'none' | 'm' | 'l' }>(), { gap: 'm' })
const scale = useTextScale()

const gaps = { none: '', m: 'flex flex-col gap-3', l: 'flex flex-col gap-4' }
</script>

<template>
  <view class="p-4 text-body" :class="gaps[gap]" :style="textScaleStyle(scale)">
    <slot />
  </view>
</template>
