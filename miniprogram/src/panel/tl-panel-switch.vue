<script setup lang="ts">
import type { PanelContext } from './context'
import { computed, ref, watch } from 'vue'
import { t } from '@/core/i18n'
import { isSwitchedOn, switchValuesOf } from '@/features/panel/thing-model'
import { commandHintOf, titleOf } from './context'

/** 开关。点了以后先显示新的位置，失败或者设备没有回应时弹回 */
const props = defineProps<{ context: PanelContext }>()

const property = computed(() => props.context.property('value'))
const values = computed(() => property.value && switchValuesOf(property.value))
const current = computed(() => props.context.value('value'))
/** 刚下发、设备还没有上报的新值 */
const target = ref<string>()
/** 没有数据，或者上报的不是这两个取值时是 undefined */
const isOn = computed(() => values.value && isSwitchedOn(values.value, target.value ?? current.value))
const disabled = computed(() => props.context.readOnly || !values.value || props.context.command === 'waiting')
const title = computed(() => titleOf(props.context))
const hint = computed(() => commandHintOf(props.context) || (isOn.value === undefined ? t('panel.noValue') : ''))
const isRow = computed(() => props.context.item.size !== '1x1')

watch(current, () => { target.value = undefined })
watch(() => props.context.command, (state) => { if (state === 'failed' || state === 'timeout') target.value = undefined })

function toggle() {
  if (disabled.value || !values.value || !property.value) return
  target.value = isOn.value ? values.value.off : values.value.on
  props.context.send(props.context.item.bind.value!, { [property.value.propertyCode]: target.value })
}
</script>

<template>
  <tl-card>
    <view class="tl-panel-switch flex justify-between gap-2 p-4" :class="isRow ? 'items-center' : 'tl-panel-switch--small flex-col'">
      <view class="min-w-0 flex-1">
        <view class="tl-panel-switch__title text-primary">{{ title }}</view>
        <view v-if="hint" class="tl-panel-switch__hint" :class="context.command === 'failed' || context.command === 'timeout' ? 'text-danger' : 'text-secondary'" role="status">{{ hint }}</view>
      </view>
      <view
        class="tl-panel-switch__button flex shrink-0 items-center"
        :class="{ 'opacity-40': context.readOnly || !values }"
        role="switch"
        :aria-label="title"
        :aria-checked="!!isOn"
        :aria-disabled="disabled"
        @click="toggle"
      >
        <view class="tl-panel-switch__track" :class="isOn ? 'tl-panel-switch__track--on bg-brand-fill' : 'bg-track'">
          <view class="tl-panel-switch__thumb" />
        </view>
      </view>
    </view>
  </tl-card>
</template>

<style>
.tl-panel-switch {
  box-sizing: border-box;
  min-height: 136rpx;
}

/* 和同一行的数值卡一样高，出现说明文字时也不变高 */
.tl-panel-switch--small {
  min-height: 256rpx;
}

.tl-panel-switch__title {
  font-size: var(--tl-panel-title, 30rpx);
  word-break: break-word;
}

.tl-panel-switch__hint {
  margin-top: 4rpx;
  font-size: var(--tl-panel-hint, 24rpx);
}

.tl-panel-switch__button {
  min-width: 104rpx;
  min-height: 88rpx;
}

.tl-panel-switch__track {
  width: 104rpx;
  height: 64rpx;
  padding: 6rpx;
  box-sizing: border-box;
  border-radius: 32rpx;
  transition: background 160ms ease-out;
}

.tl-panel-switch__thumb {
  width: 52rpx;
  height: 52rpx;
  background: var(--tl-color-brand-on);
  border-radius: 26rpx;
  transition: transform 160ms ease-out;
}

.tl-panel-switch__track--on .tl-panel-switch__thumb {
  transform: translateX(40rpx);
}

@media (prefers-reduced-motion: reduce) {
  .tl-panel-switch__track,
  .tl-panel-switch__thumb {
    transition: none;
  }
}
</style>
