import { afterEach, expect, it, vi } from 'vitest'
import TlListRow from '@/components/tl-list-row/tl-list-row.vue'
import { licenses, paragraphsOf } from '@/pages-account/licenses/license-book'
import ScreenScaffold from '@/ui/screen-scaffold/screen-scaffold.vue'
import { mount } from './support/host'

vi.mock('@dcloudio/uni-app', () => ({ onLoad: () => undefined, onShow: () => undefined, onHide: () => undefined }))
afterEach(() => vi.doUnmock('@/config'))

it.each([
  ['开发环境没有配置协议', 'dev', { terms: '', privacy: '' }, '开发环境 1.2.0', ['开源许可']],
  ['测试环境只配置了隐私政策', 'test', { terms: '', privacy: 'https://www.example.com' }, '测试环境 1.2.0', ['隐私政策', '开源许可']],
  ['正式环境', 'prod', { terms: 'https://www.example.com', privacy: 'https://www.example.com' }, '版本 1.2.0', ['用户协议', '隐私政策', '开源许可']],
])('关于页面：%s', async (_, environment, agreements, version, rows) => {
  vi.resetModules()
  vi.doMock('@/config', () => ({ appConfig: { environment, agreements, version: '1.2.0' } }))
  const { default: About } = await import('@/pages-account/about/index.vue')
  const view = mount(About, {}, { components: { 'screen-scaffold': ScreenScaffold, 'tl-logo-mark': () => null, 'tl-list-row': TlListRow } })
  expect(view.text()).toBe(['ThingLinks', version, ...rows].join(' '))
})

it('每个开源组件都有协议全文，同一段接成一行', () => {
  expect(licenses.length).toBeGreaterThan(0)
  for (const license of licenses) {
    const paragraphs = paragraphsOf(license)
    expect(paragraphs.length, license.name).toBeGreaterThan(1)
    expect(paragraphs.filter(paragraph => !paragraph || /\s{2}|\n/.test(paragraph))).toEqual([])
  }
})
