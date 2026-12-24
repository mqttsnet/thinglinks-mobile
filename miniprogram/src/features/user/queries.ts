import { queryOptions } from '@tanstack/vue-query'
import { useScopedQuery } from '@/scoped-query'

export const useMe = () => useScopedQuery(({ thinglinks, user }) => queryOptions({
  queryKey: ['me', user],
  queryFn: ({ signal }) => thinglinks.users.me(signal),
  enabled: user.signedIn,
}))

export const maskMobile = (mobile: string) => mobile.replace(/^(\d{3})\d+(\d{4})$/, '$1****$2')
