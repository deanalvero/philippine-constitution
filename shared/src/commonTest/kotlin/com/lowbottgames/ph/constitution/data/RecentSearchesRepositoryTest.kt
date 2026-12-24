package com.lowbottgames.ph.constitution.data

import kotlin.test.Test
import kotlin.test.assertEquals

class RecentSearchesRepositoryTest {

    private val store = InMemoryStore()
    private val repository = RecentSearchesRepository(store)

    @Test
    fun keepsTheNewestSearchFirstWithoutDuplicates() {
        listOf("due process", "suffrage", " Due Process ", "  ").forEach(repository::add)

        assertEquals(listOf("Due Process", "suffrage"), repository.searches.value)
        assertEquals(repository.searches.value, RecentSearchesRepository(store).searches.value)
    }

    @Test
    fun keepsTenSearches() {
        (1..12).forEach { repository.add("search $it") }

        assertEquals((12 downTo 3).map { "search $it" }, repository.searches.value)
    }

    @Test
    fun removesAndClears() {
        listOf("one", "two").forEach(repository::add)

        repository.remove("two")
        assertEquals(listOf("one"), repository.searches.value)

        repository.clear()
        assertEquals(emptyList(), RecentSearchesRepository(store).searches.value)
    }
}
