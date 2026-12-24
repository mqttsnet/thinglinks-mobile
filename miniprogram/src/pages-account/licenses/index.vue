<script setup lang="ts">
import { t } from '@/core/i18n'
import { navigate, usePageTitle } from '@/navigation'
import { licenses } from './license-book'

usePageTitle(() => t('about.licenses'))
</script>

<template>
  <screen-scaffold>
    <tl-card>
      <tl-list-row v-for="{ name, version, license } in licenses" :key="name" :title="name" :detail="`${version}, ${license}`" navigates @press="navigate('account/license', { name })" />
    </tl-card>
  </screen-scaffold>
</template>
