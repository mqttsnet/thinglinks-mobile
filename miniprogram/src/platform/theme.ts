import { appInfo } from './app-info'

const [LIGHT = '', DARK = LIGHT] = import.meta.env.VITE_DANGER_COLORS.split(',')

/** 系统弹窗里不能撤销的操作用的颜色 */
export const dangerColor = () => appInfo().theme === 'dark' ? DARK : LIGHT
