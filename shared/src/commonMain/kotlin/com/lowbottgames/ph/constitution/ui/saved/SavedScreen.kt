package com.lowbottgames.ph.constitution.ui.saved

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.ReadingPreferences
import com.lowbottgames.ph.constitution.data.StudyRepository
import com.lowbottgames.ph.constitution.ui.components.CenteredMessage
import com.lowbottgames.ph.constitution.ui.components.ListDetailLayout
import com.lowbottgames.ph.constitution.ui.components.ReaderPane
import com.lowbottgames.ph.constitution.ui.components.ReaderTargetEffect
import com.lowbottgames.ph.constitution.ui.components.ReadingMaxWidth
import com.lowbottgames.ph.constitution.ui.components.isSinglePane
import com.lowbottgames.ph.constitution.ui.components.rememberListDetailNavigator
import com.lowbottgames.ph.constitution.ui.study.StudyState
import com.lowbottgames.ph.constitution.ui.theme.highlight
import com.lowbottgames.ph.constitution.ui.theme.sectionTextStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.action_delete
import philippineconstitution.shared.generated.resources.action_undo
import philippineconstitution.shared.generated.resources.destination_saved
import philippineconstitution.shared.generated.resources.ic_delete
import philippineconstitution.shared.generated.resources.message_deleted
import philippineconstitution.shared.generated.resources.saved_bookmarks
import philippineconstitution.shared.generated.resources.saved_empty_bookmarks
import philippineconstitution.shared.generated.resources.saved_empty_highlights
import philippineconstitution.shared.generated.resources.saved_empty_notes
import philippineconstitution.shared.generated.resources.saved_highlights
import philippineconstitution.shared.generated.resources.saved_notes
import philippineconstitution.shared.generated.resources.saved_select_item

private enum class SavedTab(val label: StringResource, val emptyMessage: StringResource) {
    Bookmarks(Res.string.saved_bookmarks, Res.string.saved_empty_bookmarks),
    Highlights(Res.string.saved_highlights, Res.string.saved_empty_highlights),
    Notes(Res.string.saved_notes, Res.string.saved_empty_notes),
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun SavedScreen(
    constitution: Constitution,
    studyRepository: StudyRepository,
    preferences: ReadingPreferences,
    study: StudyState,
    snackbarHostState: SnackbarHostState,
    snackbarScope: CoroutineScope,
    onZoom: (Float) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SavedViewModel = viewModel {
        SavedViewModel(constitution, studyRepository, createSavedStateHandle())
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val reader = viewModel.reader
    val readerListState = rememberLazyListState()
    val navigator = rememberListDetailNavigator(
        scaffoldDirective = calculatePaneScaffoldDirective(currentWindowAdaptiveInfoV2()),
    )
    val scope = rememberCoroutineScope()

    ReaderTargetEffect(reader, readerListState)

    ListDetailLayout(
        navigator = navigator,
        modifier = modifier,
        listPane = {
            SavedContent(
                uiState = uiState,
                preferences = preferences,
                openedEntryId = viewModel.openedEntryId.takeUnless { navigator.isSinglePane },
                onEntryClick = { entry ->
                    viewModel.onEntryClick(entry)
                    scope.launch { navigator.navigateTo(ListDetailPaneScaffoldRole.Detail) }
                },
                onDeleteClick = { entry ->
                    viewModel.delete(entry)
                    snackbarScope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        val result = snackbarHostState.showSnackbar(
                            message = getString(Res.string.message_deleted),
                            actionLabel = getString(Res.string.action_undo),
                            duration = SnackbarDuration.Long,
                        )
                        if (result == SnackbarResult.ActionPerformed) viewModel.restore(entry)
                    }
                },
            )
        },
        detailPane = {
            if (viewModel.openedEntryId == null) {
                CenteredMessage(stringResource(Res.string.saved_select_item))
            } else {
                ReaderPane(
                    reader = reader,
                    listState = readerListState,
                    preferences = preferences,
                    study = study,
                    showBackButton = navigator.isSinglePane,
                    onBackClick = { scope.launch { navigator.navigateBack() } },
                    onZoom = onZoom,
                )
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SavedContent(
    uiState: SavedUiState,
    preferences: ReadingPreferences,
    openedEntryId: String?,
    onEntryClick: (SavedEntry) -> Unit,
    onDeleteClick: (SavedEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState { SavedTab.entries.size }

    Scaffold(
        modifier = modifier,
        topBar = {
            Column {
                TopAppBar(title = { Text(stringResource(Res.string.destination_saved)) })
                PrimaryTabRow(selectedTabIndex = pagerState.currentPage) {
                    SavedTab.entries.forEachIndexed { index, tab ->
                        Tab(
                            selected = index == pagerState.currentPage,
                            onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                            text = { Text(stringResource(tab.label)) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            val tab = SavedTab.entries[page]
            val entries = when (tab) {
                SavedTab.Bookmarks -> uiState.bookmarks
                SavedTab.Highlights -> uiState.highlights
                SavedTab.Notes -> uiState.notes
            }
            if (entries.isEmpty()) {
                CenteredMessage(
                    text = stringResource(tab.emptyMessage),
                    modifier = Modifier.padding(innerPadding),
                )
            } else {
                SavedEntryList(
                    entries = entries,
                    preferences = preferences,
                    openedEntryId = openedEntryId,
                    contentPadding = innerPadding,
                    onEntryClick = onEntryClick,
                    onDeleteClick = onDeleteClick,
                )
            }
        }
    }
}

@Composable
private fun SavedEntryList(
    entries: List<SavedEntry>,
    preferences: ReadingPreferences,
    openedEntryId: String?,
    contentPadding: PaddingValues,
    onEntryClick: (SavedEntry) -> Unit,
    onDeleteClick: (SavedEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items(entries, key = { it.id }) { entry ->
            Column(modifier = Modifier.widthIn(max = ReadingMaxWidth).animateItem()) {
                SavedEntryItem(
                    entry = entry,
                    preferences = preferences,
                    selected = entry.id == openedEntryId,
                    onClick = { onEntryClick(entry) },
                    onDeleteClick = { onDeleteClick(entry) },
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun SavedEntryItem(
    entry: SavedEntry,
    preferences: ReadingPreferences,
    selected: Boolean,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = sectionTextStyle(preferences)

    ListItem(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        leadingContent = (entry as? SavedEntry.HighlightedText)?.let {
            {
                Box(
                    modifier = Modifier.size(20.dp).background(
                        color = MaterialTheme.colorScheme.highlight(it.highlight.color),
                        shape = CircleShape,
                    ),
                )
            }
        },
        trailingContent = {
            IconButton(onClick = onDeleteClick) {
                Icon(
                    painter = painterResource(Res.drawable.ic_delete),
                    contentDescription = stringResource(Res.string.action_delete),
                )
            }
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = entry.citation, fontWeight = FontWeight.Bold, style = style)
            Text(text = entry.text, maxLines = 4, overflow = TextOverflow.Ellipsis, style = style)
        }
    }
}
