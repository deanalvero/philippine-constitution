package com.lowbottgames.ph.constitution.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.WindowInsetsRulers
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import kotlin.math.roundToInt

fun Modifier.fillAboveKeyboard(): Modifier = layout { measurable, constraints ->
    val width = constraints.maxWidth
    val height = constraints.maxHeight

    layout(width, height) {
        val visibleHeight = WindowInsetsRulers.Ime.current.bottom
            .current(height.toFloat())
            .roundToInt()
            .coerceIn(0, height)
        measurable.measure(Constraints.fixed(width, visibleHeight)).place(0, 0)
    }
}
