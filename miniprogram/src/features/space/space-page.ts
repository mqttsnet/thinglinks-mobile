import type { SpaceAction } from '@/features/access/access'
import type { LoadState } from '@/ui/load-state'
import { computed } from 'vue'
import { useAccess } from '@/features/access/queries'
import { usePageParams } from '@/navigation'
import { useLoadState } from '@/ui/load-state'
import { guarded, permissionHintOf } from './permission'
import { useSpace } from './queries'
import { spaceRoleOf } from './role'

/**
 * 某个空间下的页面共用：从页面参数取空间编号，读取详情和我的权限。
 * state 有值时先显示它，没有值时 space 和 access 都已经就绪。
 * @param required 整个页面都要有的权限，入口已经拦过，这里防止角色中途被调整
 */
export function useSpacePage(required?: SpaceAction) {
  const params = usePageParams<'space/detail'>()
  const id = computed(() => params.value?.id ?? '')
  const spaceQuery = useSpace(id)
  const accessQuery = useAccess()
  const space = spaceQuery.data
  const access = accessQuery.data

  const role = computed(() => spaceRoleOf(space.value?.memberType))
  const check = (action: SpaceAction) => access.value?.check(action, role.value) ?? 'hidden'
  const guard = (action: SpaceAction, run: () => void) => computed(() => guarded(check(action), run))

  const denied = computed((): LoadState | undefined => {
    const permission = required ? check(required) : 'granted'
    return permission === 'granted' ? undefined : { kind: 'forbidden', message: permissionHintOf(permission) }
  })

  return { id, space, access, role, check, guard, state: useLoadState(accessQuery, spaceQuery, denied) }
}
