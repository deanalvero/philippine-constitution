package com.lowbottgames.ph.constitution.ui.search

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.ic_expand_less
import philippineconstitution.shared.generated.resources.ic_expand_more
import philippineconstitution.shared.generated.resources.search_match_next
import philippineconstitution.shared.generated.resources.search_match_position
import philippineconstitution.shared.generated.resources.search_match_previous

@Composable
fun MatchNavigator(
    itemId: String,
    matchIds: List<String>,
    onMatchChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val position = matchIds.indexOf(itemId)
    if (position < 0 || matchIds.size < 2) return

    Surface(modifier = modifier, color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(
            modifier = Modifier
                .windowInsetsPadding(BottomAppBarDefaults.windowInsets)
                .padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.search_match_position, position + 1, matchIds.size),
                modifier = Modifier
                    .weight(1f)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.labelLarge,
            )
            IconButton(
                onClick = { onMatchChange(matchIds[position - 1]) },
                enabled = position > 0,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_expand_less),
                    contentDescription = stringResource(Res.string.search_match_previous),
                )
            }
            IconButton(
                onClick = { onMatchChange(matchIds[position + 1]) },
                enabled = position < matchIds.lastIndex,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_expand_more),
                    contentDescription = stringResource(Res.string.search_match_next),
                )
            }
        }
    }
}
