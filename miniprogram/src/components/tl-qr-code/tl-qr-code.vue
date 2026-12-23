<script setup lang="ts">
import { computed } from 'vue'
import { qrImageOf } from './qr-image'

/** label 给读屏用 */
const props = defineProps<{ content: string, label: string }>()

const image = computed(() => qrImageOf(props.content))
</script>

<template>
  <view class="tl-qr-code" role="img" :aria-label="label" :style="{ backgroundImage: image }" />
</template>

<style>
.tl-qr-code {
  width: 440rpx;
  height: 440rpx;
  background-repeat: no-repeat;
  background-size: 100% 100%;
  border-radius: var(--tl-radius-s);
}
</style>
