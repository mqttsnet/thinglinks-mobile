<script setup lang="ts">
import type { PanelContext } from './context'
import { onErrorCaptured, ref } from 'vue'
import { t } from '@/core/i18n'
import { crashReporter } from '@/core/monitoring'
import { titleOf } from './context'
import TlPanelRead from './tl-panel-read.vue'
import TlPanelSection from './tl-panel-section.vue'
import TlPanelSwitch from './tl-panel-switch.vue'

/** 按类型选择面板组件。每个组件单独包一层，一个出错不影响其他的 */
const props = defineProps<{ context: PanelContext }>()

const broken = ref(false)
onErrorCaptured((error) => {
  broken.value = true
  crashReporter.record(error, { panel: props.context.item.type })
  return false
})
</script>

<template>
  <tl-card v-if="broken">
    <view class="p-4 text-secondary">
      <view>{{ titleOf(context) }}</view>
      <view>{{ t('panel.noValue') }}</view>
    </view>
  </tl-card>
  <tl-panel-read v-else-if="context.item.type === 'read'" :context="context" />
  <tl-panel-switch v-else-if="context.item.type === 'switch'" :context="context" />
  <tl-panel-section v-else-if="context.item.type === 'section'" :context="context" />
</template>
