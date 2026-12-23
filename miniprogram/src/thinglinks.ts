import type { ServiceContext } from '@/core/service'
import { createAccessService } from '@/features/access/service'
import { createAuthService } from '@/features/auth/service'
import { createSpaceService } from '@/features/space/service'
import { createTenantService } from '@/features/tenant/service'
import { createUserService } from '@/features/user/service'

/** 与 app/shared 的 ThingLinks 对应：全部业务接口的入口 */
export const createThingLinks = (context: ServiceContext) => ({
  access: createAccessService(context),
  auth: createAuthService(context),
  tenants: createTenantService(context),
  users: createUserService(context),
  spaces: createSpaceService(context),
})
