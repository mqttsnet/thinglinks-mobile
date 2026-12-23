<script setup lang="ts">
import type { Tenant } from '../service'
import { computed } from 'vue'
import { t } from '@/core/i18n'
import { isAvailable } from '../service'

const props = defineProps<{ tenant: Tenant, current?: boolean }>()
const emit = defineEmits<{ enter: [], setDefault: [] }>()

const available = computed(() => isAvailable(props.tenant))
const detail = computed(() => [
  props.current && t('tenant.list.current'),
  props.tenant.isDefault && t('tenant.list.default'),
  !available.value && t('tenant.list.disabled'),
].filter(Boolean).join(' · '))
</script>

<template>
  <tl-card>
    <tl-list-row :title="tenant.name" :detail="detail" :navigates="available && !current" @press="emit('enter')">
      <template #leading>
        <view class="i-tl-building text-2xl" :class="available ? 'text-brand' : 'text-tertiary'" />
      </template>
      <template #trailing>
        <view v-if="current" class="i-tl-check text-xl text-brand" />
      </template>
    </tl-list-row>
    <view v-if="available && !tenant.isDefault" class="tenant-card__default py-3 text-center text-brand" hover-class="bg-inset" role="button" @click="emit('setDefault')">
      {{ t('tenant.list.setDefault') }}
    </view>
  </tl-card>
</template>

<style>
.tenant-card__default {
  border-top: 1px solid var(--tl-color-border);
}
</style>
