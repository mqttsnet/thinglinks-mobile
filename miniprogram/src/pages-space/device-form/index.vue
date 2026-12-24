<script setup lang="ts">
import { computed, reactive } from 'vue'
import { t } from '@/core/i18n'
import { useUpdateDevice } from '@/features/space/device-queries'
import { useSpacePage } from '@/features/space/space-page'
import { usePageParams, usePageTitle } from '@/navigation'
import { backWithToast } from '@/ui/feedback'
import { useOnce } from '@/ui/once'

usePageTitle(() => t('space.device.edit'))

const { id, space, state } = useSpacePage('edit')
const params = usePageParams<'space/device-form'>()
const { mutate: save, isPending } = useUpdateDevice()

const device = computed(() => space.value?.devices.find(({ deviceIdentification }) => deviceIdentification === params.value?.device))
/** room 为空表示不分配 */
const form = reactive({ alias: '', room: '' })
const rooms = computed(() => [{ value: '', text: t('space.device.room.none') }, ...(space.value?.rooms ?? []).map(({ id, roomName }) => ({ value: id, text: roomName }))])

useOnce(() => device.value, ({ deviceAlias, roomId }) => {
  // 房间已经被删掉时当作不分配，否则提交会失败
  Object.assign(form, { alias: deviceAlias ?? '', room: space.value?.rooms.find(({ id }) => id === roomId)?.id ?? '' })
})

const submit = () => save({ id: id.value, device: device.value!.deviceIdentification, alias: form.alias, roomId: form.room || undefined }, { onSuccess: () => backWithToast(t('common.saved')) })
</script>

<template>
  <screen-scaffold gap="l">
    <load-state-view v-if="state" :state="state" />
    <tl-state-view v-else-if="!device" kind="empty" :title="t('space.device.gone')" />
    <template v-else>
      <view>
        <tl-text-field v-model="form.alias" :label="t('space.device.alias')" :placeholder="device.deviceName || device.deviceIdentification" :maxlength="50" />
        <view class="mt-1 text-subhead text-secondary">{{ t('space.device.alias.hint') }}</view>
      </view>
      <view>
        <view class="pb-2 text-subhead text-secondary" aria-hidden="true">{{ t('space.device.room') }}</view>
        <tl-card>
          <tl-option-list v-model="form.room" :label="t('space.device.room')" :options="rooms" />
        </tl-card>
      </view>
      <tl-button :text="t('common.save')" :loading="isPending" @press="submit" />
    </template>
  </screen-scaffold>
</template>
