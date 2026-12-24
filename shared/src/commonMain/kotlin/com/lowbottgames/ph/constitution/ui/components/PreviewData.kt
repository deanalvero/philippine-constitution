package com.lowbottgames.ph.constitution.ui.components

import com.lowbottgames.ph.constitution.data.Article
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.Section
import com.lowbottgames.ph.constitution.data.SectionGroup
import com.lowbottgames.ph.constitution.data.toContentItems

internal val previewItems: List<ContentItem> = Constitution(
    articles = listOf(
        Article(
            id = "article-3",
            label = "Article III",
            number = 3,
            title = "Bill of Rights",
            groups = listOf(
                SectionGroup(
                    sections = listOf(
                        Section(
                            id = "article-3-section-3",
                            number = 3,
                            paragraphs = listOf(
                                "(1) The privacy of communication and correspondence shall be inviolable " +
                                    "except upon lawful order of the court, or when public safety or order " +
                                    "requires otherwise as prescribed by law.",
                                "(2) Any evidence obtained in violation of this or the preceding section " +
                                    "shall be inadmissible for any purpose in any proceeding.",
                            ),
                        ),
                    ),
                ),
            ),
        ),
    ),
).toContentItems()
