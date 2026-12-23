package com.lowbottgames.ph.constitution.ui

import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.lowbottgames.ph.constitution.AppContainer
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.ui.read.ReadScreen
import com.lowbottgames.ph.constitution.ui.search.SearchScreen
import com.lowbottgames.ph.constitution.ui.settings.SettingsScreen
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.destination_read
import philippineconstitution.shared.generated.resources.destination_search
import philippineconstitution.shared.generated.resources.destination_settings
import philippineconstitution.shared.generated.resources.ic_article
import philippineconstitution.shared.generated.resources.ic_search
import philippineconstitution.shared.generated.resources.ic_settings

private enum class Destination(val label: StringResource, val icon: DrawableResource) {
    Read(Res.string.destination_read, Res.drawable.ic_article),
    Search(Res.string.destination_search, Res.drawable.ic_search),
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
    val textSizes by container.textSizeRepository.textSizes.collectAsStateWithLifecycle()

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
        stateHolder.SaveableStateProvider(destination.name) {
            when (destination) {
                Destination.Read -> ReadScreen(constitution, textSizes)
                Destination.Search -> SearchScreen(constitution, textSizes)
                Destination.Settings ->
                    SettingsScreen(container.textSizeRepository, container.appInfo)
            }
        }
    }
}
