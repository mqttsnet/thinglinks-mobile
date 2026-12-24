import type { SpaceService } from './service'
import type { CancelSignal } from '@/core/abort'
import type { QueryScope, ScopedQueryOptions } from '@/scoped-query'
import type { MutationMeta, QueryClient, QueryKey } from '@tanstack/vue-query'
import type { MaybeRefOrGetter } from 'vue'
import { queryOptions, useMutation } from '@tanstack/vue-query'
import { toValue } from 'vue'
import { navigate } from '@/navigation'
import { useScopedQuery } from '@/scoped-query'
import { useThingLinks } from '@/thinglinks'
import { busy, toastError } from '@/ui/feedback'
import { spaceErrorOf } from './errors'

/** 刷新时按前缀匹配，例如 detail 会刷新所有空间的详情 */
export const spaceKeys = {
  list: ['space', 'list'],
  detail: ['space', 'detail'],
  favorites: ['space', 'favorites'],
  children: ['space', 'children'],
  invitations: ['space', 'invitations'],
} as const

export type SpaceId = MaybeRefOrGetter<string | undefined>

/** 某个空间下的内容 */
export const inSpace = <Data>(key: QueryKey, { thinglinks, user }: QueryScope, id: string | undefined, load: (spaces: SpaceService, id: string, signal: CancelSignal) => Promise<Data>) => queryOptions({
  queryKey: [...key, user, id],
  queryFn: ({ signal }) => load(thinglinks.spaces, id!, signal),
  enabled: !!user.tenantId && !!id,
})

/** @param allowed 有没有权限看空间，没有就不请求 */
export const useSpaces = (allowed: () => boolean) => useScopedQuery(({ thinglinks, user }) => queryOptions({
  queryKey: [...spaceKeys.list, user],
  queryFn: ({ signal }) => thinglinks.spaces.mine(signal),
  enabled: !!user.tenantId,
}), { enabled: allowed })

export const useSpace = (id: SpaceId, options?: ScopedQueryOptions) =>
  useScopedQuery(scope => inSpace(spaceKeys.detail, scope, toValue(id), (spaces, id, signal) => spaces.detail(id, signal)), options)

let leaving = false

/**
 * 空间接口特有的失败。身份变了就刷新详情；已经不在这个空间时刷新列表、回首页并说明原因，这时返回 true。
 * 由 app/query-client.ts 统一调用。同一个空间的几个请求会一起失败，只回一次首页。
 * @param stays 内容在后台的页面里，不打断正在看的页面
 */
export async function leaveIfGone(client: QueryClient, error: unknown, stays = false) {
  const kind = spaceErrorOf(error)
  if (kind === 'role') client.invalidateQueries({ queryKey: spaceKeys.detail })
  if (kind !== 'gone') return false
  if (leaving) return true
  client.invalidateQueries({ queryKey: spaceKeys.list })
  if (stays) return true
  leaving = true
  try {
    await navigate('home')
    toastError(error)
  }
  finally {
    leaving = false
  }
  return true
}

/** 空间的写操作。meta 说明成功后要刷新什么 */
export function useSpaceMutation<Input, Result>(run: (spaces: SpaceService, input: Input) => Promise<Result>, meta: MutationMeta) {
  const { spaces } = useThingLinks()
  return useMutation({ mutationFn: (input: Input) => run(spaces, input), meta })
}

export interface SpaceForm { id?: string, name: string, address: string, remark: string }

/** 没有编号时是创建。返回空间的编号 */
export const useSaveSpace = () => useSpaceMutation(async (spaces, { id, name, address, remark }: SpaceForm) => {
  if (!id) return spaces.create(name, address, remark)
  await spaces.update(id, name, address, remark)
  return id
}, { refreshes: [spaceKeys.list, spaceKeys.detail] })

/** 空间已经不在了，刷新它的详情只会得到错误，所以只刷新列表 */
export const useExitSpace = () => useSpaceMutation((spaces, { id, action }: { id: string, action: 'leave' | 'delete' }) =>
  busy(spaces[action](id)), { refreshes: [spaceKeys.list] })

export const useSetAdmin = () => useSpaceMutation((spaces, { id, userId, admin }: { id: string, userId: string, admin: boolean }) =>
  busy(spaces.setAdmin(id, userId, admin)), { refreshes: [spaceKeys.detail] })

export const useRemoveMember = () => useSpaceMutation((spaces, { id, userId }: { id: string, userId: string }) =>
  busy(spaces.removeMember(id, userId)), { refreshes: [spaceKeys.list, spaceKeys.detail] })

export const useTransferSpace = () => useSpaceMutation((spaces, { id, userId }: { id: string, userId: string }) =>
  busy(spaces.transfer(id, userId)), { refreshes: [spaceKeys.list, spaceKeys.detail] })

/** 没有 roomId 时是新建 */
export const useSaveRoom = () => useSpaceMutation((spaces, { id, roomId, name }: { id: string, roomId?: string, name: string }): Promise<unknown> =>
  roomId ? spaces.renameRoom(id, roomId, name) : spaces.createRoom(id, name), { refreshes: [spaceKeys.detail, spaceKeys.favorites] })

export const useMoveRoom = () => useSpaceMutation((spaces, { id, roomId, index }: { id: string, roomId: string, index: number }) =>
  spaces.moveRoom(id, roomId, index), { refreshes: [spaceKeys.detail], awaitsRefresh: true })

export const useDeleteRoom = () => useSpaceMutation((spaces, { id, roomId }: { id: string, roomId: string }) =>
  busy(spaces.deleteRoom(id, roomId)), { refreshes: [spaceKeys.detail, spaceKeys.favorites] })
