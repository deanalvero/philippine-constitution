package com.lowbottgames.ph.constitution.ui.components

import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.CrossReference
import com.lowbottgames.ph.constitution.data.CrossReferences
import com.lowbottgames.ph.constitution.data.ReadingPosition
import com.lowbottgames.ph.constitution.data.toContentItems

data class ReaderTarget(val itemId: String, val paragraph: Int? = null, val offset: Int = 0)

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
    private val crossReferences = CrossReferences(allItems)
    private val history = mutableStateListOf<ReadingPosition>()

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

    val canGoBack: Boolean
        get() = history.isNotEmpty()

    val isEverythingCollapsed: Boolean
        get() = collapsedArticleIds.containsAll(articleIds)

    fun itemAt(index: Int): ContentItem = items[index.coerceIn(items.indices)]

    fun indexOf(itemId: String): Int = items.indexOfFirst { it.id == itemId }.coerceAtLeast(0)

    fun articleIdOf(itemId: String): String? = articleIdsByItem[itemId]

    fun crossReferencesIn(item: ContentItem.SectionBody): List<CrossReference> =
        crossReferences.findIn(item)

    fun toggleArticle(articleId: String) = setCollapsed(
        if (articleId in collapsedArticleIds) {
            collapsedArticleIds - articleId
        } else {
            collapsedArticleIds + articleId
        },
    )

    fun collapseAll(currentArticleId: String) {
        setCollapsed(articleIds)
        scrollTo(ReaderTarget(currentArticleId))
    }

    fun expandAll(currentArticleId: String) {
        setCollapsed(emptySet())
        scrollTo(ReaderTarget(currentArticleId))
    }

    fun open(itemId: String, paragraph: Int? = null) {
        history.clear()
        moveTo(ReaderTarget(itemId, paragraph))
    }

    fun follow(reference: CrossReference, from: ReadingPosition) {
        history += from
        moveTo(ReaderTarget(reference.sectionId, reference.targetParagraph))
    }

    fun goBack() {
        val position = history.removeLastOrNull() ?: return
        moveTo(ReaderTarget(position.itemId, offset = position.offset))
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
        val articleId = articleIdOf(newTarget.itemId) ?: return
        setCollapsed(collapsedArticleIds - articleId)
        scrollTo(newTarget)
    }

    private fun scrollTo(newTarget: ReaderTarget) {
        focusedParagraph = null
        target = newTarget
    }

    private fun setCollapsed(articleIds: Set<String>) {
        if (articleIds == collapsedArticleIds) return
        collapsedArticleIds = articleIds
        onCollapsedArticleIdsChange(articleIds)
    }
}
