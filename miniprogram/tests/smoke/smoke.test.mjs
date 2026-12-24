import { afterEach, describe, expect, it } from 'vitest'
import { openMiniProgram } from './mini-program.mjs'
import { PLATFORMS } from './platforms.mjs'
import { CODE, createServer } from './server.mjs'

/**
 * 冒烟测试：用构建出来的产物走一遍最主要的流程，构建后用 `pnpm smoke` 运行。
 * 只看页面上的文字、弹窗和提示，不引用源码，所以重构以后不用改。
 */
describe.each(PLATFORMS)('$name', (platform) => {
  let app
  afterEach(() => {
    app.close()
    // 走完流程不应该有任何错误日志
    expect(app.errors).toEqual([])
    // 走过的每一屏，按钮、输入框、开关都要读得出来
    expect([...app.unreadable]).toEqual([])
  })

  async function signIn() {
    await app.see('登录后查看空间和设备')
    await app.tap('登录')
    await app.tap('同意并继续')
    await app.type('手机号', '13800000000')
    await app.tap('获取验证码')
    // 输满 6 位自动登录
    await app.type('验证码', CODE)
  }

  it('启动 → 同意隐私政策 → 手机号登录 → 选择企业 → 首页', async () => {
    const server = createServer({ mine: [] })
    app = openMiniProgram(platform, { server })
    await app.see('登录后查看空间和设备')
    // 没有同意以前不发请求
    expect(server.requests).toEqual([])

    await signIn()
    await app.see('还没有加入企业')
    await app.tap('选择企业')
    await app.tap('青禾农业')
    await app.see('青禾农业的空间')
    expect(app.dialogs).toEqual(['加入“青禾农业”？'])
  })

  it('关掉再打开不用重新登录，退出后要重新登录', async () => {
    const server = createServer({ mine: ['7'] })
    const storage = new Map()
    app = openMiniProgram(platform, { server, storage })
    await signIn()
    await app.see('示例企业的空间')
    app.close()

    app = openMiniProgram(platform, { server, storage })
    await app.see('示例企业的空间')
    await app.tap('我的')
    await app.see('小禾')
    await app.tap('退出登录')
    await app.see('登录后查看空间和设备')
  })

  it('标签栏按平台配置的顺序和名称显示，点了能切换', async () => {
    const menus = [{ code: 'mobile:device', name: '我的设备' }, { code: 'mobile:space', name: '场地' }, { code: 'mobile:home', name: '首页' }]
    app = openMiniProgram(platform, { server: createServer({ mine: ['7'], menus }) })
    await signIn()
    await app.see('示例企业的空间')
    expect(app.tabs()).toEqual(['我的设备', '首页', '我的'])
    await app.tap('我的设备')
    await app.see('还没有设备')
    await app.tap('我的')
    await app.tap('场地')
    await app.see('1 个空间')
    // 打开的页面也用改过的名称
    await app.seeTitle('场地')
  })

  it('切换成英文后马上生效，重新打开还是英文', async () => {
    const server = createServer({ mine: ['7'] })
    const storage = new Map()
    app = openMiniProgram(platform, { server, storage })
    await signIn()
    await app.see('示例企业的空间')
    await app.tap('我的')
    await app.tap('语言')
    await app.tap('English')
    await app.see('Sign out')
    expect(app.tabs()).toEqual(['Home', 'Devices', 'Me'])
    await app.seeTitle('Me')
    await app.tap('Home')
    await app.see('No devices in this space yet')
    await app.seeTitle('Home')
    app.close()

    app = openMiniProgram(platform, { server, storage })
    await app.see('No devices in this space yet')
  })

  it('我的 → 关于 → 开源许可 → 详情，点项目地址能复制', async () => {
    app = openMiniProgram(platform, { server: createServer({ mine: ['7'] }) })
    await app.see('登录后查看空间和设备')
    // 没有登录也能看
    await app.tap('我的')
    await app.tap('关于')
    await app.seeTitle('关于')
    await app.see('ThingLinks')
    await app.tap('开源许可')
    await app.seeTitle('开源许可')
    await app.tap('Pinia')
    await app.seeTitle('Pinia')
    await app.see('Permission is hereby granted, free of charge')
    await app.tap('项目地址')
    await app.seeToast('已复制')
    expect(app.copied).toEqual([expect.stringMatching(/^https:\/\/.*pinia/)])
  })

  it('每个页面都能打开，读屏都读得出来', async () => {
    const server = createServer({ mine: ['7', '8'], furnished: true })
    app = openMiniProgram(platform, { server })
    await signIn()
    await app.see('示例企业的空间')
    for (const route of app.routes) {
      const text = await app.visit(route, { id: 'space-7', room: 'room', device: 'gateway', type: 'terms', name: 'Pinia' })
      expect(text, route).not.toContain('加载失败')
    }
  })

  it('点别的企业的邀请链接：登录后先切换企业，再打开邀请', async () => {
    const link = JSON.stringify({ scene: 'spaceInvitation', tenantId: '8', token: 'invitation' })
    app = openMiniProgram(platform, { server: createServer({ mine: ['7', '8'] }), link })
    await signIn()
    await app.see('加入空间')
    await app.see('泵房')
    expect(app.dialogs).toEqual(['这个空间属于“青禾农业”，要先切换到这家企业'])
  })

  it('点通知链接：还不能确认是不是本人的，说明原因，留在原来的企业', async () => {
    app = openMiniProgram(platform, { server: createServer({ mine: ['7', '8'] }), link: 'thinglinks://notice?v=1&id=91&tenantId=8&type=alarm' })
    await signIn()
    await app.seeToast('消息功能即将支持')
    await app.see('示例企业的空间')
  })
})
