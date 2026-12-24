<script setup lang="ts">
import { computed, nextTick, ref, watch } from 'vue'
import { t } from '@/core/i18n'
import { indexOf, stepCountOf, valueAt } from './slider-steps'

/**
 * 滑块。拖动时发出 changing，只用来显示；松手才更新 modelValue。label 和 unit 给读屏用，旁边另外写文字。
 * 系统的滑块对小数步长支持不一，所以按第几步传给它
 */
const props = withDefaults(defineProps<{
  modelValue: number
  min: number
  max: number
  step?: number
  label: string
  unit?: string
  disabled?: boolean
}>(), { step: 1, unit: '' })
const emit = defineEmits<{ 'update:modelValue': [value: number], 'changing': [value: number] }>()

type SlideEvent = { detail: { value: number } }

const count = computed(() => stepCountOf(props))
const index = ref(indexOf(props.modelValue, props))
const dragged = ref<number>()
const spoken = computed(() => `${dragged.value ?? props.modelValue}${props.unit}`)
watch(() => [props.modelValue, props.min, props.max, props.step], () => { index.value = indexOf(props.modelValue, props) })

function drag(event: unknown) {
  dragged.value = valueAt((event as SlideEvent).detail.value, props)
  emit('changing', dragged.value)
}

async function release(position: number) {
  dragged.value = undefined
  index.value = position
  const value = valueAt(position, props)
  if (value !== props.modelValue) emit('update:modelValue', value)
  // 外面没有采纳时弹回
  await nextTick()
  index.value = indexOf(props.modelValue, props)
}

function move(by: number) {
  const next = index.value + by
  if (!props.disabled && next >= 0 && next <= count.value) release(next)
}
</script>

<template>
  <view class="tl-slider" :class="{ 'opacity-40': disabled }">
    <slider
      class="tl-slider__bar"
      :min="0"
      :max="count"
      :step="1"
      :value="index"
      :disabled="disabled || !count"
      active-color="var(--tl-color-brand-fill)"
      background-color="var(--tl-color-surface-track)"
      :block-size="28"
      role="slider"
      :aria-label="label"
      :aria-valuetext="spoken"
      @changing="drag"
      @change="release(($event as SlideEvent).detail.value)"
    />
    <!-- 读屏拖不动滑块，另外给两个看不见的按钮 -->
    <view class="tl-slider__step" role="button" :aria-label="`${t('common.decrease')} ${label} ${spoken}`" :aria-disabled="disabled" @click="move(-1)" />
    <view class="tl-slider__step" role="button" :aria-label="`${t('common.increase')} ${label} ${spoken}`" :aria-disabled="disabled" @click="move(1)" />
  </view>
</template>

<style>
.tl-slider {
  position: relative;
  display: flex;
  align-items: center;
  min-height: 88rpx;
}

.tl-slider__bar {
  flex: 1;
  margin: 0 28rpx;
}

.tl-slider__step {
  position: absolute;
  bottom: 0;
  width: 2rpx;
  height: 2rpx;
  overflow: hidden;
}
</style>
