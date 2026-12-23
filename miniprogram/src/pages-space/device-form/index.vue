<script setup lang="ts">
import { computed, reactive, ref, watch } from 'vue'
import { t } from '@/core/i18n'
import { useUpdateDevice } from '@/features/space/device-queries'
import { deviceOfParam } from '@/features/space/devices'
import { useSpacePage } from '@/features/space/space-page'
import { toast } from '@/ui/feedback'

definePage({ style: { navigationBarTitleText: '名称和房间' } })

const { id, params, space, state } = useSpacePage('edit')
const { mutate: save, isPending } = useUpdateDevice()

const device = computed(() => deviceOfParam(space.value?.devices ?? [], params.value.device))
/** room 为空表示不分配 */
const form = reactive({ alias: '', room: '' })
const ready = ref(false)
const rooms = computed(() => [{ id: '', name: t('space.device.room.none') }, ...(space.value?.rooms ?? []).map(({ id, roomName }) => ({ id, name: roomName }))])

// 只填一次，后台刷新不能覆盖正在填写的内容
watch(device, (value) => {
  if (!value || ready.value) return
  // 房间已经被删掉时当作不分配，否则提交会失败
  const room = space.value?.rooms.find(({ id }) => id === value.roomId)?.id ?? ''
  Object.assign(form, { alias: value.deviceAlias ?? '', room })
  ready.value = true
}, { immediate: true })

const submit = () => save({ id: id.value, device: device.value!.deviceIdentification, alias: form.alias, roomId: form.room || undefined }, {
  async onSuccess() {
    await uni.navigateBack()
    toast(t('common.saved'))
  },
})
</script>

<template>
  <view class="flex flex-col gap-4 p-4">
    <tl-state-view v-if="state" :kind="state.kind" :title="state.title" :message="state.message" :action="state.action" @action="state.run?.()" />
    <tl-state-view v-else-if="!device" kind="empty" :title="t('space.device.gone')" />
    <template v-else>
      <view>
        <tl-text-field v-model="form.alias" :label="t('space.device.alias')" :placeholder="device.deviceName || device.deviceIdentification" :maxlength="50" />
        <view class="mt-1 text-sm text-secondary">{{ t('space.device.alias.hint') }}</view>
      </view>
      <view role="radiogroup" :aria-label="t('space.device.room')">
        <view class="pb-2 text-sm text-secondary">{{ t('space.device.room') }}</view>
        <tl-card>
          <view
            v-for="room in rooms"
            :key="room.id"
            class="device-form__room flex items-center gap-3 px-4 py-3 text-primary"
            hover-class="bg-inset"
            role="radio"
            :aria-checked="form.room === room.id"
            @click="form.room = room.id"
          >
            <text class="min-w-0 flex-1">{{ room.name }}</text>
            <view v-if="form.room === room.id" class="i-tl-check shrink-0 text-xl text-brand" />
          </view>
        </tl-card>
      </view>
      <tl-button :text="t('common.save')" :loading="isPending" @press="submit" />
    </template>
  </view>
</template>

<style>
.device-form__room {
  min-height: 96rpx;
  word-break: break-word;
}
</style>
