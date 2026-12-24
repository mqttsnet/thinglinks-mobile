<script setup lang="ts">
import type { PanelValues } from '@/panel/context'
import { ref } from 'vue'
import { provideTextScale } from '@/core/text-scale'
import { parsePanel } from '@/features/panel/panels'
import PanelView from '@/panel/panel-view.vue'

definePage({ style: { navigationBarTitleText: '面板预览' } })

const TIMEOUT = 2_000
const properties = {
  'env.temperature': { propertyCode: 'temperature', propertyName: '温度', datatype: 'decimal', unit: '℃', method: 'RE' },
  'env.humidity': { propertyCode: 'humidity', propertyName: '湿度', datatype: 'int', unit: '%', method: 'RE' },
  'env.co2': { propertyCode: 'co2', propertyName: '二氧化碳浓度', datatype: 'int', unit: 'ppm', method: 'RE' },
  'ctl.power': { propertyCode: 'power', propertyName: '总开关', datatype: 'string', enumlist: '[ON,OFF]', method: 'RW' },
  'ctl.fan': { propertyCode: 'fan', propertyName: '风机', datatype: 'string', enumlist: '[0,1]', method: 'RW' },
  'ctl.lamp': { propertyCode: 'lamp', propertyName: '补光灯', datatype: 'string', enumlist: '[ON,OFF]', method: 'RW' },
}
const items = parsePanel(JSON.stringify({
  schema: 'tl-panel/1',
  items: [
    { id: 'environment', type: 'section', title: '环境', opt: { note: '每分钟上报一次' } },
    { id: 'temperature', type: 'read', size: '2x2', bind: { value: 'env.temperature' } },
    { id: 'humidity', type: 'read', size: '1x1', bind: { value: 'env.humidity' } },
    { id: 'co2', type: 'read', size: '1x1', bind: { value: 'env.co2' } },
    { id: 'gone', type: 'read', title: '物模型里没有的属性', bind: { value: 'env.gone' } },
    { id: 'control', type: 'section', title: '控制' },
    { id: 'power', type: 'switch', bind: { value: 'ctl.power' } },
    { id: 'fan', type: 'switch', size: '1x1', title: '风机（失败）', bind: { value: 'ctl.fan' } },
    { id: 'lamp', type: 'seg', size: '1x1', title: '补光灯（替代、超时）', bind: { value: 'ctl.lamp' } },
    { id: 'orb', type: 'hologram' },
  ],
}), 'zh-CN')!

const values = ref<PanelValues>({ 'env.temperature': '26.5', 'env.humidity': '错误', 'ctl.power': 'ON', 'ctl.fan': '0', 'ctl.lamp': 'OFF' })
const controllable = ref(true)
const scale = ref(1)
provideTextScale(scale)

const wait = (ms: number) => new Promise(resolve => setTimeout(resolve, ms))

/** 总开关成功，风机失败，补光灯没有回应 */
async function send(command: string, parameters: Record<string, string>) {
  await wait(command === 'ctl.lamp' ? TIMEOUT * 2 : 800)
  if (command === 'ctl.fan') throw new Error('设备拒绝执行')
  values.value = { ...values.value, [command]: Object.values(parameters)[0]! }
}
</script>

<template>
  <screen-scaffold>
    <view class="flex gap-3">
      <tl-button class="flex-1" :text="controllable ? '改为只读' : '改为可操作'" variant="secondary" @press="controllable = !controllable" />
      <tl-button class="flex-1" :text="scale > 1 ? '标准字号' : '最大字号'" variant="secondary" @press="scale = scale > 1 ? 1 : 1.65" />
    </view>
    <panel-view :items="items" :properties="properties" :values="values" :controllable="controllable" :timeout="TIMEOUT" :send="send" />
  </screen-scaffold>
</template>
