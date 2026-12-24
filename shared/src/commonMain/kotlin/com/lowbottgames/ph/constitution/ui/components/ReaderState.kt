package com.lowbottgames.ph.constitution.ui.components

import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.toContentItems

data class ReaderTarget(val itemId: String, val paragraph: Int? = null)

data class ParagraphTarget(val sectionId: String, val paragraph: Int)

@Stable
class ReaderState(
    constitution: Constitution,
    collapsedArticleIds: Set<String> = emptySet(),
    private val onCollapsedArticleIdsChange: (Set<String>) -> Unit = {},
) {
    private val allItems = constitution.toContentItems()
    private val articleIds = constitution.articles.map { it.id }.toSet()
    private val articleIdsByItem = allItems.associate { it.id to it.article.id }

    var collapsedArticleIds: Set<String> by mutableStateOf(collapsedArticleIds)
        private set

    var target: ReaderTarget? by mutableStateOf(null)
        private set

    var focusedParagraph: ParagraphTarget? by mutableStateOf(null)
        private set

    val items: List<ContentItem> by derivedStateOf {
        allItems.filter {
            it is ContentItem.ArticleHeader || it.article.id !in this.collapsedArticleIds
        }
    }

    val isEverythingCollapsed: Boolean
        get() = collapsedArticleIds.containsAll(articleIds)

    fun itemAt(index: Int): ContentItem = items[index.coerceIn(items.indices)]

    fun indexOf(itemId: String): Int = items.indexOfFirst { it.id == itemId }.coerceAtLeast(0)

    fun articleIdOf(itemId: String): String? = articleIdsByItem[itemId]

    fun toggleArticle(articleId: String) = setCollapsed(
        if (articleId in collapsedArticleIds) {
            collapsedArticleIds - articleId
        } else {
            collapsedArticleIds + articleId
        },
    )

    fun collapseAll(currentArticleId: String) {
        setCollapsed(articleIds)
        moveTo(ReaderTarget(currentArticleId))
    }

    fun expandAll(currentArticleId: String) {
        setCollapsed(emptySet())
        moveTo(ReaderTarget(currentArticleId))
    }

    fun open(itemId: String, paragraph: Int? = null) {
        val articleId = articleIdOf(itemId) ?: return
        setCollapsed(collapsedArticleIds - articleId)
        moveTo(ReaderTarget(itemId, paragraph))
    }

    fun onTargetReached() {
        focusedParagraph = target?.let { target ->
            target.paragraph?.let { ParagraphTarget(target.itemId, it) }
        }
        target = null
    }

    fun onParagraphFocused() {
        focusedParagraph = null
    }

    private fun moveTo(newTarget: ReaderTarget) {
        focusedParagraph = null
        target = newTarget
    }

    private fun setCollapsed(articleIds: Set<String>) {
        if (articleIds == collapsedArticleIds) return
        collapsedArticleIds = articleIds
        onCollapsedArticleIdsChange(articleIds)
    }
}
