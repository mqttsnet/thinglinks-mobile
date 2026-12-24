import { useQuery } from '@tanstack/vue-query'
import { thinglinks } from '@/client'
import { useQueryScope } from '@/core/query-scope'

export function useMe() {
  const scope = useQueryScope()
  return useQuery({ queryKey: ['me', scope], queryFn: ({ signal }) => thinglinks.users.me(signal), enabled: () => scope.value.signedIn })
}

export const maskMobile = (mobile: string) => mobile.replace(/^(\d{3})\d+(\d{4})$/, '$1****$2')
