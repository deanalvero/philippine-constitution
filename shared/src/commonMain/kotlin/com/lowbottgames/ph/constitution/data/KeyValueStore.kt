package com.lowbottgames.ph.constitution.data

interface KeyValueStore {
    fun getInt(key: String, defaultValue: Int): Int

    fun putInt(key: String, value: Int)
}
