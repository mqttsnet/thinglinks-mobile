/** 模拟服务：数据放在内存里，不监听端口，也不访问真实服务。只有冒烟测试用到的接口 */

const TENANTS = { 7: '示例企业', 8: '青禾农业' }
export const CODE = '123456'

class Refusal {
  constructor(code, msg, status = 200) {
    Object.assign(this, { code, msg, status })
  }
}

/** 平台配置的菜单，没有改过名称和顺序 */
const MENUS = [{ code: 'mobile:home', name: '首页' }, { code: 'mobile:device', name: '设备' }, { code: 'mobile:space', name: '空间' }]

const ACTIONS = ['add', 'edit', 'claim', 'bind', 'unbind', 'member'].map(action => `mobile:space:${action}`)
/** 一个空间里的内容 */
const CONTENTS = {
  members: [{ userId: '1', nickName: '小禾', memberType: 2 }, { userId: '2', nickName: '站长', memberType: 1 }],
  rooms: [{ id: 'room', roomName: '泵房' }],
  devices: [
    { deviceIdentification: 'gateway', deviceName: '网关', nodeType: 1, connectStatus: 1, roomId: 'room', productName: '边缘网关' },
    { deviceIdentification: 'pump', deviceName: '水泵', nodeType: 2, connectStatus: 2, followsGateway: true, gatewayIdentification: 'gateway' },
  ],
}

/**
 * @param options.mine 登录的人在哪些企业里，第一家是默认企业
 * @param options.menus 平台配置的菜单，也决定有哪些权限
 * @param options.furnished 有全部权限，空间里有房间、设备、成员和邀请
 */
export function createServer({ mine, menus = MENUS, furnished = false }) {
  const joined = [...mine]
  /** 登录后所在的企业，还没有加入时是 null */
  let tenantId = joined[0] ?? null
  let token
  const signedIn = () => {
    token = `token-${tenantId}`
    return { token, refreshToken: 'refresh', tenantId }
  }
  const nameOf = id => TENANTS[id]
  const spaceOf = () => ({ id: `space-${tenantId}`, spaceName: `${nameOf(tenantId)}的空间`, memberType: 2, memberCount: 1, deviceCount: 0 })
  const contents = furnished ? CONTENTS : { members: [], rooms: [], devices: [] }

  const routes = {
    'GET /oauth/anyTenant/loginOptions': () => ({ socialApps: [] }),
    'GET /oauth/anyTenant/sendSmsCode': () => true,
    'POST /oauth/anyTenant/login': ({ body }) => body.code === CODE ? signedIn() : new Refusal(-9, '验证码不正确'),
    'POST /oauth/anyUser/logout': () => true,
    'GET /oauth/anyone/findCompanyDept': () => ({ tenantList: joined.map((id, index) => ({ id, name: nameOf(id), isDefault: !index, state: true, employeeState: true })) }),
    'GET /oauth/anyone/getUserInfoById': () => ({ id: '1', nickName: '小禾', mobile: '13800000000' }),
    'GET /system/anyone/joinableTenants': () => Object.keys(TENANTS).filter(id => !joined.includes(id)).map(id => ({ id, name: nameOf(id) })),
    'POST /base/anyone/joinTenant': ({ query }) => joined.push(query.tenantId) > 0,
    'PUT /oauth/anyone/switchTenantAndOrg': ({ query }) => {
      if (!joined.includes(query.tenantId)) return new Refusal(400, '你不在这家企业')
      tenantId = query.tenantId
      return signedIn()
    },
    'GET /mobile/anyone/bootstrap': () => ({ resources: [...menus.map(({ code }) => code), ...furnished ? ACTIONS : []] }),
    'GET /oauth/anyone/visible/resource': () => ({ routerList: menus }),
    'GET /mobile/space': () => [spaceOf()],
    'GET /mobile/anyone/spaceInvitation': () => ({ spaceName: '泵房', inviterNickName: '站长', memberType: 0, expireTime: '2099-01-01 00:00:00' }),
    'GET /mobile/space/:id': () => ({ ...spaceOf(), ...contents }),
    'GET /mobile/space/:id/favorites': () => contents.devices.slice(0, 1),
    'GET /mobile/space/:id/invitations': () => [{ id: '1', memberType: 0, inviterNickName: '小禾', expireTime: '2099-01-01 00:00:00' }],
    'GET /mobile/space/:id/bindable-devices': () => ({ total: '1', records: [{ deviceIdentification: 'new', deviceName: '新设备' }] }),
    'GET /mobile/space/:id/devices/gateway/children': () => contents.devices.slice(1),
  }

  /** 收到过的请求，例如 GET /mobile/space */
  const requests = []

  /** headers 的名称都是小写 */
  function answer({ method, url, headers, body }) {
    const path = url.replace(/^https?:\/\/[^/]+\/api/, '')
    requests.push(`${method} ${path}`)
    const [pathname, search = ''] = path.split('?')
    // 登录以前的接口不要求登录，其他的必须带上当前的令牌
    if (!pathname.includes('/anyTenant/') && (!token || headers.token !== token)) return new Refusal(40001, '登录已失效', 401)
    const route = routes[`${method} ${pathname}`] ?? routes[`${method} ${pathname.replace(/space-\w+/, ':id')}`]
    if (!route) throw new Error(`模拟服务没有这个接口：${method} ${pathname}`)
    return route({ query: Object.fromEntries(new URLSearchParams(search)), body })
  }

  return {
    requests,
    handle(request) {
      const data = answer(request)
      return data instanceof Refusal
        ? { status: data.status, body: { code: data.code, msg: data.msg } }
        : { status: 200, body: { code: 0, data } }
    },
  }
}
