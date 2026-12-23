package com.lowbottgames.ph.constitution.ui.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lowbottgames.ph.constitution.AppInfo
import com.lowbottgames.ph.constitution.data.TextSizeRepository
import com.lowbottgames.ph.constitution.data.TextSizes
import com.lowbottgames.ph.constitution.ui.components.ReadingMaxWidth
import com.lowbottgames.ph.constitution.ui.components.readingTextStyle
import com.lowbottgames.ph.constitution.ui.theme.ConstitutionTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.destination_settings
import philippineconstitution.shared.generated.resources.settings_about
import philippineconstitution.shared.generated.resources.settings_article_text_size
import philippineconstitution.shared.generated.resources.settings_contact
import philippineconstitution.shared.generated.resources.settings_contact_summary
import philippineconstitution.shared.generated.resources.settings_feedback
import philippineconstitution.shared.generated.resources.settings_general
import philippineconstitution.shared.generated.resources.settings_link_error
import philippineconstitution.shared.generated.resources.settings_privacy
import philippineconstitution.shared.generated.resources.settings_privacy_summary
import philippineconstitution.shared.generated.resources.settings_rating
import philippineconstitution.shared.generated.resources.settings_rating_summary
import philippineconstitution.shared.generated.resources.settings_section_text_size
import philippineconstitution.shared.generated.resources.settings_text_size_sample
import philippineconstitution.shared.generated.resources.settings_version

private const val CONTACT_URI = "mailto:lowbottgames@gmail.com"

@Composable
fun SettingsScreen(
    textSizeRepository: TextSizeRepository,
    appInfo: AppInfo,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel { SettingsViewModel(textSizeRepository) },
) {
    val textSizes by viewModel.textSizes.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val linkError = stringResource(Res.string.settings_link_error)

    SettingsContent(
        textSizes = textSizes,
        appInfo = appInfo,
        snackbarHostState = snackbarHostState,
        onArticleTextSizeChange = viewModel::onArticleTextSizeChange,
        onSectionTextSizeChange = viewModel::onSectionTextSizeChange,
        onLinkClick = { uri ->
            runCatching { uriHandler.openUri(uri) }
                .onFailure { scope.launch { snackbarHostState.showSnackbar(linkError) } }
        },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsContent(
    textSizes: TextSizes,
    appInfo: AppInfo,
    snackbarHostState: SnackbarHostState,
    onArticleTextSizeChange: (Int) -> Unit,
    onSectionTextSizeChange: (Int) -> Unit,
    onLinkClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(Res.string.destination_settings)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(modifier = Modifier.widthIn(max = ReadingMaxWidth)) {
                SettingsHeading(stringResource(Res.string.settings_general))
                TextSizeSetting(
                    title = stringResource(Res.string.settings_article_text_size),
                    size = textSizes.article,
                    onSizeChange = onArticleTextSizeChange,
                )
                TextSizeSetting(
                    title = stringResource(Res.string.settings_section_text_size),
                    size = textSizes.section,
                    onSizeChange = onSectionTextSizeChange,
                )

                SettingsHeading(stringResource(Res.string.settings_feedback))
                appInfo.storeUrl?.let { storeUrl ->
                    SettingsLink(
                        title = stringResource(Res.string.settings_rating),
                        summary = stringResource(Res.string.settings_rating_summary),
                        onClick = { onLinkClick(storeUrl) },
                    )
                }
                SettingsLink(
                    title = stringResource(Res.string.settings_contact),
                    summary = stringResource(Res.string.settings_contact_summary),
                    onClick = { onLinkClick(CONTACT_URI) },
                )

                SettingsHeading(stringResource(Res.string.settings_about))
                SettingsInfo(
                    title = stringResource(Res.string.settings_privacy),
                    summary = stringResource(Res.string.settings_privacy_summary),
                )
                appInfo.versionName?.let { versionName ->
                    SettingsInfo(
                        title = stringResource(Res.string.settings_version),
                        summary = versionName,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun SettingsContentPreview() {
    ConstitutionTheme(darkTheme = false) {
        SettingsContent(
            textSizes = TextSizes(article = 20, section = 14),
            appInfo = AppInfo(versionName = "2.0", storeUrl = "https://play.google.com/store"),
            snackbarHostState = remember { SnackbarHostState() },
            onArticleTextSizeChange = {},
            onSectionTextSizeChange = {},
            onLinkClick = {},
        )
    }
}

@Composable
private fun SettingsHeading(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .padding(start = 16.dp, top = 24.dp, end = 16.dp, bottom = 8.dp)
            .semantics { heading() },
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleSmall,
    )
}

@Composable
private fun TextSizeSetting(
    title: String,
    size: Int,
    onSizeChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val range = TextSizes.Range
    val sliderState = rememberSliderState(
        value = size.toFloat(),
        steps = range.last - range.first - 1,
        trackRange = range.first.toFloat()..range.last.toFloat(),
    )

    Column(modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(text = size.toString(), style = MaterialTheme.typography.labelLarge)
        }
        Text(
            text = stringResource(Res.string.settings_text_size_sample),
            style = readingTextStyle(size),
        )
        Slider(
            state = sliderState,
            onValueChange = {
                sliderState.value = it
                onSizeChange(it.roundToInt())
            },
            modifier = Modifier.semantics { contentDescription = title },
        )
    }
}

@Composable
private fun SettingsLink(
    title: String,
    summary: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ListItem(
        onClick = onClick,
        modifier = modifier,
        supportingContent = { Text(summary) },
    ) {
        Text(title)
    }
}

@Composable
private fun SettingsInfo(title: String, summary: String, modifier: Modifier = Modifier) {
    ListItem(modifier = modifier, supportingContent = { Text(summary) }) {
        Text(title)
    }
}
