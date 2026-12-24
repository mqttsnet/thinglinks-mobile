/** 一项最多占四分之一行，窄屏上的可用宽度按 686rpx 算：页面左右各留 32rpx */
const ROW = 686
const PADDING = 32

/** 汉字按一个字宽，字母和数字按一半多一点 */
const widthOf = (text: string) => Array.from(text).reduce((width, char) => width + (char.charCodeAt(0) > 0xFF ? 1 : 0.6), 0)

/** 所有选项能不能排成一行，放不下时竖着排 */
export const fitsInRow = (texts: readonly string[], fontSize: number) =>
  texts.every(text => widthOf(text) * fontSize + PADDING <= ROW / texts.length)
