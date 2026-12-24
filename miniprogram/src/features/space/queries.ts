import type { MaybeRefOrGetter, Ref } from 'vue'
import type { CancelSignal } from '@/core/api-client'
import { useMutation, useQuery, useQueryClient } from '@tanstack/vue-query'
import { toValue, watch } from 'vue'
import { thinglinks } from '@/client'
import { useQueryScope } from '@/core/query-scope'
import { busy, toastError } from '@/ui/feedback'
import { spaceErrorOf } from './errors'

export const SPACES = 'spaces'
export const SPACE = 'space'
export const FAVORITES = 'space-favorites'
export const CHILDREN = 'space-children'
export const INVITATIONS = 'space-invitations'

/** 不在这个空间了就回首页，身份不够就刷新详情，都显示服务端的提示 */
function useSpaceErrorHandler() {
  const client = useQueryClient()
  return async (error: Error) => {
    const kind = spaceErrorOf(error)
    if (kind === 'role') client.invalidateQueries({ queryKey: [SPACE] })
    if (kind === 'gone') {
      client.invalidateQueries({ queryKey: [SPACES] })
      await uni.switchTab({ url: '/pages/home/index' })
    }
    toastError(error)
  }
}

/** @param allowed 有没有权限看空间，没有就不请求 */
export function useSpaces(allowed: () => boolean) {
  const scope = useQueryScope()
  return useQuery({ queryKey: [SPACES, scope], queryFn: ({ signal }) => thinglinks.spaces.mine(signal), enabled: () => !!scope.value.tenantId && allowed() })
}

/** 查询失败时的处理：不在这个空间了就离开，身份不够就刷新详情。其他错误由页面显示 */
export function useSpaceQueryErrors(error: Ref<Error | null>, onHome = false) {
  const client = useQueryClient()
  const onError = useSpaceErrorHandler()
  watch(error, (value) => {
    const kind = spaceErrorOf(value)
    if (kind === 'role') client.invalidateQueries({ queryKey: [SPACE] })
    if (kind !== 'gone') return
    if (onHome) client.invalidateQueries({ queryKey: [SPACES] })
    else onError(value!)
  })
}

export interface SpaceQueryOptions {
  enabled?: () => boolean
  /** 同一个空间下再区分是哪一份，例如哪台网关 */
  part?: () => string | undefined
  /** 首页一直留在后台，它显示的空间没有了，只刷新空间列表换一个，不能打断别的页面 */
  onHome?: boolean
}

/** 某个空间下的数据 */
export function useSpaceQuery<Result>(key: string, id: MaybeRefOrGetter<string | undefined>, load: (id: string, signal: CancelSignal) => Promise<Result>, { enabled = () => true, part, onHome }: SpaceQueryOptions = {}) {
  const scope = useQueryScope()
  const query = useQuery({
    queryKey: [key, scope, () => toValue(id), ...(part ? [part] : [])],
    queryFn: ({ signal }) => load(toValue(id)!, signal),
    enabled: () => !!scope.value.tenantId && !!toValue(id) && enabled(),
  })
  useSpaceQueryErrors(query.error, onHome)
  return query
}

export const useSpace = (id: MaybeRefOrGetter<string | undefined>, options?: SpaceQueryOptions) => useSpaceQuery(SPACE, id, thinglinks.spaces.detail, options)

/**
 * @param changed 成功后要刷新的内容
 * @param settle 等刷新完才算完成
 */
export function useSpaceMutation<Input, Result>(mutationFn: (input: Input) => Promise<Result>, changed: string[], settle = false) {
  const client = useQueryClient()
  return useMutation({
    mutationFn,
    onSuccess: () => {
      const refreshed = Promise.all(changed.map(key => client.invalidateQueries({ queryKey: [key] })))
      return settle ? refreshed : undefined
    },
    onError: useSpaceErrorHandler(),
  })
}

export interface SpaceForm { name: string, address: string, remark: string }

/** 没有编号时是创建 */
export const useSaveSpace = (id: MaybeRefOrGetter<string | undefined>) => useSpaceMutation<SpaceForm, unknown>(({ name, address, remark }) => {
  const space = toValue(id)
  return space ? thinglinks.spaces.update(space, name, address, remark) : thinglinks.spaces.create(name, address, remark)
}, [SPACES, SPACE])

// 空间已经不在了，刷新它的详情只会得到错误，所以只刷新列表
export const useExitSpace = () => useSpaceMutation(({ id, action }: { id: string, action: 'leave' | 'delete' }) => busy(thinglinks.spaces[action](id)), [SPACES])

export const useSetAdmin = () => useSpaceMutation(({ id, userId, admin }: { id: string, userId: string, admin: boolean }) => busy(thinglinks.spaces.setAdmin(id, userId, admin)), [SPACE])

export const useRemoveMember = () => useSpaceMutation(({ id, userId }: { id: string, userId: string }) => busy(thinglinks.spaces.removeMember(id, userId)), [SPACES, SPACE])

export const useTransferSpace = () => useSpaceMutation(({ id, userId }: { id: string, userId: string }) => busy(thinglinks.spaces.transfer(id, userId)), [SPACES, SPACE])

/** 没有 roomId 时是新建 */
export const useSaveRoom = () => useSpaceMutation<{ id: string, roomId?: string, name: string }, unknown>(({ id, roomId, name }) =>
  roomId ? thinglinks.spaces.renameRoom(id, roomId, name) : thinglinks.spaces.createRoom(id, name), [SPACE, FAVORITES])

/** 等详情刷新完才算完成，这样界面可以一直显示新顺序，不会跳回去再跳过来 */
export const useMoveRoom = () => useSpaceMutation(({ id, roomId, index }: { id: string, roomId: string, index: number }) => thinglinks.spaces.moveRoom(id, roomId, index), [SPACE], true)

export const useDeleteRoom = () => useSpaceMutation(({ id, roomId }: { id: string, roomId: string }) => busy(thinglinks.spaces.deleteRoom(id, roomId)), [SPACE, FAVORITES])
