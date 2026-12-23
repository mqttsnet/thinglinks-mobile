import type { SpaceSummary } from './service'
import { defineStore } from 'pinia'
import { ref, watch } from 'vue'
import { t } from '@/core/i18n'
import { useSession } from '@/core/session'

/** 首页显示哪个空间：没有选过，或者选过的已经不在列表里，用第一个 */
export const homeSpaceOf = <Space extends Pick<SpaceSummary, 'id'>>(spaces: Space[], saved: string | undefined): Space | undefined =>
  spaces.find(({ id }) => id === saved) ?? spaces[0]

/** 我选的首页空间，存在本机，每家企业各记一个 */
export const useHomeSpace = defineStore('home-space', () => {
  const session = useSession()
  const keyOf = (tenantId: string) => `homeSpace.${tenantId}`
  const saved = ref<string>()

  watch(() => session.session?.tenantId, (tenantId) => {
    saved.value = tenantId ? uni.getStorageSync(keyOf(tenantId)) || undefined : undefined
  }, { immediate: true, flush: 'sync' })

  function show(id: string) {
    const tenantId = session.session?.tenantId
    if (!tenantId) return
    saved.value = id
    uni.setStorageSync(keyOf(tenantId), id)
  }

  return { saved, show }
})

export type HomeMenuItem = { text: string } & ({ type: 'space', id: string } | { type: 'all-spaces' | 'manage-spaces' | 'switch-tenant' })

/** 微信的底部菜单最多 6 项 */
const MAX_ITEMS = 6
const SPACES_WHEN_FULL = 4

/** 点首页的空间名称后的菜单。放不下时只列前几个空间，其余到空间列表里看 */
export function homeMenuOf(spaces: Pick<SpaceSummary, 'id' | 'spaceName'>[], current: string | undefined, canManage: boolean): HomeMenuItem[] {
  const list = spaces.map(({ id, spaceName }): HomeMenuItem => ({ type: 'space', id, text: id === current ? t('home.space.current', spaceName) : spaceName }))
  const switchTenant: HomeMenuItem = { type: 'switch-tenant', text: t('home.switchTenant') }
  const all = [...list, ...(canManage ? [{ type: 'manage-spaces' as const, text: t('home.manageSpaces') }] : []), switchTenant]
  return all.length <= MAX_ITEMS ? all : [...list.slice(0, SPACES_WHEN_FULL), { type: 'all-spaces', text: t('home.allSpaces') }, switchTenant]
}
