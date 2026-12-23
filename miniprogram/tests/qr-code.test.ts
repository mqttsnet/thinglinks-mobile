import { encode } from 'uqr'
import { expect, it } from 'vitest'
import { qrImageOf } from '@/components/tl-qr-code/qr-image'
import { qrContentOf } from '@/features/space/invitation-code'

/** 把图片里的路径还原成一格一格的，和编码结果逐格比较 */
function modulesOf(image: string, size: number) {
  const svg = decodeURIComponent(image.slice('url("data:image/svg+xml,'.length, -2))
  const rows = Array.from({ length: size }, () => Array.from({ length: size }, () => false))
  for (const [, x, y, width] of svg.split('fill=\'black\'')[1]!.matchAll(/M(\d+) (\d+)h(\d+)v1H\d+z/g))
    rows[Number(y)]!.fill(true, Number(x), Number(x) + Number(width))
  return { svg, rows }
}

it('邀请二维码是白底黑码，四周留 4 格空白，内容和编码结果一致', () => {
  const content = qrContentOf({ id: '31', scene: 'spaceInvitation', tenantId: '1234567890123456789', token: '7f3c1c9e5d1f4b0f9a5e2f6b8c0d1e2f', expireTime: '' })
  const { data, size } = encode(content, { ecc: 'M', border: 4 })
  const { svg, rows } = modulesOf(qrImageOf(content), size)
  expect(svg).toContain(`viewBox='0 0 ${size} ${size}'`)
  expect(svg).toContain(`fill='white' d='M0 0h${size}v${size}H0z'`)
  expect(rows).toEqual(data)
  expect([...rows.slice(0, 4), ...rows.slice(-4)].flat().some(Boolean)).toBe(false)
  expect(rows.flatMap(row => [...row.slice(0, 4), ...row.slice(-4)]).some(Boolean)).toBe(false)
})
