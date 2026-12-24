package com.lowbottgames.ph.constitution.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.fast_scroll

val FastScrollerWidth = 24.dp
private val ThumbHeight = 56.dp

@Composable
fun FastScroller(
    state: LazyListState,
    label: String,
    modifier: Modifier = Modifier,
) {
    val isScrollable by remember(state) {
        derivedStateOf { state.canScrollForward || state.canScrollBackward }
    }
    if (!isScrollable) return

    val description = stringResource(Res.string.fast_scroll)
    var draggedFraction by remember { mutableStateOf<Float?>(null) }
    val isDragged = draggedFraction != null

    fun scrollTo(fraction: Float) {
        val lastIndex = state.layoutInfo.totalItemsCount - 1
        state.requestScrollToItem((fraction * lastIndex).roundToInt().coerceAtLeast(0))
    }

    BoxWithConstraints(modifier = modifier.fillMaxHeight()) {
        val trackLength = with(LocalDensity.current) { (maxHeight - ThumbHeight).toPx() }
        val dragState = rememberDraggableState { delta ->
            val fraction = ((draggedFraction ?: 0f) + delta / trackLength).coerceIn(0f, 1f)
            draggedFraction = fraction
            scrollTo(fraction)
        }
        val thumbOffset = {
            val fraction = draggedFraction ?: state.scrollFraction
            IntOffset(x = 0, y = (fraction * trackLength).roundToInt())
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset { thumbOffset() }
                .size(width = FastScrollerWidth, height = ThumbHeight)
                .semantics {
                    contentDescription = description
                    stateDescription = label
                    progressBarRangeInfo = ProgressBarRangeInfo(state.scrollFraction, 0f..1f)
                    setProgress { fraction ->
                        scrollTo(fraction.coerceIn(0f, 1f))
                        true
                    }
                }
                .draggable(
                    state = dragState,
                    orientation = Orientation.Vertical,
                    startDragImmediately = true,
                    onDragStarted = { draggedFraction = state.scrollFraction },
                    onDragStopped = { draggedFraction = null },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(width = if (isDragged) 8.dp else 5.dp, height = 48.dp)
                    .background(
                        color = MaterialTheme.colorScheme.run {
                            if (isDragged) primary else outline.copy(alpha = 0.6f)
                        },
                        shape = CircleShape,
                    ),
            )
        }
        AnimatedVisibility(
            visible = isDragged,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset { thumbOffset() }
                .padding(end = FastScrollerWidth + 8.dp, top = 8.dp),
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Text(
                    text = label,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

private val LazyListState.scrollFraction: Float
    get() {
        val visibleItems = layoutInfo.visibleItemsInfo
        val first = visibleItems.firstOrNull() ?: return 0f
        val last = visibleItems.last()
        val viewportEnd = layoutInfo.viewportEndOffset - layoutInfo.afterContentPadding
        val start = first.index + (-first.offset).coerceAtLeast(0).toFloat() / first.size
        val hiddenBelow = (last.offset + last.size - viewportEnd).coerceIn(0, last.size)
        val end = last.index + 1 - hiddenBelow.toFloat() / last.size
        val scrollableItems = layoutInfo.totalItemsCount - (end - start)
        return if (scrollableItems <= 0f) 0f else (start / scrollableItems).coerceIn(0f, 1f)
    }
