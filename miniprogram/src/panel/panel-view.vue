<script setup lang="ts">
import type { PanelValues, SendCommand } from './context'
import type { PanelItem, Properties } from '@/features/panel/panels'
import { computed, watch } from 'vue'
import { t } from '@/core/i18n'
import { layoutPanel, ownValue } from '@/features/panel/panels'
import { isLargeText } from '@/platform/text-size'
import { usePanelCommands } from './commands'
import { createPanelContext } from './context'
import PanelWidget from './panel-widget.vue'
import { panelRegistry } from './registry'

/** 把面板配置排成两列卡片。只负责显示和交互，数据和下发都由外面提供 */
const props = withDefaults(defineProps<{
  items: PanelItem[]
  properties: Properties
  values: PanelValues
  /** 有没有权限操作，设备离线时也传 false */
  controllable: boolean
  send: SendCommand
  /** 命令多久没有回应算超时，单位毫秒 */
  timeout: number
  /** 大字号，只排一列。不传时按用户的设置 */
  large?: boolean
}>(), { large: undefined })

const isLarge = computed(() => props.large ?? isLargeText())
const layout = computed(() => layoutPanel(props.items, panelRegistry.types, props.properties))
const { states, run, reported } = usePanelCommands((command, parameters) => props.send(command, parameters), () => props.timeout)
watch(() => props.values, (values, before) => {
  for (const { id, bind } of props.items) if (ownValue(values, bind.value) !== ownValue(before, bind.value)) reported(id)
})

const rows = computed(() => {
  const { properties, values, controllable } = props
  const lines = isLarge.value ? layout.value.rows.flat().map(item => [item]) : layout.value.rows
  return lines.map(line => line.map(item => createPanelContext(item, {
    properties,
    values,
    controllable,
    command: states.get(item.id),
    send: (command, parameters) => run(item.id, command, parameters),
  })))
})
</script>

<template>
  <view class="flex flex-col gap-3" :class="{ 'panel-view--large': isLarge }">
    <view v-for="row in rows" :key="row[0].item.id" class="flex gap-3">
      <view v-for="context in row" :key="context.item.id" class="min-w-0 flex-1">
        <panel-widget :context="context" />
      </view>
    </view>
    <view v-if="layout.outdated.length" class="py-2 text-center text-sm text-secondary">{{ t('panel.outdated', layout.outdated.length) }}</view>
  </view>
</template>

<style>
/* 小程序的样式进不到子组件里，变量可以 */
.panel-view--large {
  --tl-panel-title: 36rpx;
  --tl-panel-hint: 32rpx;
  --tl-panel-value: 60rpx;
  --tl-panel-value-large: 104rpx;
}
</style>
