import type { StateKind } from '@/components/tl-state-view/tl-state-view.vue'
import type { AppResource } from '@/core/generated/app-resources'
import { computed } from 'vue'
import { t } from '@/core/i18n'
import { useSession } from '@/core/session'
import { useAccess } from '@/features/access/queries'
import { toastError } from '@/ui/feedback'
import { stateKindOf } from '@/ui/load-state'

interface TabState { kind: StateKind, title?: string, message?: string, action?: string, run?: () => void }

const signIn = () => { uni.navigateTo({ url: '/pages-account/sign-in/index' }) }

/** 标签页显示内容之前的状态，全部通过后是 undefined。resources 有任意一个就能看，不传表示不受限制 */
export function useTabState(...resources: AppResource[]) {
  const store = useSession()
  const { access, isLoading, error, refetch } = useAccess()

  /** 已有结果时失败了界面不会变，所以要提示 */
  async function refresh() {
    const result = await refetch()
    if (result.error && access.value) toastError(result.error)
  }

  const state = computed<TabState | undefined>(() => {
    if (!store.session) return { kind: 'signed-out', message: t('home.signedOut.message'), action: t('auth.signIn.title'), run: signIn }
    if (!store.session.tenantId) return { kind: 'empty', title: t('tenant.none.title') }
    if (isLoading.value) return { kind: 'loading' }
    // 重新获取失败时继续用原来的权限，接口自己会检查
    if (!access.value) return { kind: stateKindOf(error.value), message: error.value?.message, action: t('common.retry'), run: refresh }
    if (resources.length && !resources.some(access.value.has)) return { kind: 'forbidden' }
    return undefined
  })

  return { state, access, refresh }
}
