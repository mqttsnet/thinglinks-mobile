<script setup lang="ts">
import type { SpaceDevice } from '../service'
import type { LoadState } from '@/ui/load-state'
import { connectStatusOf } from '@/core/connect-status'
import { t } from '@/core/i18n'
import { deviceNameOf, isGateway } from '../service'

/** 自己的加载和失败只影响这一块 */
defineProps<{ devices?: SpaceDevice[], state?: LoadState }>()
const emit = defineEmits<{ edit: [], open: [device: string] }>()
</script>

<template>
  <view>
    <section-title :title="t('home.favorites.title')" :action="devices?.length ? t('common.edit') : undefined" @action="emit('edit')" />
    <tl-card v-if="state">
      <load-state-view :state="state" />
    </tl-card>
    <empty-card v-else-if="!devices?.length" icon="i-tl-star" :text="t('home.favorites.empty')">
      <tl-button :text="t('home.favorites.choose')" @press="emit('edit')" />
    </empty-card>
    <view v-else class="grid grid-cols-2 gap-3">
      <device-tile
        v-for="device in devices"
        :key="device.deviceIdentification"
        :name="deviceNameOf(device)"
        :gateway="isGateway(device)"
        :status="connectStatusOf(device.connectStatus)"
        @press="emit('open', device.deviceIdentification)"
      />
    </view>
  </view>
</template>
