<script setup lang="ts">
import { ref, watch } from 'vue'
import { t } from '@/core/i18n'

/** 新建和重命名共用，name 是原来的名称 */
const props = defineProps<{ name?: string, saving?: boolean }>()
const emit = defineEmits<{ save: [name: string], cancel: [] }>()

const input = ref(props.name ?? '')
const error = ref('')
watch(input, () => { error.value = '' })

function save() {
  const name = input.value.trim()
  if (name) emit('save', name)
  else error.value = t('room.name.required')
}
</script>

<template>
  <tl-card>
    <view class="flex flex-col gap-3 p-4">
      <tl-text-field v-model="input" :label="t('room.name')" :error="error" :maxlength="50" />
      <view class="flex flex-wrap gap-3">
        <view class="flex-text">
          <tl-button :text="t('common.cancel')" variant="secondary" :disabled="saving" @press="emit('cancel')" />
        </view>
        <view class="flex-text">
          <tl-button :text="t('common.save')" :loading="saving" @press="save" />
        </view>
      </view>
    </view>
  </tl-card>
</template>
