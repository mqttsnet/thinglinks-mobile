<script setup lang="ts">
import type { SpaceDevice } from '../service'
import { computed } from 'vue'
import { connectStatusOf } from '@/core/connect-status'
import { t } from '@/core/i18n'
import { copyText } from '@/ui/feedback'
import { deviceNameOf, isGateway } from '../service'
import InfoRow from './info-row.vue'

/** gateway 是所属网关的名称 */
const props = defineProps<{ device: SpaceDevice, gateway?: string }>()

/** 有别名时，设备原来的名称才需要另外显示 */
const originalName = computed(() => props.device.deviceAlias?.trim() ? props.device.deviceName : undefined)
</script>

<template>
  <tl-card>
    <view class="flex items-center gap-3 p-4">
      <view class="device-info__icon flex shrink-0 items-center justify-center bg-brand-soft text-brand">
        <view :class="isGateway(device) ? 'i-tl-gateway' : 'i-tl-chip'" />
      </view>
      <view class="min-w-0 flex-1">
        <view class="device-info__name font-medium text-primary">{{ deviceNameOf(device) }}</view>
        <view class="mt-1">
          <connection-dot :status="connectStatusOf(device.connectStatus)" />
        </view>
      </view>
    </view>
    <info-row v-if="device.productName" :label="t('space.device.product')" :value="device.productName" />
    <info-row :label="t('space.device.identification')" :value="device.deviceIdentification" copyable @copy="copyText(device.deviceIdentification)" />
    <info-row v-if="originalName" :label="t('space.device.originalName')" :value="originalName" />
    <info-row v-if="gateway" :label="t('space.device.gateway')" :value="gateway" />
  </tl-card>
</template>

<style>
.device-info__icon {
  width: 96rpx;
  height: 96rpx;
  font-size: 52rpx;
  border-radius: var(--tl-radius-m);
}

.device-info__name {
  font-size: 34rpx;
  word-break: break-word;
}
</style>
