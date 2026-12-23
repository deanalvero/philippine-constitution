package com.lowbottgames.ph.constitution.data

import java.util.prefs.Preferences

class JavaPreferencesStore(
    private val preferences: Preferences =
        Preferences.userRoot().node("com/lowbottgames/ph/constitution"),
) : KeyValueStore {

    override fun getInt(key: String, defaultValue: Int): Int = preferences.getInt(key, defaultValue)

    override fun putInt(key: String, value: Int) {
        preferences.putInt(key, value)
    }
}
