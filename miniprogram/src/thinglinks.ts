import type { ApiClient } from '@/core/api-client'
import type { ServiceContext } from '@/core/service'
import type { NotificationCheck, NotificationConfirmer, NotificationTarget } from '@/features/open/notification-target'
import { createAccessService } from '@/features/access/service'
import { createAuthService } from '@/features/auth/service'
import { createDictService } from '@/features/dict/service'
import { createParameterService } from '@/features/parameter/service'
import { createSpaceService } from '@/features/space/service'
import { createTenantService } from '@/features/tenant/service'
import { createUserService } from '@/features/user/service'

/** 还没有接入的能力，不传就自动停用 */
export interface PlatformServices {
  /** 怎么确认通知是不是本人的 */
  notifications?: NotificationConfirmer
}

/** 与 app/shared 的 ThingLinks 对应：全部业务接口的入口 */
export const createThingLinks = (context: ServiceContext, { notifications }: PlatformServices = {}) => ({
  access: createAccessService(context),
  auth: createAuthService(context),
  dicts: createDictService(context),
  parameters: createParameterService(context),
  tenants: createTenantService(context),
  users: createUserService(context),
  spaces: createSpaceService(context),
  /** 上传和下载，令牌刷新和错误处理与普通请求相同 */
  files: { upload: context.request.upload, download: context.request.download } satisfies Partial<ApiClient>,

  /** 暂存的通知走到 confirm 这一步时调用 */
  async checkNotification(target: NotificationTarget): Promise<NotificationCheck> {
    if (!notifications) return 'unsupported'
    return await notifications(target) ? 'mine' : 'not-mine'
  },
})
