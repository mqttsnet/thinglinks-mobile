<script setup lang="ts">
import type { Tenant } from '../service'
import { computed } from 'vue'
import { t } from '@/core/i18n'
import { isAvailable } from '../service'
import TenantMark from './tenant-mark.vue'

const props = defineProps<{ tenant: Tenant, current?: boolean }>()
const emit = defineEmits<{ enter: [], setDefault: [] }>()

const available = computed(() => isAvailable(props.tenant))
const enterable = computed(() => available.value && !props.current)
</script>

<template>
  <tl-card :tone="current ? 'hero' : 'plain'">
    <view class="flex items-center gap-3 p-4" :hover-class="enterable ? 'bg-inset' : 'none'" :role="enterable ? 'button' : undefined" @click="enterable && emit('enter')">
      <tenant-mark :name="tenant.name" :disabled="!available" />
      <view class="min-w-0 flex-1">
        <view class="text-headline font-medium" :class="available ? 'text-primary' : 'text-tertiary'">{{ tenant.name }}</view>
        <view v-if="current || tenant.isDefault || !available" class="mt-1 flex flex-wrap gap-1">
          <tl-tag v-if="current" :text="t('tenant.list.current')" tone="brand" />
          <tl-tag v-if="tenant.isDefault" :text="t('tenant.list.default')" />
          <tl-tag v-if="!available" :text="t('tenant.list.disabled')" />
        </view>
      </view>
      <view v-if="enterable" class="flex items-center gap-1 text-subhead text-brand">
        <text>{{ t('tenant.switch') }}</text>
        <view class="i-tl-chevron-right" />
      </view>
    </view>
    <view v-if="available && !tenant.isDefault" class="tenant-card__default flex min-h-11 items-center justify-center text-subhead" :class="current ? 'text-primary' : 'text-brand'" hover-class="bg-inset" role="button" :aria-label="`${t('tenant.list.setDefault')} ${tenant.name}`" @click="emit('setDefault')">
      {{ t('tenant.list.setDefault') }}
    </view>
  </tl-card>
</template>

<style>
.tenant-card__default {
  border-top: 1px solid var(--tl-color-surface-inset);
}
</style>
