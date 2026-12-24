package com.lowbottgames.ph.constitution.ui.read

import androidx.lifecycle.ViewModel
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.ReadingPosition
import com.lowbottgames.ph.constitution.data.ReadingProgressRepository
import com.lowbottgames.ph.constitution.data.toContentItems
import com.lowbottgames.ph.constitution.ui.components.ParagraphTarget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ReadUiState(
    val items: List<ContentItem>,
    val collapsedArticleIds: Set<String> = emptySet(),
    val target: ReadTarget? = null,
) {
    fun indexOf(itemId: String): Int = items.indexOfFirst { it.id == itemId }.coerceAtLeast(0)
}

data class ReadTarget(val itemId: String, val paragraph: ParagraphTarget? = null)

class ReadViewModel(
    constitution: Constitution,
    private val repository: ReadingProgressRepository,
) : ViewModel() {

    private val allItems = constitution.toContentItems()
    private val articleIds = constitution.articles.map { it.id }.toSet()
    private val articleIdsByItem = allItems.associate { it.id to it.article.id }

    private val _uiState = MutableStateFlow(
        ReadUiState(items = emptyList()).withCollapsed(repository.getCollapsedArticleIds()),
    )
    val uiState: StateFlow<ReadUiState> = _uiState.asStateFlow()

    val savedPosition: ReadingPosition?
        get() = repository.getPosition()?.let { position ->
            when (val articleId = articleIdsByItem[position.itemId]) {
                null -> null
                in uiState.value.collapsedArticleIds -> ReadingPosition(articleId)
                else -> position
            }
        }

    fun onPositionChange(position: ReadingPosition) = repository.setPosition(position)

    fun onArticleHeadingClick(articleId: String) {
        val collapsed = uiState.value.collapsedArticleIds
        setCollapsed(if (articleId in collapsed) collapsed - articleId else collapsed + articleId)
    }

    fun onCollapseAllClick(currentArticleId: String) {
        setCollapsed(articleIds)
        _uiState.update { it.copy(target = ReadTarget(currentArticleId)) }
    }

    fun onExpandAllClick(currentArticleId: String) {
        setCollapsed(emptySet())
        _uiState.update { it.copy(target = ReadTarget(currentArticleId)) }
    }

    fun open(itemId: String, paragraph: Int? = null) {
        val articleId = articleIdsByItem[itemId] ?: return
        setCollapsed(uiState.value.collapsedArticleIds - articleId)
        _uiState.update { state ->
            state.copy(target = ReadTarget(itemId, paragraph?.let { ParagraphTarget(itemId, it) }))
        }
    }

    fun onTargetReached() = _uiState.update { it.copy(target = null) }

    private fun setCollapsed(collapsedArticleIds: Set<String>) {
        if (collapsedArticleIds == uiState.value.collapsedArticleIds) return
        _uiState.update { it.withCollapsed(collapsedArticleIds) }
        repository.setCollapsedArticleIds(collapsedArticleIds)
    }

    private fun ReadUiState.withCollapsed(collapsedArticleIds: Set<String>) = copy(
        items = allItems.filter {
            it is ContentItem.ArticleHeader || it.article.id !in collapsedArticleIds
        },
        collapsedArticleIds = collapsedArticleIds,
    )
}
