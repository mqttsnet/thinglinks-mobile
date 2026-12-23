const ALPHABET = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/'

/** 小程序没有 btoa。只用于客户端标识，因此只支持 ASCII。 */
export function base64(text: string) {
  let output = ''
  for (let index = 0; index < text.length; index += 3) {
    const [a, b, c] = [text.charCodeAt(index), text.charCodeAt(index + 1), text.charCodeAt(index + 2)]
    output += ALPHABET[a >> 2]
    output += ALPHABET[(a & 3) << 4 | b >> 4]
    output += Number.isNaN(b) ? '=' : ALPHABET[(b & 15) << 2 | c >> 6]
    output += Number.isNaN(c) ? '=' : ALPHABET[c & 63]
  }
  return output
}
