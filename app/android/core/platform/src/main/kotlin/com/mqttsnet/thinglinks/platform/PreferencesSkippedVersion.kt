package com.mqttsnet.thinglinks.platform

import android.content.Context
import com.mqttsnet.thinglinks.feature.version.SkippedVersionStore

/** 用户选择跳过的版本 */
class PreferencesSkippedVersion(context: Context) : SkippedVersionStore {
    private val preferences = context.applicationContext.getSharedPreferences("version", Context.MODE_PRIVATE)

    override fun load(): String? = preferences.getString(KEY, null)

    override fun save(version: String) = preferences.edit().putString(KEY, version).apply()

    private companion object {
        const val KEY = "skipped"
    }
}
