type SpacePage = 'list' | 'detail' | 'form' | 'favorites' | 'rooms' | 'room' | 'members' | 'transfer' | 'device' | 'device-form' | 'bind' | 'invite' | 'join'

export function openSpacePage(page: SpacePage, params: Record<string, string> = {}) {
  const query = Object.entries(params).map(([name, value]) => `${name}=${encodeURIComponent(value)}`).join('&')
  uni.navigateTo({ url: `/pages-space/${page}/index${query && `?${query}`}` })
}
