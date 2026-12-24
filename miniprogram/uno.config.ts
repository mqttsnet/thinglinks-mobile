import { presetUni } from '@uni-helper/unocss-preset-uni'
import { readFileSync } from 'node:fs'
import { defineConfig, presetIcons } from 'unocss'
import { iconNames } from './scripts/build-env'

const token = (name: string) => `var(--tl-color-${name})`

/** 字号，单位 rpx。预设的 text-sm 等不会跟着用户的字号变，不要用 */
const fonts: Record<string, number> = { 'caption': 24, 'footnote': 26, 'subhead': 28, 'callout': 30, 'body': 32, 'headline': 34, 'title-s': 36, 'title-m': 38, 'title-l': 40, 'number': 44, 'display-s': 48, 'display-m': 72, 'display-l': 88 }

export default defineConfig({
  safelist: iconNames().map(name => `i-tl-${name}`),
  presets: [
    presetUni({ attributify: false }),
    presetIcons({
      extraProperties: { 'display': 'inline-block', 'flex-shrink': '0' },
      // 图标源文件在 design/icons，用法：<view class="i-tl-bell" />
      collections: { tl: name => readFileSync(new URL(`./src/design/generated/icons/${name}.svg`, import.meta.url), 'utf8') },
    }),
  ],
  rules: [
    // 只有字号，行高跟随外层。写进 theme 会带上行高 1，文字换行后叠在一起
    [new RegExp(`^text-(${Object.keys(fonts).join('|')})$`), ([, name]) => ({ 'font-size': `calc(${fonts[name!]}rpx * var(--tl-text-scale, 1))` })],
    // 占满剩下的宽度。外面加上 flex-wrap，字大得放不下 6 个字时换到下一行
    ['flex-text', { 'flex': '1 1 6em', 'min-width': '0' }],
    // 一行两张小卡片，字大时一行一张
    ['tile-grid', { 'display': 'grid', 'gap': '24rpx', 'grid-template-columns': 'repeat(auto-fill, minmax(8.5em, 1fr))' }],
    ['flex-tile', { 'flex': '1 1 8.5em', 'min-width': '0' }],
    ['break-word', { 'word-break': 'break-word' }],
    ['tabular-nums', { 'font-variant-numeric': 'tabular-nums' }],
    [/^radius-(s|m|l|xl)$/, ([, size]) => ({ 'border-radius': `var(--tl-radius-${size})` })],
  ],
  theme: {
    lineHeight: { number: '1.3' },
    colors: {
      brand: { DEFAULT: token('brand'), fill: token('brand-fill'), soft: token('brand-soft'), on: token('brand-on') },
      hero: { start: token('hero-start'), end: token('hero-end') },
      logo: token('logo'),
      accent: { DEFAULT: token('accent'), soft: token('accent-soft') },
      page: token('surface-page'),
      card: token('surface-card'),
      inset: token('surface-inset'),
      track: token('surface-track'),
      primary: token('text-primary'),
      secondary: token('text-secondary'),
      tertiary: token('text-tertiary'),
      line: token('border'),
      ok: { DEFAULT: token('ok-text'), dot: token('ok-dot'), soft: token('ok-soft') },
      warn: { DEFAULT: token('warn-text'), dot: token('warn-dot'), soft: token('warn-soft') },
      danger: { DEFAULT: token('danger-text'), dot: token('danger-dot'), soft: token('danger-soft') },
      muted: token('muted-dot'),
    },
  },
})
