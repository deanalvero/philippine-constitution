package com.lowbottgames.ph.constitution.data

private external interface Storage {
    fun getItem(key: String): String?

    fun setItem(key: String, value: String)
}

private external val localStorage: Storage

class LocalStorageStore : KeyValueStore {

    override fun getInt(key: String, defaultValue: Int): Int = try {
        localStorage.getItem(key)?.toIntOrNull() ?: defaultValue
    } catch (_: Throwable) {
        defaultValue
    }

    override fun putInt(key: String, value: Int) {
        try {
            localStorage.setItem(key, value.toString())
        } catch (_: Throwable) {
            return
        }
    }
}
