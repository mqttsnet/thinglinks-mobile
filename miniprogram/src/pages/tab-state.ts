import type { AppResource } from '@/core/generated/app-resources'
import type { LoadState } from '@/ui/load-state'
import { computed } from 'vue'
import { t } from '@/core/i18n'
import { useSession } from '@/core/session'
import { useAccess } from '@/features/access/queries'
import { navigate } from '@/navigation'
import { toastError } from '@/ui/feedback'
import { loadStateOf } from '@/ui/load-state'

/** 标签页显示内容之前的状态，全部通过后是 undefined。resources 有任意一个就能看，不传表示不受限制 */
export function useTabState(...resources: AppResource[]) {
  const store = useSession()
  const { data: access, error, refetch } = useAccess()

  /** 已有结果时失败了界面不会变，所以要提示 */
  async function refresh() {
    const result = await refetch()
    if (result.error && access.value) toastError(result.error)
  }

  const state = computed<LoadState | undefined>(() => {
    if (!store.session) return { kind: 'signed-out', message: t('home.signedOut.message'), action: t('auth.signIn.title'), run: () => navigate('account/sign-in') }
    if (!store.session.tenantId) return { kind: 'empty', title: t('tenant.none.title') }
    // 重新获取失败时继续用原来的权限，接口自己会检查
    const loading = loadStateOf({ data: access, error, refetch: refresh })
    return loading ?? (resources.length && !resources.some(access.value!.has) ? { kind: 'forbidden' } : undefined)
  })

  return { state, access, refresh }
}
