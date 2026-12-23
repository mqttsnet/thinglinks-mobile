<script setup lang="ts">
import { t } from '@/core/i18n'

/** 切换企业和退出登录，不受资源权限限制 */
defineProps<{ tenant?: string }>()
const emit = defineEmits<{ tenants: [], signOut: [] }>()
</script>

<template>
  <view class="flex flex-col gap-4">
    <tl-card>
      <tl-list-row :title="t('me.tenant')" :detail="tenant" navigates @press="emit('tenants')">
        <template #leading>
          <view class="i-tl-building text-2xl text-brand" />
        </template>
      </tl-list-row>
    </tl-card>
    <tl-button :text="t('auth.signOut')" variant="danger" @press="emit('signOut')" />
  </view>
</template>
