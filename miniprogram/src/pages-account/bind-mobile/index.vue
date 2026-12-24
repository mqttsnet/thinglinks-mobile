<script setup lang="ts">
import { ref } from 'vue'
import { t } from '@/core/i18n'
import PhoneButton from '@/features/auth/components/phone-button.vue'
import { useBindMobile } from '@/features/auth/wechat'
import { usePageTitle } from '@/navigation'

usePageTitle(() => t('auth.wechat.bind.title'))

const { mutate, isPending } = useBindMobile()
const denied = ref(false)

function receive(phoneCode: string | undefined) {
  denied.value = !phoneCode
  if (phoneCode) mutate(phoneCode)
}
</script>

<template>
  <account-scaffold illustration="bind-mobile">
    <view class="text-secondary">{{ t('auth.wechat.bind.message') }}</view>
    <phone-button :loading="isPending" @receive="receive" />
    <view v-if="denied" class="text-subhead text-secondary" role="alert">{{ t('auth.wechat.bind.denied') }}</view>
  </account-scaffold>
</template>
