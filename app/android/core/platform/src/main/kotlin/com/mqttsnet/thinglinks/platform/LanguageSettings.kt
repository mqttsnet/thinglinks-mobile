package com.mqttsnet.thinglinks.platform

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import androidx.core.app.ActivityCompat
import com.mqttsnet.thinglinks.core.locale.AppLanguage

/**
 * 界面语言，只存在本机，退出登录不清除。
 *
 * 界面总是按 [current] 显示，不交给系统去挑：默认文案是中文，系统不知道，挑出来的可能和请求头里的不一致
 */
class LanguageSettings(private val context: Context) {
    private val store = languageStore(context)

    /** 用户选过的，null 表示跟随系统 */
    val chosen: AppLanguage? get() = store.chosen?.let { AppLanguage.resolve(chosen = null, it.split(',')) }

    /** 界面正在用的。每个请求都要用，所以记下来，不每次都问系统 */
    @Volatile
    var current: AppLanguage = resolve()
        private set

    /** 系统语言变了，或者界面重建时调用 */
    fun refresh() {
        current = resolve()
    }

    /** 选好后重建界面，马上生效。打开的页面和填写的内容不变 */
    fun choose(language: AppLanguage?, activity: Activity?) {
        val before = current
        store.chosen = language?.code
        refresh()
        // 安卓 8 自带的 recreate 会让焦点停在旧窗口上，按键没有反应
        if (!store.recreates && current != before) activity?.let(ActivityCompat::recreate)
    }

    /** 只改语言，其余跟随系统 */
    fun configuration(): Configuration = Configuration().apply {
        // 默认是 1，会盖掉用户调的字号
        fontScale = 0f
        setLocales(LocaleList.forLanguageTags(current.code))
    }

    /** 不在界面里取文案时用，例如请求失败的提示和通知渠道的名称。应用自己的 context 不会跟着换语言 */
    fun localized(): Context = context.createConfigurationContext(configuration())

    private fun resolve(): AppLanguage = chosen ?: store.system.run { AppLanguage.resolve(chosen = null, List(size()) { get(it).toLanguageTag() }) }
}
