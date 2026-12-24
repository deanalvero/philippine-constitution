package com.lowbottgames.ph.constitution.data

import java.util.UUID
import java.util.prefs.Preferences
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class JavaPreferencesStoreTest {

    private val preferences = Preferences.userRoot().node("constitution-test-${UUID.randomUUID()}")
    private val store = JavaPreferencesStore(preferences)

    @AfterTest
    fun removePreferences() = preferences.removeNode()

    @Test
    fun missingValuesAreAbsent() {
        assertNull(store.getString("notes"))
        assertEquals(14, store.getInt("size", defaultValue = 14))
    }

    @Test
    fun textLongerThanOnePreferenceIsRestored() {
        val text = "Señor “quoted” 🇵🇭 ".repeat(2_000)

        store.putString("notes", text)
        assertEquals(text, store.getString("notes"))

        store.putString("notes", "Short")
        assertEquals("Short", store.getString("notes"))

        store.putString("notes", "")
        assertEquals("", store.getString("notes"))
    }
}
