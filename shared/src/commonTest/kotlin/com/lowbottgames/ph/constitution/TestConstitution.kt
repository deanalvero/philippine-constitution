package com.lowbottgames.ph.constitution

import com.lowbottgames.ph.constitution.data.Article
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.Section
import com.lowbottgames.ph.constitution.data.SectionGroup

val testConstitution = Constitution(
    articles = listOf(
        Article(
            id = "preamble",
            label = "Preamble",
            groups = listOf(
                SectionGroup(
                    sections = listOf(
                        Section(id = "preamble-text", paragraphs = listOf("We, the sovereign Filipino people")),
                    ),
                ),
            ),
        ),
        Article(
            id = "article-3",
            label = "Article III",
            number = 3,
            title = "Bill of Rights",
            groups = listOf(
                SectionGroup(
                    sections = listOf(
                        section(3, 1, "No person shall be deprived without due process of law."),
                        section(3, 2, "(1) The people’s right (a) to be secure.", "(2) Another paragraph."),
                    ),
                ),
            ),
        ),
        Article(
            id = "article-9",
            label = "Article IX",
            number = 9,
            title = "Constitutional Commissions",
            groups = listOf(
                SectionGroup(
                    code = "A",
                    heading = "Common Provisions",
                    sections = listOf(
                        Section("article-9-a-section-1", 1, listOf("The Constitutional Commissions.")),
                    ),
                ),
                SectionGroup(
                    code = "B",
                    heading = "The Civil Service Commission",
                    sections = listOf(
                        Section("article-9-b-section-1", 1, listOf("The Civil Service.")),
                        Section("article-9-b-section-2", 2, listOf("The civil service embraces all branches.")),
                    ),
                ),
            ),
        ),
    ),
)

private fun section(article: Int, number: Int, vararg paragraphs: String) = Section(
    id = "article-$article-section-$number",
    number = number,
    paragraphs = paragraphs.toList(),
)
