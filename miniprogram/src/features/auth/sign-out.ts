import { useMutation } from '@tanstack/vue-query'
import { thinglinks } from '@/client'
import { t } from '@/core/i18n'
import { busy, confirm } from '@/ui/feedback'

export function useSignOut() {
  const { mutate } = useMutation({ mutationFn: () => busy(thinglinks.auth.signOut()) })
  return async () => {
    if (await confirm(t('auth.signOut.confirm'), { danger: true })) mutate()
  }
}
