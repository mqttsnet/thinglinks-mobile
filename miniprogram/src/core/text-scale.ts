import type { InjectionKey, Ref } from 'vue'
import { inject, provide, ref } from 'vue'

/** 用户在宿主 App 里选的字号是标准的几倍，由 app/install.ts 提供 */
export const TEXT_SCALE: InjectionKey<Readonly<Ref<number>>> = Symbol('text-scale')

export const useTextScale = () => inject(TEXT_SCALE, () => ref(1), true)

/** 让里面的组件按指定的倍率显示，不看用户的设置 */
export const provideTextScale = (scale: Readonly<Ref<number>>) => provide(TEXT_SCALE, scale)

/** 写在页面的根节点上，uno.config.ts 里的字号都乘以它，间距不变 */
export const textScaleStyle = (scale: number) => ({ '--tl-text-scale': `${scale}` })
