<script setup lang="ts">
import type { PanelValues, SendCommand } from './context'
import type { PanelItem, Properties } from '@/features/panel/panels'
import { computed, watch } from 'vue'
import { t } from '@/core/i18n'
import { layoutPanel, ownValue } from '@/features/panel/panels'
import { usePanelCommands } from './commands'
import { createPanelContext } from './context'
import PanelWidget from './panel-widget.vue'
import { panelRegistry } from './registry'

/** 把面板配置排成两列卡片，字大时一列。只负责显示和交互，数据和下发都由外面提供 */
const props = defineProps<{
  items: PanelItem[]
  properties: Properties
  values: PanelValues
  /** 有没有权限操作，设备离线时也传 false */
  controllable: boolean
  send: SendCommand
  /** 命令多久没有回应算超时，单位毫秒 */
  timeout: number
}>()

const layout = computed(() => layoutPanel(props.items, panelRegistry.types, props.properties))
const { states, run, reported } = usePanelCommands((command, parameters) => props.send(command, parameters), () => props.timeout)
watch(() => props.values, (values, before) => {
  reported(Object.keys({ ...before, ...values }).filter(path => ownValue(values, path) !== ownValue(before, path)))
})

const rows = computed(() => {
  const { properties, values, controllable } = props
  return layout.value.rows.map(line => line.map(item => createPanelContext(item, {
    properties,
    values,
    controllable,
    states,
    send: run,
  })))
})
</script>

<template>
  <view class="flex flex-col gap-3">
    <view v-for="row in rows" :key="row[0].item.id" class="flex flex-wrap gap-3">
      <view v-for="context in row" :key="context.item.id" class="flex-tile">
        <panel-widget :context="context" />
      </view>
    </view>
    <view v-if="layout.outdated.length" class="py-2 text-center text-subhead text-secondary">{{ t('panel.outdated', layout.outdated.length) }}</view>
  </view>
</template>
