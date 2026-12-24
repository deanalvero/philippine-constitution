package com.lowbottgames.ph.constitution.ui.read

import androidx.lifecycle.ViewModel
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.ReadingPosition
import com.lowbottgames.ph.constitution.data.ReadingProgressRepository
import com.lowbottgames.ph.constitution.ui.components.ReaderState

class ReadViewModel(
    constitution: Constitution,
    private val repository: ReadingProgressRepository,
) : ViewModel() {

    val reader = ReaderState(
        constitution = constitution,
        collapsedArticleIds = repository.getCollapsedArticleIds(),
        onCollapsedArticleIdsChange = repository::setCollapsedArticleIds,
    )

    val savedPosition: ReadingPosition?
        get() = repository.getPosition()?.let { position ->
            when (val articleId = reader.articleIdOf(position.itemId)) {
                null -> null
                in reader.collapsedArticleIds -> ReadingPosition(articleId)
                else -> position
            }
        }

    fun onPositionChange(position: ReadingPosition) = repository.setPosition(position)
}
