import type { LoadState } from '@/ui/load-state'
import type { SpaceAction } from '@/features/access/access'
import { onLoad } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { useAccess } from '@/features/access/queries'
import { loadStateOf } from '@/ui/load-state'
import { permissionHintOf } from './permission'
import { useSpace } from './queries'
import { spaceRoleOf } from './role'

/**
 * 某个空间下的页面共用：从页面参数取空间编号，读取详情和我的权限。
 * state 有值时先显示它，没有值时 space 和 access 都已经就绪。
 * @param required 整个页面都要有的权限，入口已经拦过，这里防止角色中途被调整
 */
export function useSpacePage(required?: SpaceAction) {
  const id = ref('')
  /** 其他页面参数，例如房间和设备 */
  const params = ref<Record<string, string | undefined>>({})
  onLoad((query) => {
    params.value = query ?? {}
    id.value = query?.id ?? ''
  })

  const { data: space, error, refetch } = useSpace(id)
  const { access, error: accessError, refetch: refetchAccess } = useAccess()

  const role = computed(() => spaceRoleOf(space.value?.memberType))
  const check = (action: SpaceAction) => access.value?.check(action, role.value) ?? 'hidden'

  const state = computed<LoadState | undefined>(() => {
    const loading = loadStateOf({ data: access.value, error: accessError.value, retry: refetchAccess })
      ?? loadStateOf({ data: space.value, error: error.value, retry: refetch })
    if (loading || !required) return loading
    const permission = check(required)
    return permission === 'granted' ? undefined : { kind: 'forbidden', message: permissionHintOf(permission) }
  })

  return { id, params, space, access, role, check, state }
}
