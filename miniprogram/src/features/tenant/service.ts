import type { Session } from '@/core/api-client'
import type { ServiceContext } from '@/core/service'
import { sessionOf } from '@/core/service'

/** 我所在的企业 */
export interface Tenant { id: string, name: string, isDefault?: boolean | null, state?: boolean | null, employeeState?: boolean | null }
/** 允许自助加入的企业 */
export interface JoinableTenant { id: string, name: string, abbreviation?: string | null, describe?: string | null }

/** 企业被停用，或者我在企业里被停用时不能进入 */
export const isAvailable = (tenant: Tenant) => tenant.state !== false && tenant.employeeState !== false

/** 服务端称“租户”，界面统一叫“企业”。这些接口在还没有企业时也能用。 */
export function createTenantService({ request, store }: ServiceContext) {
  /** 切换企业会换一组新的令牌 */
  const enter = async (id: string) => store.set(sessionOf(await request<Session>('PUT', '/oauth/anyone/switchTenantAndOrg', { query: { tenantId: id } })))

  return {
    enter,
    mine: async () => (await request<{ tenantList?: Tenant[] | null }>('GET', '/oauth/anyone/findCompanyDept')).tenantList ?? [],
    joinable: (keyword?: string) => request<JoinableTenant[]>('GET', '/system/anyone/joinableTenants', { query: { keyword: keyword?.trim() || undefined } }),

    /** 加入后直接进入这家企业。第一次加入的企业由服务端设为默认 */
    async join(id: string) {
      await request('POST', '/base/anyone/joinTenant', { query: { tenantId: id } })
      await enter(id)
    },

    /** 下次登录直接进入的企业 */
    setDefault: (id: string) => request<unknown>('PUT', '/base/anyone/updateDefaultTenant', { query: { tenantId: id } }),
  }
}
