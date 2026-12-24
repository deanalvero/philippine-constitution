package com.lowbottgames.ph.constitution.search

import com.lowbottgames.ph.constitution.data.Article
import com.lowbottgames.ph.constitution.data.ContentItem

internal data class Citation(
    val article: String,
    val groupCode: String? = null,
    val section: Int? = null,
    val isShorthand: Boolean = false,
) {
    fun matches(item: ContentItem): Boolean = matchesArticle(item.article) && when (item) {
        is ContentItem.ArticleHeader -> groupCode == null && section == null
        is ContentItem.GroupHeader -> matchesGroup(item.group.code) && section == null
        is ContentItem.SectionBody ->
            matchesGroup(item.group.code) && (section == null || section == item.section.number)
    }

    private fun matchesArticle(candidate: Article): Boolean = candidate.number != null &&
        (article == candidate.number.toString() ||
            article.equals(candidate.label.substringAfterLast(' '), ignoreCase = true))

    private fun matchesGroup(candidate: String?): Boolean =
        groupCode == null || groupCode.equals(candidate, ignoreCase = true)

    companion object {
        private const val ARTICLE =
            """(?:article|art)(?:\.\s*|\s+|(?=\d))([ivx]+|\d{1,2})(?:[\s(-]*([a-d])\)?)?"""
        private const val SECTION =
            """(?:section|sec|§)(?:\.\s*|\s*)(\d{1,2})(?:\s*\([0-9a-z]{1,2}\))*"""

        private val articleFirst =
            Regex("""^$ARTICLE(?:[\s.,]*$SECTION)?[\s.,]*$""", RegexOption.IGNORE_CASE)
        private val sectionFirst =
            Regex("""^$SECTION[\s.,]*(?:of\s+)?$ARTICLE[\s.,]*$""", RegexOption.IGNORE_CASE)

        private val shorthand = Regex(
            """^([ivx]+|\d{1,2})(?:-?([a-d]))?[.:](\d{1,2})$""",
            RegexOption.IGNORE_CASE,
        )

        fun parse(query: String): Citation? {
            shorthand.find(query)?.let { match ->
                val (article, groupCode, section) = match.destructured
                return Citation(article, groupCode.ifEmpty { null }, section.toInt(), isShorthand = true)
            }
            articleFirst.find(query)?.let { match ->
                val (article, groupCode, section) = match.destructured
                return Citation(article, groupCode.ifEmpty { null }, section.toIntOrNull())
            }
            return sectionFirst.find(query)?.let { match ->
                val (section, article, groupCode) = match.destructured
                Citation(article, groupCode.ifEmpty { null }, section.toInt())
            }
        }
    }
}
