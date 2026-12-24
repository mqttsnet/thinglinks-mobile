<script setup lang="ts">
import { startup } from '@/app/startup'
import PrivacyScreen from '../components/privacy-screen.vue'
import SignInForm from '../components/sign-in-form.vue'

definePage({ style: { navigationBarTitleText: '登录' } })

const { consented, agree } = startup
</script>

<template>
  <view>
    <sign-in-form v-if="consented" />
    <privacy-screen v-else @agree="agree" />
    <environment-badge />
  </view>
</template>
