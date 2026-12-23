import type { MaybeRefOrGetter } from 'vue'
import { useMutation, useQuery, useQueryClient } from '@tanstack/vue-query'
import { toValue, watch } from 'vue'
import { thinglinks } from '@/client'
import { useQueryScope } from '@/core/query-scope'
import { busy, toastError } from '@/ui/feedback'
import { spaceErrorOf } from './errors'

const SPACES = 'spaces'
const SPACE = 'space'

/** 不在这个空间了就回空间列表，身份不够就刷新详情，都显示服务端的提示 */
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
  return useQuery({ queryKey: [SPACES, scope], queryFn: () => thinglinks.spaces.mine(), enabled: () => !!scope.value.tenantId && allowed() })
}

export function useSpace(id: MaybeRefOrGetter<string | undefined>) {
  const scope = useQueryScope()
  const onError = useSpaceErrorHandler()
  const query = useQuery({
    queryKey: [SPACE, scope, () => toValue(id)],
    queryFn: () => thinglinks.spaces.detail(toValue(id)!),
    enabled: () => !!scope.value.tenantId && !!toValue(id),
  })
  watch(query.error, (error) => {
    if (spaceErrorOf(error) === 'gone') onError(error!)
  })
  return query
}

/** @param changed 成功后要刷新的内容 */
function useSpaceMutation<Input, Result>(mutationFn: (input: Input) => Promise<Result>, changed: string[]) {
  const client = useQueryClient()
  return useMutation({
    mutationFn,
    onSuccess: () => changed.forEach(key => client.invalidateQueries({ queryKey: [key] })),
    onError: useSpaceErrorHandler(),
  })
}

export interface SpaceForm { name: string, address: string, remark: string }

/** 没有编号时是创建 */
export const useSaveSpace = (id: MaybeRefOrGetter<string | undefined>) => useSpaceMutation<SpaceForm, unknown>(({ name, address, remark }) => {
  const space = toValue(id)
  return space ? thinglinks.spaces.update(space, name, address, remark) : thinglinks.spaces.create(name, address, remark)
}, [SPACES, SPACE])

export const useExitSpace = () => useSpaceMutation(({ id, action }: { id: string, action: 'leave' | 'delete' }) => busy(thinglinks.spaces[action](id)), [SPACES])

export const useSetAdmin = () => useSpaceMutation(({ id, userId, admin }: { id: string, userId: string, admin: boolean }) => busy(thinglinks.spaces.setAdmin(id, userId, admin)), [SPACE])

export const useRemoveMember = () => useSpaceMutation(({ id, userId }: { id: string, userId: string }) => busy(thinglinks.spaces.removeMember(id, userId)), [SPACES, SPACE])

export const useInvite = () => useSpaceMutation(({ id, admin, minutes }: { id: string, admin: boolean, minutes: number }) => thinglinks.spaces.invite(id, admin, minutes), [])

export const useAcceptInvitation = () => useSpaceMutation((token: string) => thinglinks.spaces.acceptInvitation(token), [SPACES])
