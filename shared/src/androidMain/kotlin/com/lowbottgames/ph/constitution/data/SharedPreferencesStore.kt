package com.lowbottgames.ph.constitution.data

import android.content.Context

class SharedPreferencesStore(context: Context) : KeyValueStore {

    private val preferences =
        context.getSharedPreferences("${context.packageName}_preferences", Context.MODE_PRIVATE)

    override fun getInt(key: String, defaultValue: Int): Int = preferences.getInt(key, defaultValue)

    override fun putInt(key: String, value: Int) {
        preferences.edit().putInt(key, value).apply()
    }

    override fun getString(key: String): String? = preferences.getString(key, null)

    override fun putString(key: String, value: String) {
        preferences.edit().putString(key, value).apply()
    }
}
