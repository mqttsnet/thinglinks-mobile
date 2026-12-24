package com.mqttsnet.thinglinks.testing

import android.content.SharedPreferences

/** 存在内存里的配置，只支持文字 */
class MemoryPreferences : SharedPreferences {
    val values = mutableMapOf<String, String>()

    override fun getString(key: String, fallback: String?) = values[key] ?: fallback

    override fun contains(key: String) = key in values

    override fun getAll(): Map<String, *> = values

    override fun edit(): SharedPreferences.Editor = Editor()

    override fun getStringSet(key: String, fallback: Set<String>?) = throw UnsupportedOperationException()

    override fun getInt(key: String, fallback: Int) = throw UnsupportedOperationException()

    override fun getLong(key: String, fallback: Long) = throw UnsupportedOperationException()

    override fun getFloat(key: String, fallback: Float) = throw UnsupportedOperationException()

    override fun getBoolean(key: String, fallback: Boolean) = throw UnsupportedOperationException()

    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) = Unit

    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) = Unit

    private inner class Editor : SharedPreferences.Editor {
        override fun putString(key: String, value: String?) = apply { if (value == null) values -= key else values[key] = value }

        override fun remove(key: String) = apply { values -= key }

        override fun clear() = apply { values.clear() }

        override fun commit() = true

        override fun apply() = Unit

        override fun putStringSet(key: String, value: Set<String>?) = throw UnsupportedOperationException()

        override fun putInt(key: String, value: Int) = throw UnsupportedOperationException()

        override fun putLong(key: String, value: Long) = throw UnsupportedOperationException()

        override fun putFloat(key: String, value: Float) = throw UnsupportedOperationException()

        override fun putBoolean(key: String, value: Boolean) = throw UnsupportedOperationException()
    }
}
