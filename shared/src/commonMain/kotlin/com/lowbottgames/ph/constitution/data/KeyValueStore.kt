package com.lowbottgames.ph.constitution.data

import kotlinx.serialization.json.Json

interface KeyValueStore {
    fun getInt(key: String, defaultValue: Int): Int

    fun putInt(key: String, value: Int)

    fun getString(key: String): String?

    fun putString(key: String, value: String)
}

internal val storeJson = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
}

internal inline fun <reified T> KeyValueStore.getJson(key: String, defaultValue: T): T {
    val value = getString(key) ?: return defaultValue
    return try {
        storeJson.decodeFromString<T>(value)
    } catch (_: IllegalArgumentException) {
        defaultValue
    }
}

internal inline fun <reified T> KeyValueStore.putJson(key: String, value: T) =
    putString(key, storeJson.encodeToString(value))

internal inline fun <reified T : Enum<T>> KeyValueStore.getEnum(key: String, defaultValue: T): T {
    val name = getString(key) ?: return defaultValue
    return enumValues<T>().firstOrNull { it.name == name } ?: defaultValue
}
