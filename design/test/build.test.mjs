import { readFileSync } from 'node:fs'
import assert from 'node:assert/strict'
import { test } from 'node:test'
import { absoluteMoves, assertOpaque, generate, validateIcon, validateIllustration } from '../build.mjs'

const icon = body => `<svg viewBox="0 0 24 24">${body}</svg>`

test('拒绝不合规的图标', () => {
  assert.equal(validateIcon('bell', icon('<path stroke="currentColor"/>')), undefined)
  assert.match(validateIcon('Alarm_Icon', icon('')), /文件名/)
  assert.match(validateIcon('bell', '<svg viewBox="0 0 32 32"/>'), /画布/)
  assert.match(validateIcon('bell', icon('<path fill="#f00"/>')), /颜色/)
  assert.match(validateIcon('bell', icon('<image/>')), /位图/)
})

test('拦截透明的安卓图标', () => {
  assert.throws(() => assertOpaque('bell', '<path android:strokeColor="#00FF0000"/>'))
  assert.doesNotThrow(() => assertOpaque('bell', '<path android:strokeColor="#FF000000"/>'))
})

test('拒绝不合规的插图', () => {
  const art = body => `<svg viewBox="0 0 320 168">${body}</svg>`
  assert.equal(validateIllustration('sign-in', art('<path class="card outline" d="M0 0"/>')), undefined)
  assert.match(validateIllustration('sign-in', art('<path class="red" d="M0 0"/>')), /class：red/)
  assert.match(validateIllustration('sign-in', art('<path d="M0 0"/>')), /都要写 class/)
  assert.match(validateIllustration('sign-in', art('<path class="line" fill="#fff" d="M0 0"/>')), /只能用 class/)
})

test('插图在深色模式下换颜色', async () => {
  const files = await generate()
  const find = suffix => [...files].find(([name]) => name.endsWith(suffix))[1]
  const [light, dark] = JSON.parse(readFileSync(new URL('../tokens/color.json', import.meta.url), 'utf8')).surface.card
  assert.ok(find('values/illustration_colors.xml').includes(`"tl_surface_card">${light}<`))
  assert.ok(find('values-night/illustration_colors.xml').includes(`"tl_surface_card">${dark}<`))
  assert.ok(find('drawable/illustration_sign_in.xml').includes('@color/tl_surface_card'))
  assert.notEqual(find('sign-in-light.svg'), find('sign-in-dark.svg'))
})

test('三端都生成了每个图标和颜色', async () => {
  const files = [...await generate()]
  const count = pattern => files.filter(([name]) => pattern.test(name)).length
  assert.equal(count(/Icons\.xcassets\/.*\.svg$/), count(/res\/drawable\/ic_/))
  assert.equal(count(/Icons\.xcassets\/.*\.svg$/), count(/miniprogram\/.*\.svg$/))
  const text = suffix => files.find(([name]) => name.endsWith(suffix))[1]
  const [light, dark] = JSON.parse(readFileSync(new URL('../tokens/color.json', import.meta.url), 'utf8')).brand.default.map(color => color.slice(1))
  assert.ok(text('TLTokens.swift').includes(`static let brand = Color(light: 0x${light}, dark: 0x${dark})`))
  assert.ok(text('TLTokens.kt').includes(`brand = Color(0xFF${light})`) && text('TLTokens.kt').includes(`brand = Color(0xFF${dark})`))
  assert.ok(text('tokens.css').includes(`--tl-color-brand: #${light};`))
  const accent = JSON.parse(text('AccentColor.colorset/Contents.json')).colors.map(({ color: { components } }) => [components.red, components.green, components.blue].map(part => part.slice(2)).join(''))
  assert.deepEqual(accent, [light, dark])
})

test('安卓图标里 z 之后都是绝对移动，形状不变', async () => {
  assert.equal(absoluteMoves('M4 11l8-7 8 7v7.5a1.5 1.5 0 0 1-1.5 1.5h-13A1.5 1.5 0 0 1 4 18.5z m6 9v-5h4v5'), 'M4 11l8-7 8 7v7.5a1.5 1.5 0 0 1-1.5 1.5h-13A1.5 1.5 0 0 1 4 18.5z M10 20v-5h4v5')
  // 没有闭合的不受影响，但后面的位置要接着算；一次移动后面可以跟着几个点
  assert.equal(absoluteMoves('M1 1h2v3m1 1h1zm1 2 3 4zm-1 0h1'), 'M1 1h2v3m1 1h1zM5 7l3 4zM4 7h1')
  assert.equal(absoluteMoves('M10 10a1 1 0 01.5.5zm1 1h1'), 'M10 10a1 1 0 01.5.5zM11 11h1')
  const drawables = [...await generate()].filter(([name]) => name.includes('/res/drawable/'))
  for (const [name, content] of drawables) assert.doesNotMatch(content, /pathData="[^"]*[zZ]\s*m/, name)
})
