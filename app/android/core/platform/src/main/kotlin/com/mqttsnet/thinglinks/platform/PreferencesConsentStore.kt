package com.mqttsnet.thinglinks.platform

import android.content.Context
import com.mqttsnet.thinglinks.core.startup.PrivacyConsentStore

/** 用户同意过的协议版本。单独一个文件，退出登录不清除 */
class PreferencesConsentStore(context: Context) : PrivacyConsentStore {
    private val preferences = context.applicationContext.getSharedPreferences("privacy", Context.MODE_PRIVATE)

    override fun load(): String? = preferences.getString(KEY, null)

    override fun save(version: String) = preferences.edit().putString(KEY, version).apply()

    private companion object {
        const val KEY = "consent"
    }
}
