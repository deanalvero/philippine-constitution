package com.lowbottgames.ph.constitution.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RecentSearchesRepository(private val store: KeyValueStore) {

    private val _searches = MutableStateFlow(store.getJson(SEARCHES_KEY, emptyList<String>()))
    val searches: StateFlow<List<String>> = _searches.asStateFlow()

    fun add(query: String) {
        val search = query.trim()
        if (search.isEmpty()) return
        save((listOf(search) + searches.value.without(search)).take(MAX_SEARCHES))
    }

    fun remove(query: String) = save(searches.value.without(query))

    fun clear() = save(emptyList())

    private fun save(searches: List<String>) {
        _searches.value = searches
        store.putJson(SEARCHES_KEY, searches)
    }

    private fun List<String>.without(query: String) = filterNot { it.equals(query, ignoreCase = true) }

    private companion object {
        const val SEARCHES_KEY = "recent_searches"
        const val MAX_SEARCHES = 10
    }
}
