<script setup lang="ts">
import { computed, reactive, ref, watch } from 'vue'
import { provideLargeText } from '@/core/large-text'
import { confirm, notice, toast } from '@/ui/feedback'

definePage({ style: { navigationBarTitleText: '组件预览' } })

const large = ref(false)
provideLargeText(large)

const state = reactive({ power: true, waiting: false, temperature: 22.5, dragging: 22.5, mode: 'cool', role: 'member', sheet: false, note: '' })
const modes = [{ value: 'cool', text: '制冷' }, { value: 'heat', text: '制热' }, { value: 'dry', text: '除湿' }, { value: 'fan', text: '送风' }]
const periods = [{ value: 'member', text: '只看不能操作' }, { value: 'admin', text: '可以管理设备' }, { value: 'owner', text: '全部权限' }]
const unsaved = computed(() => !!state.note)

watch(() => state.temperature, (value) => { state.dragging = value })

/** 等一会儿才有结果 */
function change(on: boolean) {
  state.waiting = true
  setTimeout(() => Object.assign(state, { power: on, waiting: false }), 1_500)
}
function closeSheet() {
  state.sheet = false
  state.note = ''
}
const remove = async () => toast(await confirm('删除后不能恢复，确定删除？', { action: '删除', danger: true }) ? '已删除' : '没有删除')
</script>

<template>
  <view class="flex flex-col gap-3 p-4">
    <tl-button :text="large ? '改为标准字号' : '改为大字号'" variant="secondary" @press="large = !large" />

    <section-title title="图标按钮、角标" />
    <tl-card>
      <view class="flex items-center gap-3 p-4">
        <tl-icon-button icon="i-tl-plus" label="添加" @press="toast('点了添加')" />
        <tl-icon-button icon="i-tl-plus" label="添加" disabled />
        <tl-badge :count="0" />
        <tl-badge :count="3" />
        <tl-badge :count="120" />
        <tl-badge />
      </view>
    </tl-card>

    <section-title title="开关" />
    <tl-card>
      <tl-list-row title="总开关" :detail="state.waiting ? '正在执行' : ''">
        <template #trailing>
          <tl-switch :model-value="state.power" label="总开关" :waiting="state.waiting" @update:model-value="change" />
        </template>
      </tl-list-row>
      <tl-list-row title="不能操作">
        <template #trailing>
          <tl-switch :model-value="true" label="不能操作" disabled />
        </template>
      </tl-list-row>
    </tl-card>

    <section-title title="滑块" />
    <tl-card>
      <view class="p-4">
        <view class="flex justify-between text-primary">
          <text>目标温度</text>
          <text>{{ state.dragging }}℃（已确定 {{ state.temperature }}℃）</text>
        </view>
        <tl-slider v-model="state.temperature" :min="16" :max="30" :step="0.5" label="目标温度" unit="℃" @changing="state.dragging = $event" />
        <tl-slider :model-value="40" :min="0" :max="100" label="不能操作" unit="%" disabled />
      </view>
    </tl-card>

    <section-title title="分段选择" />
    <tl-segmented v-model="state.mode" label="模式" :options="modes" />
    <tl-segmented v-model="state.role" label="权限" :options="periods" />
    <tl-segmented model-value="cool" label="不能操作" :options="modes" disabled />

    <section-title title="骨架屏" />
    <tl-card>
      <view class="flex flex-col gap-3 p-4">
        <tl-skeleton shape="circle" />
        <tl-skeleton />
        <tl-skeleton shape="card" :rows="1" />
      </view>
    </tl-card>

    <section-title title="弹层、弹窗、短提示" />
    <tl-button text="底部弹层" @press="state.sheet = true" />
    <tl-button text="危险操作" variant="danger" @press="remove" />
    <tl-button text="只有说明" variant="secondary" @press="notice('这家企业已经停用')" />

    <tl-sheet :open="state.sheet" title="修改备注" :unsaved="unsaved" @close="closeSheet">
      <view class="flex flex-col gap-3">
        <tl-text-field v-model="state.note" label="备注" placeholder="写了内容以后，关闭前会先问" />
        <view v-for="line in 20" :key="line" class="text-secondary">可以滚动的内容 {{ line }}</view>
      </view>
      <template #footer>
        <tl-button text="保存" @press="closeSheet" />
      </template>
    </tl-sheet>
  </view>
</template>
