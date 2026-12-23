package com.lowbottgames.ph.constitution.data

sealed interface ContentItem {
    val id: String
    val article: Article

    data class ArticleHeader(override val article: Article) : ContentItem {
        override val id: String = article.id
    }

    data class GroupHeader(
        override val article: Article,
        val group: SectionGroup,
        val label: String,
    ) : ContentItem {
        override val id: String = "${group.sections.first().id}-heading"
    }

    data class SectionBody(
        override val article: Article,
        val group: SectionGroup,
        val section: Section,
    ) : ContentItem {
        override val id: String = section.id

        val citation: String = buildString {
            append(article.label)
            group.code?.let { append("-").append(it) }
            section.label?.let { append(", ").append(it) }
        }
    }
}

fun Article.toContentItems(): List<ContentItem> = buildList {
    groups.forEach { group ->
        group.label?.let { add(ContentItem.GroupHeader(this@toContentItems, group, it)) }
        group.sections.forEach { add(ContentItem.SectionBody(this@toContentItems, group, it)) }
    }
}

fun Constitution.toContentItems(): List<ContentItem> = articles.flatMap { article ->
    listOf(ContentItem.ArticleHeader(article)) + article.toContentItems()
}
