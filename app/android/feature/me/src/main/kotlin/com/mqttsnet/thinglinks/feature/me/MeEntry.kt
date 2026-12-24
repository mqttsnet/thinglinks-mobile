package com.mqttsnet.thinglinks.feature.me

import androidx.annotation.DrawableRes

/** 平台配置的一个入口 */
class MeEntry(val title: String, @DrawableRes val icon: Int, val target: Target) {
    sealed interface Target {
        /** App 里的页面 */
        class Page(val open: () -> Unit) : Target

        /** 网页，用系统浏览器打开 */
        class Link(val url: String) : Target
    }
}
