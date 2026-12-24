package com.lowbottgames.ph.constitution.data

import platform.Foundation.NSUserDefaults

class UserDefaultsStore(
    private val userDefaults: NSUserDefaults = NSUserDefaults.standardUserDefaults,
) : KeyValueStore {

    override fun getInt(key: String, defaultValue: Int): Int =
        if (userDefaults.objectForKey(key) == null) {
            defaultValue
        } else {
            userDefaults.integerForKey(key).toInt()
        }

    override fun putInt(key: String, value: Int) {
        userDefaults.setInteger(value.toLong(), key)
    }

    override fun getString(key: String): String? = userDefaults.stringForKey(key)

    override fun putString(key: String, value: String) {
        userDefaults.setObject(value, key)
    }
}
