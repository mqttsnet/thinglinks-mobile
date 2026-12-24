<script setup lang="ts">
import { t } from '@/core/i18n'

/** 只有原生按钮能取得手机号，外观和 tl-button 保持一致 */
defineProps<{ loading?: boolean }>()
/** 用户拒绝授权时没有凭证 */
const emit = defineEmits<{ receive: [phoneCode: string | undefined] }>()

const receive = (event: unknown) => emit('receive', (event as { detail: { code?: string } }).detail.code)
</script>

<template>
  <button
    class="phone-button m-0 flex min-h-12 w-full items-center justify-center gap-2 bg-brand-fill px-5 text-body font-medium leading-normal text-brand-on radius-m"
    hover-class="phone-button--pressed"
    :open-type="loading ? undefined : 'getPhoneNumber'"
    @getphonenumber="receive"
  >
    <tl-loading v-if="loading" />
    <text>{{ t('auth.wechat.bind.action') }}</text>
  </button>
</template>

<style>
.phone-button::after {
  border: none;
}

.phone-button--pressed {
  opacity: 0.8;
}
</style>
