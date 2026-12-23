import { computed } from 'vue'
import { useSession } from './session'

/** 查询键都要带上它：登录态或企业变了，键就跟着变，main.ts 同时清空缓存，不会读到上一个用户或企业的数据 */
export function useQueryScope() {
  const store = useSession()
  return computed(() => ({ signedIn: !!store.session, tenantId: store.session?.tenantId }))
}
