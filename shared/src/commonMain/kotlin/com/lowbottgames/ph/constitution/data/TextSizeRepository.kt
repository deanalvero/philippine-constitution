package com.lowbottgames.ph.constitution.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class TextSizes(
    val article: Int = DEFAULT,
    val section: Int = DEFAULT,
) {
    companion object {
        const val DEFAULT = 14
        val Range = 10..24
    }
}

class TextSizeRepository(private val store: KeyValueStore) {

    private val _textSizes = MutableStateFlow(
        TextSizes(article = read(ARTICLE_KEY), section = read(SECTION_KEY)),
    )
    val textSizes: StateFlow<TextSizes> = _textSizes.asStateFlow()

    fun setArticleTextSize(size: Int) {
        val validSize = size.coerceIn(TextSizes.Range)
        if (validSize == textSizes.value.article) return
        store.putInt(ARTICLE_KEY, validSize)
        _textSizes.update { it.copy(article = validSize) }
    }

    fun setSectionTextSize(size: Int) {
        val validSize = size.coerceIn(TextSizes.Range)
        if (validSize == textSizes.value.section) return
        store.putInt(SECTION_KEY, validSize)
        _textSizes.update { it.copy(section = validSize) }
    }

    private fun read(key: String): Int =
        store.getInt(key, TextSizes.DEFAULT).coerceIn(TextSizes.Range)

    private companion object {
        const val ARTICLE_KEY = "article_text_size_preference"
        const val SECTION_KEY = "section_text_size_preference"
    }
}
