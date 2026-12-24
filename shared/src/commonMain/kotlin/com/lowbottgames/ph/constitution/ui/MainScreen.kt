package com.lowbottgames.ph.constitution.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.lowbottgames.ph.constitution.AppContainer
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.ui.quiz.QuizScreen
import com.lowbottgames.ph.constitution.ui.read.ReadScreen
import com.lowbottgames.ph.constitution.ui.read.ReadViewModel
import com.lowbottgames.ph.constitution.ui.saved.SavedEntry
import com.lowbottgames.ph.constitution.ui.saved.SavedScreen
import com.lowbottgames.ph.constitution.ui.search.SearchScreen
import com.lowbottgames.ph.constitution.ui.settings.SettingsScreen
import com.lowbottgames.ph.constitution.ui.study.StudyDialogs
import com.lowbottgames.ph.constitution.ui.study.StudyViewModel
import com.lowbottgames.ph.constitution.ui.study.rememberStudyState
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.destination_quiz
import philippineconstitution.shared.generated.resources.destination_read
import philippineconstitution.shared.generated.resources.destination_saved
import philippineconstitution.shared.generated.resources.destination_search
import philippineconstitution.shared.generated.resources.destination_settings
import philippineconstitution.shared.generated.resources.ic_article
import philippineconstitution.shared.generated.resources.ic_bookmarks
import philippineconstitution.shared.generated.resources.ic_quiz
import philippineconstitution.shared.generated.resources.ic_search
import philippineconstitution.shared.generated.resources.ic_settings

private enum class Destination(val label: StringResource, val icon: DrawableResource) {
    Read(Res.string.destination_read, Res.drawable.ic_article),
    Search(Res.string.destination_search, Res.drawable.ic_search),
    Saved(Res.string.destination_saved, Res.drawable.ic_bookmarks),
    Quiz(Res.string.destination_quiz, Res.drawable.ic_quiz),
    Settings(Res.string.destination_settings, Res.drawable.ic_settings),
}

@Composable
fun MainScreen(
    constitution: Constitution,
    container: AppContainer,
    modifier: Modifier = Modifier,
) {
    var destination by rememberSaveable { mutableStateOf(Destination.Read) }
    val stateHolder = rememberSaveableStateHolder()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val viewModel = viewModel { MainViewModel(container.readingPreferencesRepository) }
    val readViewModel = viewModel {
        ReadViewModel(constitution, container.readingProgressRepository)
    }
    val studyViewModel = viewModel { StudyViewModel(constitution, container.studyRepository) }
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val study = rememberStudyState(studyViewModel, container.shareService, snackbarHostState)
    val onZoom = remember(viewModel) { viewModel::onZoom }
    val openInReader = { itemId: String, paragraph: Int? ->
        readViewModel.reader.open(itemId, paragraph)
        destination = Destination.Read
    }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = destination != Destination.Read,
        onBackCompleted = { destination = Destination.Read },
    )

    NavigationSuiteScaffold(
        modifier = modifier,
        navigationSuiteItems = {
            Destination.entries.forEach { item ->
                item(
                    selected = item == destination,
                    onClick = { destination = item },
                    icon = { Icon(painterResource(item.icon), contentDescription = null) },
                    label = { Text(stringResource(item.label)) },
                )
            }
        },
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            stateHolder.SaveableStateProvider(destination.name) {
                when (destination) {
                    Destination.Read -> ReadScreen(
                        constitution = constitution,
                        viewModel = readViewModel,
                        preferences = preferences,
                        study = study,
                        onZoom = onZoom,
                    )
                    Destination.Search -> SearchScreen(
                        constitution = constitution,
                        recentSearchesRepository = container.recentSearchesRepository,
                        preferences = preferences,
                        study = study,
                        onZoom = onZoom,
                    )
                    Destination.Saved -> SavedScreen(
                        constitution = constitution,
                        studyRepository = container.studyRepository,
                        preferences = preferences,
                        snackbarHostState = snackbarHostState,
                        snackbarScope = scope,
                        onEntryClick = { entry ->
                            openInReader(
                                entry.item.id,
                                (entry as? SavedEntry.HighlightedText)?.highlight?.passage?.paragraph,
                            )
                        },
                    )
                    Destination.Quiz -> QuizScreen(
                        constitution = constitution,
                        repository = container.quizRepository,
                        onReadClick = { sectionId -> openInReader(sectionId, null) },
                    )
                    Destination.Settings ->
                        SettingsScreen(container.readingPreferencesRepository, container.appInfo)
                }
            }
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            )
        }
    }

    StudyDialogs(state = study, preferences = preferences)
}
