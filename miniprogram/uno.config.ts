import { readFileSync } from 'node:fs'
import { presetUni } from '@uni-helper/unocss-preset-uni'
import { defineConfig, presetIcons, transformerDirectives, transformerVariantGroup } from 'unocss'

const token = (name: string) => `var(--tl-color-${name})`

export default defineConfig({
  presets: [
    presetUni({ attributify: false }),
    presetIcons({
      extraProperties: { 'display': 'inline-block', 'flex-shrink': '0' },
      // 图标源文件在 design/icons，用法：<view class="i-tl-bell" />
      collections: { tl: name => readFileSync(new URL(`./src/design/generated/icons/${name}.svg`, import.meta.url), 'utf8') },
    }),
  ],
  theme: {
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
  transformers: [transformerDirectives(), transformerVariantGroup()],
})
