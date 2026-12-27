package com.lowbottgames.ph.constitution.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.VerticalDragHandle
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneExpansionState
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldDestinationItem
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldScope
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import androidx.window.core.layout.WindowSizeClass
import kotlinx.coroutines.launch

private const val MEDIUM_LIST_PANE_PROPORTION = 0.4f

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun rememberListDetailNavigator(
    startsAtDetail: Boolean = false,
    scaffoldDirective: PaneScaffoldDirective =
        calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth(currentWindowAdaptiveInfoV2()),
): ThreePaneScaffoldNavigator<Nothing> = rememberListDetailPaneScaffoldNavigator(
    scaffoldDirective = scaffoldDirective,
    initialDestinationHistory = listOfNotNull(
        ThreePaneScaffoldDestinationItem(ListDetailPaneScaffoldRole.List),
        ThreePaneScaffoldDestinationItem<Nothing>(ListDetailPaneScaffoldRole.Detail)
            .takeIf { startsAtDetail },
    ),
)

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun ListDetailLayout(
    navigator: ThreePaneScaffoldNavigator<*>,
    listPane: @Composable () -> Unit,
    detailPane: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val backState = rememberNavigationEventState(NavigationEventInfo.None)
    val transition = backState.transitionState
    val isExpanded = currentWindowAdaptiveInfoV2().windowSizeClass
        .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)

    NavigationBackHandler(
        state = backState,
        isBackEnabled = navigator.canNavigateBack(),
        onBackCancelled = { scope.launch { navigator.seekBack(fraction = 0f) } },
        onBackCompleted = { scope.launch { navigator.navigateBack() } },
    )

    if (transition is NavigationEventTransitionState.InProgress) {
        LaunchedEffect(transition) {
            navigator.seekBack(fraction = transition.latestEvent.progress)
        }
    }

    ListDetailPaneScaffold(
        directive = navigator.scaffoldDirective,
        scaffoldState = navigator.scaffoldState,
        listPane = {
            AnimatedPane(
                modifier = if (isExpanded) {
                    Modifier
                } else {
                    Modifier.preferredWidth(MEDIUM_LIST_PANE_PROPORTION)
                },
            ) {
                listPane()
            }
        },
        detailPane = { AnimatedPane { detailPane() } },
        modifier = modifier,
        paneExpansionDragHandle = { PaneDragHandle(it) },
    )
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun ThreePaneScaffoldScope.PaneDragHandle(state: PaneExpansionState) {
    val interactionSource = remember { MutableInteractionSource() }
    VerticalDragHandle(
        modifier = Modifier.paneExpansionDraggable(
            state = state,
            minTouchTargetSize = LocalMinimumInteractiveComponentSize.current,
            interactionSource = interactionSource,
        ),
        interactionSource = interactionSource,
    )
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
val ThreePaneScaffoldNavigator<*>.isSinglePane: Boolean
    get() = scaffoldDirective.maxHorizontalPartitions == 1
