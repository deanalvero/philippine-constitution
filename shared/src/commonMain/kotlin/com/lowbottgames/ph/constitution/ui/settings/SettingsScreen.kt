package com.lowbottgames.ph.constitution.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lowbottgames.ph.constitution.AppInfo
import com.lowbottgames.ph.constitution.data.LineSpacing
import com.lowbottgames.ph.constitution.data.ReadingFont
import com.lowbottgames.ph.constitution.data.ReadingPreferences
import com.lowbottgames.ph.constitution.data.ReadingPreferencesRepository
import com.lowbottgames.ph.constitution.data.ThemeMode
import com.lowbottgames.ph.constitution.platform.hasSystemFonts
import com.lowbottgames.ph.constitution.ui.components.ReadingMaxWidth
import com.lowbottgames.ph.constitution.ui.theme.ConstitutionTheme
import com.lowbottgames.ph.constitution.ui.theme.readingTextStyle
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.destination_settings
import philippineconstitution.shared.generated.resources.settings_about
import philippineconstitution.shared.generated.resources.settings_article_text_size
import philippineconstitution.shared.generated.resources.settings_feedback
import philippineconstitution.shared.generated.resources.settings_font
import philippineconstitution.shared.generated.resources.settings_font_mono
import philippineconstitution.shared.generated.resources.settings_font_sans
import philippineconstitution.shared.generated.resources.settings_font_serif
import philippineconstitution.shared.generated.resources.settings_line_spacing
import philippineconstitution.shared.generated.resources.settings_line_spacing_compact
import philippineconstitution.shared.generated.resources.settings_line_spacing_normal
import philippineconstitution.shared.generated.resources.settings_line_spacing_relaxed
import philippineconstitution.shared.generated.resources.settings_link_error
import philippineconstitution.shared.generated.resources.settings_privacy
import philippineconstitution.shared.generated.resources.settings_privacy_summary
import philippineconstitution.shared.generated.resources.settings_rating
import philippineconstitution.shared.generated.resources.settings_rating_summary
import philippineconstitution.shared.generated.resources.settings_reading
import philippineconstitution.shared.generated.resources.settings_section_text_size
import philippineconstitution.shared.generated.resources.settings_support
import philippineconstitution.shared.generated.resources.settings_support_summary
import philippineconstitution.shared.generated.resources.settings_text_size_sample
import philippineconstitution.shared.generated.resources.settings_theme
import philippineconstitution.shared.generated.resources.settings_theme_black
import philippineconstitution.shared.generated.resources.settings_theme_dark
import philippineconstitution.shared.generated.resources.settings_theme_light
import philippineconstitution.shared.generated.resources.settings_theme_sepia
import philippineconstitution.shared.generated.resources.settings_theme_system
import philippineconstitution.shared.generated.resources.settings_version

private const val SUPPORT_URL =
    "https://deanalvero.github.io/philippine-constitution/support.html"
private const val PRIVACY_URL =
    "https://deanalvero.github.io/philippine-constitution/privacy.html"

@Composable
fun SettingsScreen(
    preferencesRepository: ReadingPreferencesRepository,
    appInfo: AppInfo,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel { SettingsViewModel(preferencesRepository) },
) {
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val linkError = stringResource(Res.string.settings_link_error)

    SettingsContent(
        preferences = preferences,
        appInfo = appInfo,
        snackbarHostState = snackbarHostState,
        onThemeChange = viewModel::onThemeChange,
        onFontChange = viewModel::onFontChange,
        onLineSpacingChange = viewModel::onLineSpacingChange,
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
    preferences: ReadingPreferences,
    appInfo: AppInfo,
    snackbarHostState: SnackbarHostState,
    onThemeChange: (ThemeMode) -> Unit,
    onFontChange: (ReadingFont) -> Unit,
    onLineSpacingChange: (LineSpacing) -> Unit,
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
                SettingsHeading(stringResource(Res.string.settings_reading))
                ChoiceSetting(
                    title = stringResource(Res.string.settings_theme),
                    options = ThemeMode.entries,
                    selected = preferences.theme,
                    label = { it.label },
                    onSelect = onThemeChange,
                )
                if (hasSystemFonts) {
                    ChoiceSetting(
                        title = stringResource(Res.string.settings_font),
                        options = ReadingFont.entries,
                        selected = preferences.font,
                        label = { it.label },
                        onSelect = onFontChange,
                    )
                }
                ChoiceSetting(
                    title = stringResource(Res.string.settings_line_spacing),
                    options = LineSpacing.entries,
                    selected = preferences.lineSpacing,
                    label = { it.label },
                    onSelect = onLineSpacingChange,
                )
                TextSizeSetting(
                    title = stringResource(Res.string.settings_article_text_size),
                    size = preferences.articleTextSize,
                    preferences = preferences,
                    onSizeChange = onArticleTextSizeChange,
                )
                TextSizeSetting(
                    title = stringResource(Res.string.settings_section_text_size),
                    size = preferences.sectionTextSize,
                    preferences = preferences,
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
                    title = stringResource(Res.string.settings_support),
                    summary = stringResource(Res.string.settings_support_summary),
                    onClick = { onLinkClick(SUPPORT_URL) },
                )

                SettingsHeading(stringResource(Res.string.settings_about))
                SettingsLink(
                    title = stringResource(Res.string.settings_privacy),
                    summary = stringResource(Res.string.settings_privacy_summary),
                    onClick = { onLinkClick(PRIVACY_URL) },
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
    ConstitutionTheme(ThemeMode.Sepia) {
        SettingsContent(
            preferences = ReadingPreferences(theme = ThemeMode.Sepia, font = ReadingFont.Serif),
            appInfo = AppInfo(versionName = "2.0", storeUrl = "https://play.google.com/store"),
            snackbarHostState = remember { SnackbarHostState() },
            onThemeChange = {},
            onFontChange = {},
            onLineSpacingChange = {},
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
private fun <T> ChoiceSetting(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> StringResource,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge)
        FlowRow(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEach { option ->
                FilterChip(
                    selected = option == selected,
                    onClick = { onSelect(option) },
                    label = { Text(stringResource(label(option))) },
                    modifier = Modifier.semantics { role = Role.RadioButton },
                )
            }
        }
    }
}

private val ThemeMode.label: StringResource
    get() = when (this) {
        ThemeMode.System -> Res.string.settings_theme_system
        ThemeMode.Light -> Res.string.settings_theme_light
        ThemeMode.Dark -> Res.string.settings_theme_dark
        ThemeMode.Sepia -> Res.string.settings_theme_sepia
        ThemeMode.Black -> Res.string.settings_theme_black
    }

private val ReadingFont.label: StringResource
    get() = when (this) {
        ReadingFont.Sans -> Res.string.settings_font_sans
        ReadingFont.Serif -> Res.string.settings_font_serif
        ReadingFont.Mono -> Res.string.settings_font_mono
    }

private val LineSpacing.label: StringResource
    get() = when (this) {
        LineSpacing.Compact -> Res.string.settings_line_spacing_compact
        LineSpacing.Normal -> Res.string.settings_line_spacing_normal
        LineSpacing.Relaxed -> Res.string.settings_line_spacing_relaxed
    }

@Composable
private fun TextSizeSetting(
    title: String,
    size: Int,
    preferences: ReadingPreferences,
    onSizeChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val range = ReadingPreferences.TextSizeRange
    val sliderState = rememberSliderState(
        value = size.toFloat(),
        steps = range.last - range.first - 1,
        trackRange = range.first.toFloat()..range.last.toFloat(),
    )

    LaunchedEffect(size) {
        if (sliderState.value.roundToInt() != size) sliderState.value = size.toFloat()
    }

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
            style = readingTextStyle(size, preferences),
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
