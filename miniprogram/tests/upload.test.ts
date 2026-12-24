import { expect, it, vi } from 'vitest'

interface Options { env?: string, values: Record<string, string>, version: string, exists: (path: string) => boolean, read: (path: string) => string }
const { planUpload, describeCommand } = await vi.importActual<{
  planUpload: (name: string, options: Options) => string[][]
  describeCommand: (command: string[]) => string
}>('../scripts/upload.mjs')

const VALUES = { TL_WEIXIN_APPID: 'wx1', TL_ALIPAY_APPID: '2021', TL_DOUYIN_APPID: 'tt1' }
const plan = (name: string, options: Partial<Options> = {}) => planUpload(name, { env: 'prod', values: VALUES, version: '1.2.0', exists: () => true, read: () => 'secret\n', ...options })

it('缺少的配置一次全部列出来，开发环境的包不能上传', () => {
  expect(() => plan('weixin', { env: undefined, values: {}, exists: () => false })).toThrow(/TL_ENV[\s\S]*TL_WEIXIN_APPID[\s\S]*keys\/weixin\.key/)
  expect(() => plan('weixin', { env: 'dev' })).toThrow('不能上传')
  expect(() => plan('qq')).toThrow('weixin、alipay、douyin')
})

it('版本号和密钥路径传给各平台的工具，测试和正式用不同的机器人', () => {
  expect(plan('weixin')[0]).toEqual(expect.arrayContaining(['--uv', '1.2.0', '--pkp', 'keys/weixin.key', '-r', '1']))
  expect(plan('weixin', { env: 'test' })[0]).toEqual(expect.arrayContaining(['-r', '2']))
  expect(plan('alipay', { values: { ...VALUES, TL_ALIPAY_UPLOAD_KEY: '/secure/a.json' } })[0]).toEqual(expect.arrayContaining(['--version', '1.2.0', '--identity-key-path', '/secure/a.json']))
})

it('显示命令时不露出令牌', () => {
  const commands = plan('douyin')
  expect(commands[0]).toContain('secret')
  expect(commands.map(describeCommand).join('\n')).not.toContain('secret')
})
