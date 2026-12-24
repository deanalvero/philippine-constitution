package com.lowbottgames.ph.constitution

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lowbottgames.ph.constitution.ui.AppUiState
import com.lowbottgames.ph.constitution.ui.AppViewModel
import com.lowbottgames.ph.constitution.ui.MainScreen
import com.lowbottgames.ph.constitution.ui.components.ErrorContent
import com.lowbottgames.ph.constitution.ui.components.LoadingContent
import com.lowbottgames.ph.constitution.ui.theme.ConstitutionTheme
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.load_error

@Composable
fun App(container: AppContainer) {
    val viewModel = viewModel { AppViewModel(container.constitutionRepository) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val preferences by container.readingPreferencesRepository.preferences.collectAsStateWithLifecycle()

    ConstitutionTheme(theme = preferences.theme) {
        Surface(modifier = Modifier.fillMaxSize()) {
            when (val state = uiState) {
                AppUiState.Loading -> LoadingContent()
                AppUiState.Error -> ErrorContent(
                    message = stringResource(Res.string.load_error),
                    onRetry = viewModel::load,
                )
                is AppUiState.Ready -> MainScreen(
                    constitution = state.constitution,
                    container = container,
                )
            }
        }
    }
}
