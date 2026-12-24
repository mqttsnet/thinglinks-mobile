import { appConfig } from '@/config'
import { t } from '@/core/i18n'
import { navigate } from '@/navigation'
import { toast } from '@/ui/feedback'

export type AgreementType = keyof typeof appConfig.agreements

/** 打开用户协议或隐私政策。只传类型，不把网址放进页面地址，避免被拿来打开别的网站 */
export function openAgreement(type: AgreementType) {
  if (!appConfig.agreements[type]) toast(t('privacy.missing'))
  else navigate('account/agreement', { type })
}
