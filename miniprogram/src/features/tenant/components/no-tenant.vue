<script setup lang="ts">
import { t } from '@/core/i18n'

defineProps<{ refreshing?: boolean }>()
const emit = defineEmits<{ join: [], refresh: [], signOut: [] }>()
</script>

<template>
  <view>
    <tl-state-view kind="empty" :title="t('tenant.none.title')" :message="t('tenant.none.message')" />
    <view class="flex flex-col gap-3">
      <tl-button :text="t('tenant.join.title')" @press="emit('join')" />
      <tl-button :text="t('common.refresh')" variant="secondary" :loading="refreshing" @press="emit('refresh')" />
      <tl-button :text="t('auth.signOut')" variant="danger" @press="emit('signOut')" />
    </view>
  </view>
</template>
