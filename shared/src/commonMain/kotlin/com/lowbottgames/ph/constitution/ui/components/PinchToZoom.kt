package com.lowbottgames.ph.constitution.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.exp

fun Modifier.pinchToZoom(onZoom: (Float) -> Unit): Modifier = pointerInput(onZoom) {
    awaitEachGesture {
        do {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val zoom = event.zoom()
            if (zoom != null) {
                if (zoom != 1f) onZoom(zoom)
                event.changes.forEach { it.consume() }
            }
        } while (event.changes.any { it.pressed })
    }
}

private fun PointerEvent.zoom(): Float? = when {
    type == PointerEventType.Scroll && keyboardModifiers.isCtrlPressed ->
        exp(-changes.first().scrollDelta.y * WHEEL_ZOOM_SPEED)
    changes.count { it.pressed } > 1 -> calculateZoom()
    else -> null
}

private const val WHEEL_ZOOM_SPEED = 0.1f
