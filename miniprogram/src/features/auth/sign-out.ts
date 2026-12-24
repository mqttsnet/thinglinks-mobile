import { useMutation } from '@tanstack/vue-query'
import { t } from '@/core/i18n'
import { useThingLinks } from '@/thinglinks'
import { busy, confirm } from '@/ui/feedback'

export function useSignOut() {
  const { auth } = useThingLinks()
  const { mutate } = useMutation({ mutationFn: () => busy(auth.signOut()) })
  return async () => {
    if (await confirm(t('auth.signOut.confirm'), { danger: true })) mutate()
  }
}
