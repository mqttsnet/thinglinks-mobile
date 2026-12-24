import type { InjectionKey, Ref } from 'vue'
import { inject, provide, ref } from 'vue'

/** 用户有没有在宿主 App 里调大字号，由 app/install.ts 在启动时提供 */
export const LARGE_TEXT: InjectionKey<Readonly<Ref<boolean>>> = Symbol('large-text')

export const useLargeText = () => inject(LARGE_TEXT, () => ref(false), true)

/** 让里面的组件按指定的字号显示，不看用户的设置 */
export const provideLargeText = (large: Readonly<Ref<boolean>>) => provide(LARGE_TEXT, large)
