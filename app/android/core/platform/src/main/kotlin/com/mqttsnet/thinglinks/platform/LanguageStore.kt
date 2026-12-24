package com.mqttsnet.thinglinks.platform

import android.app.LocaleManager
import android.content.Context
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import androidx.annotation.RequiresApi

/** 选过的语言存在哪里 */
internal interface LanguageStore {
    /** 语言标签，没有选过时为 null */
    var chosen: String?

    /** 系统语言，按用户的偏好排列，不受 [chosen] 影响 */
    val system: LocaleList

    /** 换语言后系统会不会自己重建界面 */
    val recreates: Boolean
}

internal fun languageStore(context: Context): LanguageStore {
    val local = LocalLanguageStore(context)
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) SystemLanguageStore(context, local) else local
}

/** 安卓 12 及更早，系统没有这项设置 */
private class LocalLanguageStore(context: Context) : LanguageStore {
    private val preferences = context.getSharedPreferences("language", Context.MODE_PRIVATE)
    override var chosen: String?
        get() = preferences.getString(KEY, null)
        set(value) = preferences.edit().putString(KEY, value).apply()
    override val system: LocaleList get() = Resources.getSystem().configuration.locales
    override val recreates = false

    private companion object {
        const val KEY = "language"
    }
}

/** 安卓 13 起由系统保存，和系统设置里的“应用语言”是同一个 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private class SystemLanguageStore(context: Context, old: LanguageStore) : LanguageStore {
    private val manager = context.getSystemService(LocaleManager::class.java)
    override var chosen: String?
        get() = manager.applicationLocales.toLanguageTags().ifEmpty { null }
        set(value) {
            manager.applicationLocales = LocaleList.forLanguageTags(value.orEmpty())
        }
    override val system: LocaleList get() = manager.systemLocales
    override val recreates = true

    init {
        // 手机升级了系统，把以前选的交给系统
        old.chosen?.let {
            if (chosen == null) chosen = it
            old.chosen = null
        }
    }
}
