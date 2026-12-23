package com.mqttsnet.thinglinks.ui

import android.content.SharedPreferences
import com.mqttsnet.thinglinks.feature.space.SpaceSummary

/** 首页显示哪个空间。每家企业各记一个，只存在本机 */
class HomeSpaceStore(private val preferences: SharedPreferences, tenantId: String) {
    private val key = "homeSpace.$tenantId"

    fun load(): String? = preferences.getString(key, null)

    fun save(id: String) = preferences.edit().putString(key, id).apply()
}

/** 上次选的空间还在就用它，否则用第一个；一个都没有时为 null */
fun homeSpaceOf(spaces: List<SpaceSummary>, saved: String?): SpaceSummary? = spaces.find { it.id == saved } ?: spaces.firstOrNull()
