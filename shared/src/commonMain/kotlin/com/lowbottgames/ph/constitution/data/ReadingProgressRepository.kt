package com.lowbottgames.ph.constitution.data

import kotlinx.serialization.Serializable

@Serializable
data class ReadingPosition(val itemId: String, val offset: Int = 0)

class ReadingProgressRepository(private val store: KeyValueStore) {

    fun getPosition(): ReadingPosition? = store.getJson(POSITION_KEY, null)

    fun setPosition(position: ReadingPosition) = store.putJson(POSITION_KEY, position)

    fun getCollapsedArticleIds(): Set<String> = store.getJson(COLLAPSED_KEY, emptySet())

    fun setCollapsedArticleIds(articleIds: Set<String>) = store.putJson(COLLAPSED_KEY, articleIds)

    private companion object {
        const val POSITION_KEY = "reading_position"
        const val COLLAPSED_KEY = "collapsed_articles"
    }
}
