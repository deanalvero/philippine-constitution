package com.lowbottgames.ph.constitution.search

import com.lowbottgames.ph.constitution.data.Article
import com.lowbottgames.ph.constitution.data.ContentItem

internal data class Citation(
    val article: String,
    val groupCode: String? = null,
    val section: Int? = null,
    val paragraph: String? = null,
    val isCertain: Boolean = true,
) {
    fun matches(item: ContentItem): Boolean = matchesArticle(item.article) && when (item) {
        is ContentItem.ArticleHeader -> groupCode == null && section == null
        is ContentItem.GroupHeader -> matchesGroup(item.group.code) && section == null
        is ContentItem.SectionBody ->
            matchesGroup(item.group.code) && (section == null || section == item.section.number)
    }

    private fun matchesArticle(candidate: Article): Boolean = candidate.number != null &&
        (article == candidate.number.toString() ||
            article.equals(candidate.label.substringAfterLast(' '), ignoreCase = true) ||
            article.equals(candidate.title?.removePrefix("The "), ignoreCase = true))

    private fun matchesGroup(candidate: String?): Boolean =
        groupCode == null || groupCode.equals(candidate, ignoreCase = true)

    companion object {
        private const val ARTICLE = """art(?:icle)?(?:\.\s*|\s+|(?=\d))""" +
            """([ivx]+(?![0-9a-z])|\d{1,2}(?!\d))(?:[\s(-]*([a-d])(?![0-9a-z])\)?)?"""
        private const val SECTION =
            """(?:sec(?:tion)?\.?|§)\s*(\d{1,2})(?!\d)((?:\s*\([0-9a-z]{1,2}\))*)"""
        private const val PARAGRAPH = """par(?:agraph|a)?(?:\.\s*|\s+|(?=[\d(]))""" +
            """\(?(\d{1,2}|[a-z])(?![0-9a-z])\)?((?:\s*\([0-9a-z]{1,2}\))*)"""

        private val component = Regex("$ARTICLE|$SECTION|$PARAGRAPH", RegexOption.IGNORE_CASE)
        private val separators =
            Regex("""^(?:[\s.,]|of\b|the\b)+|[\s.,]+$""", RegexOption.IGNORE_CASE)
        private val whitespace = Regex("""\s+""")

        private val shorthand = Regex(
            """^([ivx]+|\d{1,2})(?:-?([a-d]))?[.:](\d{1,2})$""",
            RegexOption.IGNORE_CASE,
        )

        fun parse(query: String): Citation? = parseShorthand(query) ?: parseComponents(query)

        private fun parseShorthand(query: String): Citation? = shorthand.find(query)?.let { match ->
            val (article, groupCode, section) = match.destructured
            Citation(article, groupCode.ifEmpty { null }, section.toInt(), isCertain = false)
        }

        private fun parseComponents(query: String): Citation? {
            val matches = component.findAll(query).toList()
            fun values(group: Int) = matches.mapNotNull { match ->
                match.groups[group]?.value?.replace(whitespace, "")?.ifEmpty { null }
            }

            val articles = values(1)
            val sections = values(3)
            if (articles.size > 1 || sections.size > 1) return null

            val section = sections.firstOrNull()?.toInt()
            val paragraph = (values(4) + values(5).map { "($it)" } + values(6)).joinToString("")
            val rest = component.replace(query, " ").replace(separators, "")
            val title = rest.takeIf { it.isNotEmpty() && section != null }
            return when {
                articles.isEmpty() -> title?.let {
                    Citation(it, null, section, paragraph.ifEmpty { null }, isCertain = false)
                }
                rest.isNotEmpty() -> null
                else -> Citation(
                    article = articles.first(),
                    groupCode = values(2).firstOrNull(),
                    section = section,
                    paragraph = paragraph.ifEmpty { null },
                )
            }
        }
    }
}
