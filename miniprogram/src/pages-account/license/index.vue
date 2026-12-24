<script setup lang="ts">
import { computed } from 'vue'
import { t } from '@/core/i18n'
import { usePageParams, usePageTitle } from '@/navigation'
import { copyText } from '@/ui/feedback'
import { licenses, paragraphsOf } from '../licenses/license-book'

const params = usePageParams<'account/license'>()
const license = computed(() => licenses.find(({ name }) => name === params.value?.name))
usePageTitle(() => license.value?.name)
</script>

<template>
  <screen-scaffold>
    <template v-if="license">
      <tl-card>
        <view class="flex flex-col gap-1 p-4">
          <view class="text-headline font-semibold text-primary" role="heading">{{ license.name }}</view>
          <view class="text-subhead text-secondary">{{ license.version }}, {{ license.license }}</view>
          <view v-if="license.copyright" class="text-subhead text-primary">{{ license.copyright }}</view>
        </view>
        <info-row :label="t('about.license.website')" :value="license.url" copyable @copy="copyText(license.url)" />
      </tl-card>
      <!-- 协议是英文原文，不翻译 -->
      <view class="flex flex-col gap-3 px-1 text-footnote text-secondary">
        <view v-for="(paragraph, index) in paragraphsOf(license)" :key="index" class="break-word">{{ paragraph }}</view>
      </view>
    </template>
  </screen-scaffold>
</template>
