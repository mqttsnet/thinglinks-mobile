import { encode } from 'uqr'

/** 四周至少留 4 格空白，否则有的扫码工具认不出边界 */
const QUIET_ZONE = 4

/** 每一行里连续的黑格合成一条，比逐格画小得多 */
function pathOf(rows: boolean[][]) {
  return rows.map((row, y) => {
    let path = ''
    for (let x = 0; x < row.length; x++) {
      if (!row[x]) continue
      const start = x
      while (row[x + 1]) x++
      path += `M${start} ${y}h${x - start + 1}v1H${start}z`
    }
    return path
  }).join('')
}

/** 二维码图片，可以直接作 background-image。固定白底黑码：反色或者换颜色后很多扫码工具认不出来 */
export function qrImageOf(content: string) {
  const { data, size } = encode(content, { ecc: 'M', border: QUIET_ZONE })
  const svg = `<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 ${size} ${size}' shape-rendering='crispEdges'><path fill='white' d='M0 0h${size}v${size}H0z'/><path fill='black' d='${pathOf(data)}'/></svg>`
  return `url("data:image/svg+xml,${encodeURIComponent(svg)}")`
}
