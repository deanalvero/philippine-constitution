package com.lowbottgames.ph.constitution.data

import kotlinx.serialization.Serializable

@Serializable
data class Constitution(val articles: List<Article>)

@Serializable
data class Article(
    val id: String,
    val label: String,
    val number: Int? = null,
    val title: String? = null,
    val groups: List<SectionGroup>,
)

@Serializable
data class SectionGroup(
    val code: String? = null,
    val heading: String? = null,
    val sections: List<Section>,
) {
    val label: String?
        get() = heading?.let { if (code == null) it else "$code. $it" }
}

@Serializable
data class Section(
    val id: String,
    val number: Int? = null,
    val paragraphs: List<String>,
) {
    val label: String?
        get() = number?.let { "Section $it" }
}
