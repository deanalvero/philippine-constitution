package com.lowbottgames.ph.constitution.ui.study

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.SOURCE_TITLE
import com.lowbottgames.ph.constitution.data.toClauses
import kotlin.math.ceil

private const val IMAGE_WIDTH = 1080
private const val MARGIN = 88f
private const val ACCENT_WIDTH = 16f

private class PlacedText(val layout: TextLayoutResult, val offset: Offset)

fun createSectionImage(
    item: ContentItem.SectionBody,
    textMeasurer: TextMeasurer,
    colors: ColorScheme,
    fontFamily: FontFamily,
): ImageBitmap {
    val density = Density(1f)
    val texts = mutableListOf<PlacedText>()
    var y = MARGIN

    fun place(text: String, style: TextStyle, x: Float = MARGIN): TextLayoutResult {
        val layout = textMeasurer.measure(
            text = text,
            style = style.copy(fontFamily = fontFamily),
            constraints = Constraints(maxWidth = (IMAGE_WIDTH - MARGIN - x).toInt()),
            layoutDirection = LayoutDirection.Ltr,
            density = density,
        )
        texts += PlacedText(layout, Offset(x, y))
        return layout
    }

    val titleStyle = TextStyle(colors.primary, 46.sp, FontWeight.Bold, lineHeight = 1.3.em)
    val captionStyle = TextStyle(colors.onSurfaceVariant, 30.sp, lineHeight = 1.4.em)
    val bodySize = when (item.section.paragraphs.sumOf { it.length }) {
        in 0..600 -> 42
        in 601..1500 -> 36
        else -> 30
    }
    val bodyStyle = TextStyle(colors.onSurface, bodySize.sp, lineHeight = 1.5.em)
    val markerWidth = bodySize * 2f

    y += place(item.citation, titleStyle).size.height
    item.article.title?.let { y += place(it, captionStyle).size.height }
    y += bodySize

    item.section.toClauses().forEach { clause ->
        val markerX = MARGIN + (clause.level - 1).coerceAtLeast(0) * markerWidth
        clause.marker?.let { place(it, bodyStyle, markerX) }
        val textX = if (clause.level == 0) MARGIN else markerX + markerWidth
        y += place(clause.text, bodyStyle, textX).size.height + bodySize / 2f
    }

    y += bodySize / 2f
    y += place(SOURCE_TITLE, captionStyle).size.height + MARGIN

    val height = ceil(y).toInt()
    val image = ImageBitmap(IMAGE_WIDTH, height)
    CanvasDrawScope().draw(
        density = density,
        layoutDirection = LayoutDirection.Ltr,
        canvas = Canvas(image),
        size = Size(IMAGE_WIDTH.toFloat(), height.toFloat()),
    ) {
        drawRect(colors.surface)
        drawRect(colors.primary, size = Size(ACCENT_WIDTH, size.height))
        texts.forEach { drawText(it.layout, topLeft = it.offset) }
    }
    return image
}
