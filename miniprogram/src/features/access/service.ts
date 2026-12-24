import type { Access } from './access'
import type { CancelSignal } from '@/core/api-client'
import type { ServiceContext } from '@/core/service'
import type { Router } from '@/features/menu/menus'
import { ApiError } from '@/core/api-client'
import { APPLICATION_ID } from '@/core/generated/app-resources'
import { menusOf } from '@/features/menu/menus'
import { createAccess } from './access'

export function createAccessService({ request }: ServiceContext) {
  /** 有权限的资源编码，和网关放行接口用的是同一份 */
  const resources = async (signal?: CancelSignal) => (await request<{ resources: string[] }>('GET', '/mobile/anyone/bootstrap', { signal })).resources

  const routers = async (signal?: CancelSignal) =>
    (await request<{ routerList?: Router[] | null }>('GET', '/oauth/anyone/visible/resource', { query: { applicationId: APPLICATION_ID }, signal })).routerList ?? []

  return {
    resources,
    routers,

    async load(signal?: CancelSignal): Promise<Access> {
      const [codes, configured] = await Promise.all([
        resources(signal),
        // 菜单配置只影响名称和顺序，取不到时用自带的，不能让用户进不去
        routers(signal).catch((error: unknown) => {
          if (error instanceof ApiError) return undefined
          throw error
        }),
      ])
      return createAccess(codes, menusOf(configured, codes))
    },
  }
}
