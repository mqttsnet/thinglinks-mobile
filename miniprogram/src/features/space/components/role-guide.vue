<script setup lang="ts">
import { t } from '@/core/i18n'

const roles = (['owner', 'admin', 'member'] as const).map(role => ({ role, name: t(`space.role.${role}`), detail: t(`space.member.roles.${role}`) }))
</script>

<template>
  <tl-card tone="tint">
    <view class="flex flex-col gap-3 p-4">
      <view v-for="item in roles" :key="item.role">
        <view class="font-medium text-primary">{{ item.name }}</view>
        <view class="text-sm text-secondary">{{ item.detail }}</view>
      </view>
    </view>
  </tl-card>
</template>
