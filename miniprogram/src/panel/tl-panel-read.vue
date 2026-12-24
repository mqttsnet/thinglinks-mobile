<script setup lang="ts">
import type { PanelContext } from './context'
import { computed } from 'vue'
import { displayOf, titleOf } from './context'

/** 数值卡：名称、当前值和单位。最大的尺寸用大数字 */
const props = defineProps<{ context: PanelContext }>()
const title = computed(() => titleOf(props.context))
const display = computed(() => displayOf(props.context, 'value'))
</script>

<template>
  <tl-card>
    <view class="tl-panel-read flex flex-col justify-between gap-2 p-4" :class="{ 'tl-panel-read--small': context.item.size === '1x1' }" :aria-label="`${title} ${display.text}${display.unit}`">
      <view class="tl-panel-read__title text-secondary">{{ title }}</view>
      <view class="flex flex-wrap items-baseline gap-1 text-primary">
        <text class="tl-panel-read__value font-semibold" :class="{ 'tl-panel-read__value--large': context.item.size === '2x2' }">{{ display.text }}</text>
        <text v-if="display.unit" class="tl-panel-read__title text-secondary">{{ display.unit }}</text>
      </view>
    </view>
  </tl-card>
</template>

<style>
.tl-panel-read {
  box-sizing: border-box;
  min-height: 184rpx;
}

.tl-panel-read--small {
  min-height: 256rpx;
}

.tl-panel-read__title {
  font-size: var(--tl-panel-title, 28rpx);
  word-break: break-word;
}

.tl-panel-read__value {
  font-size: var(--tl-panel-value, 48rpx);
  font-variant-numeric: tabular-nums;
  line-height: 1.2;
  word-break: break-all;
}

.tl-panel-read__value--large {
  font-size: var(--tl-panel-value-large, 88rpx);
}
</style>
