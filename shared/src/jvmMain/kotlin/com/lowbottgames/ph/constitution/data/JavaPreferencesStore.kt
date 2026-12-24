package com.lowbottgames.ph.constitution.data

import java.util.prefs.Preferences
import kotlin.io.encoding.Base64

class JavaPreferencesStore(
    private val preferences: Preferences =
        Preferences.userRoot().node("com/lowbottgames/ph/constitution"),
) : KeyValueStore {

    override fun getInt(key: String, defaultValue: Int): Int = preferences.getInt(key, defaultValue)

    override fun putInt(key: String, value: Int) {
        preferences.putInt(key, value)
    }

    override fun getString(key: String): String? {
        val partCount = preferences.getInt(partCountKey(key), 0)
        if (partCount == 0) return null
        val encoded = (0 until partCount).joinToString("") { preferences.get(partKey(key, it), "") }
        return Base64.decode(encoded).decodeToString()
    }

    override fun putString(key: String, value: String) {
        val previousPartCount = preferences.getInt(partCountKey(key), 0)
        val parts = Base64.encode(value.encodeToByteArray())
            .chunked(Preferences.MAX_VALUE_LENGTH)
            .ifEmpty { listOf("") }
        parts.forEachIndexed { index, part -> preferences.put(partKey(key, index), part) }
        preferences.putInt(partCountKey(key), parts.size)
        (parts.size until previousPartCount).forEach { preferences.remove(partKey(key, it)) }
    }

    private fun partCountKey(key: String) = "$key.parts"

    private fun partKey(key: String, index: Int) = "$key.$index"
}
