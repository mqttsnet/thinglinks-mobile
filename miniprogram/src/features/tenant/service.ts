import type { CancelSignal } from '@/core/abort'
import type { Session } from '@/core/api-client'
import type { ServiceContext } from '@/core/service'
import { sessionOf } from '@/core/service'

/** 我所在的企业 */
export interface Tenant { id: string, name: string, isDefault?: boolean | null, state?: boolean | null, employeeState?: boolean | null }
/** 允许自助加入的企业 */
export interface JoinableTenant { id: string, name: string, abbreviation?: string | null, describe?: string | null }

/** 企业被停用，或者我在企业里被停用时不能进入 */
export const isAvailable = (tenant: Tenant) => tenant.state !== false && tenant.employeeState !== false

/**
 * 要进入一家企业还差哪一步：
 * - none：就是当前企业
 * - switch：已经在这家企业，切换过去就行
 * - disabled：企业被停用，或者我在企业里被停用
 * - join：还没有加入。能不能自助加入由服务端判断，不允许时会返回原因
 */
export type TenantStep = 'none' | 'switch' | 'disabled' | 'join'
/** 查不到名称时 name 为空 */
export interface TenantEntry { id: string, step: TenantStep, name?: string }

/** 规则由 contracts/cases/tenant-entry.json 约束 */
export function tenantEntryOf(id: string, current: string | null | undefined, mine: Tenant[], joinable: JoinableTenant[]): TenantEntry {
  const tenant = mine.find(item => item.id === id)
  const stepOf = (): TenantStep => {
    if (id === current) return 'none'
    if (!tenant) return 'join'
    return isAvailable(tenant) ? 'switch' : 'disabled'
  }
  return { id, step: stepOf(), name: (tenant ?? joinable.find(item => item.id === id))?.name }
}

/** 服务端称“租户”，界面统一叫“企业”。这些接口在还没有企业时也能用。 */
export function createTenantService({ request, store }: ServiceContext) {
  /** 切换企业会换一组新的令牌 */
  async function enter(id: string) {
    const next = await request<Session>('PUT', '/oauth/anyone/switchTenantAndOrg', { query: { tenantId: id } })
    // 等待时已经退出的，不能又变成已登录
    if (store.get()) store.set(sessionOf(next))
  }

  const mine = async (signal?: CancelSignal) => (await request<{ tenantList?: Tenant[] | null }>('GET', '/oauth/anyone/findCompanyDept', { signal })).tenantList ?? []
  const joinable = (keyword?: string, signal?: CancelSignal) => request<JoinableTenant[]>('GET', '/system/anyone/joinableTenants', { query: { keyword: keyword?.trim() || undefined }, signal })

  return {
    enter,
    mine,
    joinable,

    /** 扫到其他企业的邀请时，先看要不要加入或切换 */
    async entryTo(id: string) {
      const tenants = await mine()
      // 自助加入的列表有数量上限，只用来查名称
      return tenantEntryOf(id, store.get()?.tenantId, tenants, tenants.some(tenant => tenant.id === id) ? [] : await joinable())
    },

    /** 加入后直接进入这家企业。第一次加入的企业由服务端设为默认 */
    async join(id: string) {
      await request('POST', '/base/anyone/joinTenant', { query: { tenantId: id } })
      await enter(id)
    },

    /** 下次登录直接进入的企业 */
    setDefault: (id: string) => request<unknown>('PUT', '/base/anyone/updateDefaultTenant', { query: { tenantId: id } }),
  }
}
