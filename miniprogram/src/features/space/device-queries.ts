import type { SpaceId } from './queries'
import type { BindableDevice } from './service'
import type { Pager } from '@/core/pager'
import type { ScopedQueryOptions } from '@/scoped-query'
import type { MaybeRefOrGetter } from 'vue'
import { onlineManager, useQueryClient } from '@tanstack/vue-query'
import { computed, onScopeDispose, reactive, shallowRef, toValue, watch } from 'vue'
import { useSession } from '@/core/session'
import { useScopedQuery } from '@/scoped-query'
import { useThingLinks } from '@/thinglinks'
import { busy } from '@/ui/feedback'
import { inSpace, leaveIfGone, spaceKeys, useSpaceMutation } from './queries'
import { MAX_FAVORITES } from './service'

export const useFavorites = (id: SpaceId, options?: ScopedQueryOptions) =>
  useScopedQuery(scope => inSpace(spaceKeys.favorites, scope, toValue(id), (spaces, id, signal) => spaces.favorites(id, signal)), options)

/** 整体保存，devices 是设备标识 */
export const useSaveFavorites = () => useSpaceMutation((spaces, { id, devices }: { id: string, devices: string[] }) =>
  spaces.saveFavorites(id, devices), { refreshes: [spaceKeys.favorites] })

/** 只改一台。先取最新的列表再保存，否则会盖掉在其他手机上的改动。已经满了时返回 false */
export const useToggleFavorite = () => useSpaceMutation((spaces, { id, device, add }: { id: string, device: string, add: boolean }) => busy((async () => {
  const others = (await spaces.favorites(id)).map(item => item.deviceIdentification).filter(item => item !== device)
  if (add && others.length >= MAX_FAVORITES) return false
  await spaces.saveFavorites(id, add ? [...others, device] : others)
  return true
})()), { refreshes: [spaceKeys.favorites] })

/** 网关的子设备 */
export const useChildDevices = (id: SpaceId, gateway: () => string | undefined, enabled: () => boolean) =>
  useScopedQuery(scope => inSpace([...spaceKeys.children, gateway()], scope, toValue(id), (spaces, id, signal) => spaces.childDevices(id, gateway()!, signal)), { enabled: () => !!gateway() && enabled() })

interface DeviceInput { id: string, device: string }

export const useUpdateDevice = () => useSpaceMutation((spaces, { id, device, alias, roomId }: DeviceInput & { alias: string, roomId?: string }) =>
  spaces.updateDevice(id, device, alias, roomId), { refreshes: [spaceKeys.detail, spaceKeys.favorites, spaceKeys.children] })

/** 设备进出空间后要刷新的 */
const membership = { refreshes: [spaceKeys.list, spaceKeys.detail, spaceKeys.favorites, spaceKeys.children] }

export const useUnbindDevice = () => useSpaceMutation((spaces, { id, device }: DeviceInput) => busy(spaces.unbindDevice(id, device)), membership)

/** 还能绑定的设备，分页加载。绑定成功的留在原位显示“已绑定”，所以回到前台时不重新获取 */
export function useBindableDevices(id: SpaceId, keyword: MaybeRefOrGetter<string>, enabled: () => boolean) {
  const { spaces } = useThingLinks()
  const client = useQueryClient()
  const store = useSession()
  const bound = reactive(new Set<string>())
  const pager = shallowRef<Pager<BindableDevice>>()
  watch([() => store.session?.tenantId, () => toValue(id), () => toValue(keyword), enabled], ([tenantId, space, text, allowed]) => {
    pager.value?.stop()
    pager.value = tenantId && space && allowed ? spaces.bindablePager(space, text) : undefined
    pager.value?.refresh()
  }, { immediate: true })

  const state = computed(() => pager.value?.state.value)
  const error = computed(() => state.value?.error ?? state.value?.moreError ?? null)
  watch(error, (value) => { if (value) leaveIfGone(client, value) })
  const refetch = () => pager.value?.refresh()
  // 第一页因为断网没有加载出来的，恢复后自动再试
  const unsubscribe = onlineManager.subscribe((online) => { if (online && error.value && !state.value?.items) refetch() })
  onScopeDispose(() => {
    unsubscribe()
    pager.value?.stop()
  })

  const { mutate: bind, isPending: binding, variables } = useSpaceMutation(async (spaces, device: string) => {
    await spaces.bindDevice(toValue(id)!, device)
    bound.add(device)
    pager.value?.markGone(device)
  }, membership)

  return {
    data: computed(() => state.value?.items),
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
