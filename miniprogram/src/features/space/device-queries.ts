import type { MaybeRefOrGetter } from 'vue'
import type { SpaceQueryOptions } from './queries'
import type { BindableDevice } from './service'
import type { Pager } from '@/core/pager'
import { onlineManager } from '@tanstack/vue-query'
import { computed, onScopeDispose, reactive, shallowRef, toValue, watch } from 'vue'
import { thinglinks } from '@/client'
import { useSession } from '@/core/session'
import { busy } from '@/ui/feedback'
import { CHILDREN, FAVORITES, SPACE, SPACES, useSpaceMutation, useSpaceQuery, useSpaceQueryErrors } from './queries'
import { MAX_FAVORITES } from './service'

export const useFavorites = (id: MaybeRefOrGetter<string | undefined>, options?: SpaceQueryOptions) =>
  useSpaceQuery(FAVORITES, id, thinglinks.spaces.favorites, options)

/** 整体保存，devices 是设备标识 */
export const useSaveFavorites = () => useSpaceMutation(({ id, devices }: { id: string, devices: string[] }) => thinglinks.spaces.saveFavorites(id, devices), [FAVORITES])

/** 只改一台。先取最新的列表再保存，否则会盖掉在其他手机上的改动 */
export const useToggleFavorite = () => useSpaceMutation(({ id, device, add }: { id: string, device: string, add: boolean }) => busy((async () => {
  const others = (await thinglinks.spaces.favorites(id)).map(item => item.deviceIdentification).filter(item => item !== device)
  if (add && others.length >= MAX_FAVORITES) return false
  await thinglinks.spaces.saveFavorites(id, add ? [...others, device] : others)
  return true
})()), [FAVORITES])

export const useChildDevices = (id: MaybeRefOrGetter<string | undefined>, gateway: () => string | undefined, enabled: () => boolean) =>
  useSpaceQuery(CHILDREN, id, (space, signal) => thinglinks.spaces.childDevices(space, gateway()!, signal), { part: gateway, enabled: () => !!gateway() && enabled() })

interface DeviceInput { id: string, device: string }

export const useUpdateDevice = () => useSpaceMutation(({ id, device, alias, roomId }: DeviceInput & { alias: string, roomId?: string }) =>
  thinglinks.spaces.updateDevice(id, device, alias, roomId), [SPACE, FAVORITES, CHILDREN])

const MEMBERSHIP_CHANGED = [SPACES, SPACE, FAVORITES, CHILDREN]

export const useUnbindDevice = () => useSpaceMutation(({ id, device }: DeviceInput) => busy(thinglinks.spaces.unbindDevice(id, device)), MEMBERSHIP_CHANGED)

/** 还能绑定的设备，分页加载。绑定成功的留在原位显示“已绑定”，所以回到前台时不重新获取 */
export function useBindableDevices(id: MaybeRefOrGetter<string | undefined>, keyword: MaybeRefOrGetter<string>, enabled: () => boolean) {
  const store = useSession()
  const bound = reactive(new Set<string>())
  const pager = shallowRef<Pager<BindableDevice>>()
  watch([() => store.session?.tenantId, () => toValue(id), () => toValue(keyword), enabled], ([tenantId, space, text, allowed]) => {
    pager.value?.stop()
    pager.value = tenantId && space && allowed ? thinglinks.spaces.bindablePager(space, text) : undefined
    pager.value?.refresh()
  }, { immediate: true })

  const state = computed(() => pager.value?.state.value)
  const error = computed(() => state.value?.error ?? state.value?.moreError ?? null)
  useSpaceQueryErrors(error)
  const refetch = () => pager.value?.refresh()
  // 第一页因为断网没有加载出来的，恢复后自动再试
  const unsubscribe = onlineManager.subscribe((online) => { if (online && error.value && !state.value?.items) refetch() })
  onScopeDispose(() => {
    unsubscribe()
    pager.value?.stop()
  })

  const { mutate: bind, isPending: binding, variables } = useSpaceMutation(async (device: string) => {
    await thinglinks.spaces.bindDevice(toValue(id)!, device)
    bound.add(device)
    pager.value?.markGone(device)
  }, MEMBERSHIP_CHANGED)

  return {
    devices: computed(() => state.value?.items),
    error,
    refetch,
    loadMore: () => pager.value?.loadMore(),
    isLoadingMore: computed(() => !!state.value?.loadingMore),
    isLoadMoreError: computed(() => !!state.value?.moreError),
    bound,
    bind,
    /** 正在绑定哪一台 */
    binding: computed(() => binding.value ? variables.value : undefined),
  }
}
