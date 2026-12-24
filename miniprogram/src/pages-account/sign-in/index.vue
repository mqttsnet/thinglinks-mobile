<script setup lang="ts">
import { startup } from '@/app/startup'
import { t } from '@/core/i18n'
import { usePageTitle } from '@/navigation'
import PrivacyScreen from '../components/privacy-screen.vue'
import SignInForm from '../components/sign-in-form.vue'

usePageTitle(() => t('auth.signIn.title'))

const { consented, agree } = startup
</script>

<template>
  <view>
    <sign-in-form v-if="consented" />
    <privacy-screen v-else @agree="agree" />
    <environment-badge />
  </view>
</template>
