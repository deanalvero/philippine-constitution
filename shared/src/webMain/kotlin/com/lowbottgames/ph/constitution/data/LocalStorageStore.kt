package com.lowbottgames.ph.constitution.data

private external interface Storage {
    fun getItem(key: String): String?

    fun setItem(key: String, value: String)
}

private external val localStorage: Storage

class LocalStorageStore : KeyValueStore {

    override fun getInt(key: String, defaultValue: Int): Int =
        getString(key)?.toIntOrNull() ?: defaultValue

    override fun putInt(key: String, value: Int) = putString(key, value.toString())

    override fun getString(key: String): String? = try {
        localStorage.getItem(key)
    } catch (_: Throwable) {
        null
    }

    override fun putString(key: String, value: String) {
        try {
            localStorage.setItem(key, value)
        } catch (_: Throwable) {
            return
        }
    }
}
