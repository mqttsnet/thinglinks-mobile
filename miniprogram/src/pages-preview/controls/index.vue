<script setup lang="ts">
import type { DictData } from '@/features/dict/dict-item'
import { useQueryClient } from '@tanstack/vue-query'
import { computed, reactive, ref, watch } from 'vue'
import { provideTextScale } from '@/core/text-scale'
import { dictQuery } from '@/features/dict/queries'
import { useLocalCache } from '@/platform/local-cache'
import { useQueryScope } from '@/scoped-query'
import { confirm, notice, toast } from '@/ui/feedback'

definePage({ style: { navigationBarTitleText: '组件预览' } })

const scale = ref(1)
provideTextScale(scale)

const state = reactive({ power: true, waiting: false, temperature: 22.5, dragging: 22.5, mode: 'cool', role: 'member', sheet: false, note: '', level: '1', retired: '0', way: undefined as string | undefined })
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

/** 直接写进查询缓存，预览时不用登录，也不请求 */
const DICTS: Record<string, DictData[]> = {
  level: [{ key: '1', name: '提示', cssClass: 'processing' }, { key: '2', name: '一般', cssClass: 'orange' }, { key: '3', name: '严重', cssClass: 'red' }, { key: '0', name: '已废弃的等级', state: false }],
  way: Array.from({ length: 9 }, (_, index) => ({ key: `${index}`, name: `第 ${index + 1} 种处理方式` })),
}
const [client, scope, cache] = [useQueryClient(), useQueryScope(), useLocalCache()]
for (const [type, items] of Object.entries(DICTS)) client.setQueryData(dictQuery(scope.value, type, cache).queryKey, items)

const remove = async () => toast(await confirm('删除后不能恢复，确定删除？', { action: '删除', danger: true }) ? '已删除' : '没有删除')
</script>

<template>
  <screen-scaffold>
    <tl-button :text="scale > 1 ? '改为标准字号' : '改为最大字号'" variant="secondary" @press="scale = scale > 1 ? 1 : 1.65" />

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

    <section-title title="按钮图标、选项列表" />
    <tl-button text="绑定设备" icon="i-tl-link" />
    <tl-card>
      <tl-option-list v-model="state.mode" label="模式" :options="modes" />
    </tl-card>

    <section-title title="字典" />
    <tl-card>
      <tl-list-row v-for="value in ['1', '2', '3', '0', '9']" :key="value" :title="`取值 ${value}`">
        <template #trailing>
          <dict-tag type="level" :value="value" />
        </template>
      </tl-list-row>
      <tl-list-row title="没有取到字典">
        <template #trailing>
          <dict-tag type="none" value="3" />
        </template>
      </tl-list-row>
    </tl-card>
    <tl-card>
      <dict-picker v-model="state.level" title="等级" type="level" />
      <dict-picker v-model="state.retired" title="正在用的已经停用" type="level" />
      <dict-picker v-model="state.way" title="处理方式" type="way" />
    </tl-card>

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
  </screen-scaffold>
</template>
