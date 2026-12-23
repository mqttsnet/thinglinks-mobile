<script setup lang="ts">
import type { SpaceDetail } from '../service'
import type { Permission } from '@/features/access/access'
import { t } from '@/core/i18n'

defineProps<{ space: SpaceDetail, edit: Permission, invite: Permission }>()
const emit = defineEmits<{ edit: [], invite: [] }>()
</script>

<template>
  <tl-card>
    <view class="p-4">
      <view class="text-xl font-semibold text-primary">{{ space.spaceName }}</view>
      <view v-if="space.fullName" class="mt-1 text-sm text-secondary">{{ space.fullName }}</view>
      <view v-if="space.remark" class="mt-1 text-sm text-secondary">{{ space.remark }}</view>
    </view>
    <tl-list-row v-if="edit !== 'hidden'" :title="t('space.edit.title')" navigates @press="emit('edit')">
      <template #leading>
        <view class="i-tl-edit text-xl text-brand" />
      </template>
      <template #trailing>
        <view v-if="edit !== 'granted'" class="i-tl-lock text-tertiary" />
      </template>
    </tl-list-row>
    <tl-list-row v-if="invite !== 'hidden'" :title="t('space.invite.title')" navigates @press="emit('invite')">
      <template #leading>
        <view class="i-tl-user-plus text-xl text-brand" />
      </template>
      <template #trailing>
        <view v-if="invite !== 'granted'" class="i-tl-lock text-tertiary" />
      </template>
    </tl-list-row>
  </tl-card>
</template>
