import { appConfig } from '@/config'
import { t } from '@/core/i18n'

/** 版本号，开发和测试环境带上环境名 */
export const versionText = () => t(({ dev: 'environment.dev', test: 'environment.test', prod: 'about.version' } as const)[appConfig.environment], appConfig.version)
