package com.lowbottgames.ph.constitution.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lowbottgames.ph.constitution.data.HighlightColor
import com.lowbottgames.ph.constitution.ui.theme.highlight
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.highlight_blue
import philippineconstitution.shared.generated.resources.highlight_green
import philippineconstitution.shared.generated.resources.highlight_pink
import philippineconstitution.shared.generated.resources.highlight_yellow
import philippineconstitution.shared.generated.resources.ic_copy
import philippineconstitution.shared.generated.resources.ic_highlight_remove
import philippineconstitution.shared.generated.resources.ic_share
import philippineconstitution.shared.generated.resources.section_copy
import philippineconstitution.shared.generated.resources.section_highlight_remove
import philippineconstitution.shared.generated.resources.section_share

private val ToolbarShape = RoundedCornerShape(32.dp)

@Composable
fun SelectionToolbar(
    hasHighlights: Boolean,
    canShareText: Boolean,
    onHighlightClick: (HighlightColor) -> Unit,
    onRemoveHighlightClick: () -> Unit,
    onCopyClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = ToolbarShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 3.dp,
    ) {
        FlowRow(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HighlightColor.entries.forEach { color ->
                    HighlightColorButton(color = color, onClick = { onHighlightClick(color) })
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (hasHighlights) {
                    IconButton(onClick = onRemoveHighlightClick) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_highlight_remove),
                            contentDescription = stringResource(Res.string.section_highlight_remove),
                        )
                    }
                }
                IconButton(onClick = onCopyClick) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_copy),
                        contentDescription = stringResource(Res.string.section_copy),
                    )
                }
                if (canShareText) {
                    IconButton(onClick = onShareClick) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_share),
                            contentDescription = stringResource(Res.string.section_share),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HighlightColorButton(
    color: HighlightColor,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(color.label)
    Box(
        modifier = modifier
            .size(width = 40.dp, height = 48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(MaterialTheme.colorScheme.highlight(color), CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
        )
    }
}

private val HighlightColor.label: StringResource
    get() = when (this) {
        HighlightColor.Yellow -> Res.string.highlight_yellow
        HighlightColor.Green -> Res.string.highlight_green
        HighlightColor.Blue -> Res.string.highlight_blue
        HighlightColor.Pink -> Res.string.highlight_pink
    }
