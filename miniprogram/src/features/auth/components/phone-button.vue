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
    class="phone-button flex items-center justify-center gap-2 bg-brand-fill px-5 font-medium text-brand-on"
    hover-class="phone-button--pressed"
    :open-type="loading ? undefined : 'getPhoneNumber'"
    @getphonenumber="receive"
  >
    <wd-loading v-if="loading" size="36rpx" color="currentColor" />
    <text>{{ t('auth.wechat.bind.action') }}</text>
  </button>
</template>

<style>
.phone-button {
  width: 100%;
  min-height: 96rpx;
  margin: 0;
  font-size: 32rpx;
  line-height: 1.5;
  border-radius: var(--tl-radius-m);
}

.phone-button::after {
  border: none;
}

.phone-button--pressed {
  opacity: 0.8;
}
</style>
