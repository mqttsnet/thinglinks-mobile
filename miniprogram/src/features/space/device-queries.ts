import type { MaybeRefOrGetter } from 'vue'
import type { SpaceQueryOptions } from './queries'
import { useInfiniteQuery } from '@tanstack/vue-query'
import { computed, reactive, toValue } from 'vue'
import { thinglinks } from '@/client'
import { useQueryScope } from '@/core/query-scope'
import { busy } from '@/ui/feedback'
import { mergePages, nextBindablePage } from './bindable'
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
  useSpaceQuery(CHILDREN, id, space => thinglinks.spaces.childDevices(space, gateway()!), { part: gateway, enabled: () => !!gateway() && enabled() })

interface DeviceInput { id: string, device: string }

export const useUpdateDevice = () => useSpaceMutation(({ id, device, alias, roomId }: DeviceInput & { alias: string, roomId?: string }) =>
  thinglinks.spaces.updateDevice(id, device, alias, roomId), [SPACE, FAVORITES, CHILDREN])

const MEMBERSHIP_CHANGED = [SPACES, SPACE, FAVORITES, CHILDREN]

export const useUnbindDevice = () => useSpaceMutation(({ id, device }: DeviceInput) => busy(thinglinks.spaces.unbindDevice(id, device)), MEMBERSHIP_CHANGED)

/** 还能绑定的设备，分页加载。绑定成功的留在原位显示“已绑定”，所以不在后台重新获取 */
export function useBindableDevices(id: MaybeRefOrGetter<string | undefined>, keyword: MaybeRefOrGetter<string>, enabled: () => boolean) {
  const scope = useQueryScope()
  const bound = reactive(new Set<string>())
  const query = useInfiniteQuery({
    queryKey: ['bindable-devices', scope, () => toValue(id), () => toValue(keyword)],
    queryFn: ({ pageParam }) => thinglinks.spaces.bindableDevices(toValue(id)!, toValue(keyword), pageParam),
    initialPageParam: 1,
    getNextPageParam: (last, pages) => last.hasMore ? nextBindablePage(pages.map(({ devices }) => devices), bound) : undefined,
    enabled: () => !!scope.value.tenantId && !!toValue(id) && enabled(),
    staleTime: Infinity,
    gcTime: 0,
    refetchOnWindowFocus: false,
  })
  useSpaceQueryErrors(query.error)

  const { mutate: bind, isPending: binding, variables } = useSpaceMutation(async (device: string) => {
    await thinglinks.spaces.bindDevice(toValue(id)!, device)
    bound.add(device)
  }, MEMBERSHIP_CHANGED)

  return {
    ...query,
    devices: computed(() => query.data.value && mergePages(query.data.value.pages.map(({ devices }) => devices))),
    bound,
    bind,
    /** 正在绑定哪一台 */
    binding: computed(() => binding.value ? variables.value : undefined),
  }
}
