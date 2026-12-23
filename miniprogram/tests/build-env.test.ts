import { afterEach, expect, it, vi } from 'vitest'
import prodTemplate from '../env/.env.prod?raw'
import testTemplate from '../env/.env.test?raw'

// 构建脚本用到 Node 的类型，项目里没有，所以不直接 import，避免类型检查报错
const { loadBuildEnv, problemsOf } = await vi.importActual<{
  loadBuildEnv: () => Record<string, string>
  problemsOf: (code: string, values: Record<string, string>) => string[]
}>('../scripts/build-env')
const { default: manifest } = await vi.importActual<{ default: Record<string, unknown> }>('../manifest.config')

const COMPLETE = {
  VITE_BASE_URL: 'https://iot.example.com/api',
  VITE_CLIENT_ID: 'thinglinks_mobile',
  VITE_TERMS_URL: 'https://www.example.com/terms.html',
  VITE_PRIVACY_URL: 'https://www.example.com/privacy.html',
}

afterEach(() => vi.unstubAllEnvs())

it('开发环境不需要任何本机配置', () => {
  expect(problemsOf('dev', {})).toEqual([])
})

it('测试环境只要求能连上服务，协议地址可以不填', () => {
  expect(problemsOf('test', { VITE_CLIENT_ID: 'a' })).toEqual(['缺少服务地址，请在 env/.env.test.local 里填写 VITE_BASE_URL'])
  expect(problemsOf('test', { VITE_CLIENT_ID: 'a', VITE_BASE_URL: 'http://test.example.com' })).toEqual([])
})

it('正式环境缺少的一次全部列出来', () => {
  expect(problemsOf('prod', COMPLETE)).toEqual([])
  expect(problemsOf('prod', { VITE_CLIENT_ID: 'a', VITE_BASE_URL: ' ' })).toEqual([
    '缺少服务地址，请在 env/.env.prod.local 里填写 VITE_BASE_URL',
    '缺少用户协议地址，请在 env/.env.prod.local 里填写 VITE_TERMS_URL',
    '缺少隐私政策地址，请在 env/.env.prod.local 里填写 VITE_PRIVACY_URL',
  ])
})

it('正式环境的地址必须是 https', () => {
  expect(problemsOf('prod', { ...COMPLETE, VITE_BASE_URL: 'http://iot.example.com' })).toEqual(['服务地址必须是 https，请修改 env/.env.prod.local 里的 VITE_BASE_URL'])
})

it('提交到仓库的测试和正式配置里，地址都写成空的', () => {
  // 写成空的才能盖住 env/.env.local，否则开发地址会被打进正式包
  for (const text of [prodTemplate, testTemplate]) {
    for (const key of ['VITE_BASE_URL', 'VITE_CLIENT_SECRET', 'VITE_TERMS_URL', 'VITE_PRIVACY_URL']) expect(text).toMatch(new RegExp(`^${key}=$`, 'm'))
  }
})

it('环境名称写错时不能构建，不写是开发环境', () => {
  vi.stubEnv('TL_ENV', 'staging')
  expect(() => loadBuildEnv()).toThrow('没有这个环境：staging')
  vi.stubEnv('TL_ENV', '')
  expect(loadBuildEnv()).toMatchObject({ VITE_ENV: 'dev', VITE_APP_VERSION: '0.1.0', VITE_POLICY_VERSION: '1' })
  expect(loadBuildEnv().VITE_BASE_URL).toBeTruthy()
})

it('三个平台都打开隐私弹窗，没有用到的权限不写进清单', () => {
  expect(manifest).toMatchObject({ 'mp-weixin': { __usePrivacyCheck__: true }, 'mp-alipay': { usePrivacyCheck: true }, 'mp-toutiao': { usePrivacyCheck: true } })
  expect(JSON.stringify(manifest)).not.toMatch(/"permission"|requiredPrivateInfos|requiredBackgroundModes/)
})
