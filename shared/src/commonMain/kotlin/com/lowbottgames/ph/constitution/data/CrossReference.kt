package com.lowbottgames.ph.constitution.data

data class CrossReference(
    val paragraph: Int,
    val range: IntRange,
    val sectionId: String,
    val targetParagraph: Int? = null,
)

private val sectionReference = Regex(
    """(?:paragraphs?\s+\(?(\d+)\)?(?:\s+and\s+\(\d+\))?,\s+)?Section\s+(\d+)""" +
        """(?:(?:,|\s+of)\s+Article\s+([IVX]+(?:-[A-D])?)|\s+of\s+this\s+Article|\s+hereof)""",
)
private val precedingSection = Regex("""the\s+preceding\s+section""")

class CrossReferences(items: List<ContentItem>) {

    private val sections = items.filterIsInstance<ContentItem.SectionBody>()
    private val sectionsByCitation = sections.associateBy { it.citation }

    fun findIn(item: ContentItem.SectionBody): List<CrossReference> =
        item.section.paragraphs.flatMapIndexed { index, text ->
            findSections(item, index, text) + findPrecedingSection(item, index, text)
        }

    private fun findSections(
        item: ContentItem.SectionBody,
        paragraph: Int,
        text: String,
    ): List<CrossReference> = sectionReference.findAll(text).mapNotNull { match ->
        val article = match.groups[3]?.let { "Article ${it.value}" }
            ?: item.citation.substringBefore(", ")
        val target = sectionsByCitation["$article, Section ${match.groupValues[2]}"]
        target?.let {
            CrossReference(
                paragraph = paragraph,
                range = match.range,
                sectionId = it.id,
                targetParagraph = match.groups[1]?.let { number ->
                    it.section.paragraphAt("(${number.value})")
                },
            )
        }
    }.toList()

    private fun findPrecedingSection(
        item: ContentItem.SectionBody,
        paragraph: Int,
        text: String,
    ): List<CrossReference> {
        val target = sections.getOrNull(sections.indexOf(item) - 1)
            ?.takeIf { it.article.id == item.article.id && it.group.code == item.group.code }
            ?: return emptyList()
        return precedingSection.findAll(text)
            .map { CrossReference(paragraph, it.range, target.id) }
            .toList()
    }
}
