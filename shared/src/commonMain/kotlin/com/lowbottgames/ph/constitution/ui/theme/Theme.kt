package com.lowbottgames.ph.constitution.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.lowbottgames.ph.constitution.data.ThemeMode
import com.lowbottgames.ph.constitution.platform.SystemBarsAppearance

private val LightColors = lightColorScheme(
    primary = Color(0xFF0061A4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD1E4FF),
    onPrimaryContainer = Color(0xFF001D36),
    secondary = Color(0xFF535F70),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD7E3F7),
    onSecondaryContainer = Color(0xFF101C2B),
    tertiary = Color(0xFF785900),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDF9E),
    onTertiaryContainer = Color(0xFF261A00),
    background = Color(0xFFF8F9FF),
    onBackground = Color(0xFF191C20),
    surface = Color(0xFFF8F9FF),
    onSurface = Color(0xFF191C20),
    surfaceVariant = Color(0xFFDFE2EB),
    onSurfaceVariant = Color(0xFF43474E),
    outline = Color(0xFF73777F),
    outlineVariant = Color(0xFFC3C7CF),
    inverseSurface = Color(0xFF2E3135),
    inverseOnSurface = Color(0xFFEFF0F7),
    inversePrimary = Color(0xFF9ECAFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F3FA),
    surfaceContainer = Color(0xFFECEDF4),
    surfaceContainerHigh = Color(0xFFE7E8EE),
    surfaceContainerHighest = Color(0xFFE1E2E8),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9ECAFF),
    onPrimary = Color(0xFF003258),
    primaryContainer = Color(0xFF00497D),
    onPrimaryContainer = Color(0xFFD1E4FF),
    secondary = Color(0xFFBBC7DB),
    onSecondary = Color(0xFF253140),
    secondaryContainer = Color(0xFF3B4858),
    onSecondaryContainer = Color(0xFFD7E3F7),
    tertiary = Color(0xFFFABD00),
    onTertiary = Color(0xFF3F2E00),
    tertiaryContainer = Color(0xFF5B4300),
    onTertiaryContainer = Color(0xFFFFDF9E),
    background = Color(0xFF111318),
    onBackground = Color(0xFFE1E2E8),
    surface = Color(0xFF111318),
    onSurface = Color(0xFFE1E2E8),
    surfaceVariant = Color(0xFF43474E),
    onSurfaceVariant = Color(0xFFC3C7CF),
    outline = Color(0xFF8D9199),
    outlineVariant = Color(0xFF43474E),
    inverseSurface = Color(0xFFE1E2E8),
    inverseOnSurface = Color(0xFF2E3135),
    inversePrimary = Color(0xFF0061A4),
    surfaceContainerLowest = Color(0xFF0B0E13),
    surfaceContainerLow = Color(0xFF191C20),
    surfaceContainer = Color(0xFF1D2024),
    surfaceContainerHigh = Color(0xFF272A2F),
    surfaceContainerHighest = Color(0xFF32353A),
)

private val SepiaColors = lightColorScheme(
    primary = Color(0xFF7A4A12),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF0D3A8),
    onPrimaryContainer = Color(0xFF2B1700),
    secondary = Color(0xFF6B5B45),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE6D5B4),
    onSecondaryContainer = Color(0xFF241A08),
    tertiary = Color(0xFF56642B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD5E2A0),
    onTertiaryContainer = Color(0xFF161F00),
    background = Color(0xFFF6ECD7),
    onBackground = Color(0xFF3B2D1C),
    surface = Color(0xFFF6ECD7),
    onSurface = Color(0xFF3B2D1C),
    surfaceVariant = Color(0xFFE8DABD),
    onSurfaceVariant = Color(0xFF5B4B36),
    outline = Color(0xFF877660),
    outlineVariant = Color(0xFFD3C2A3),
    inverseSurface = Color(0xFF3B2D1C),
    inverseOnSurface = Color(0xFFF6ECD7),
    inversePrimary = Color(0xFFEDBD7C),
    surfaceContainerLowest = Color(0xFFFBF3E2),
    surfaceContainerLow = Color(0xFFF1E5CC),
    surfaceContainer = Color(0xFFECDFC4),
    surfaceContainerHigh = Color(0xFFE6D8BB),
    surfaceContainerHighest = Color(0xFFE0D1B2),
)

private val BlackColors = DarkColors.copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0C0D0F),
    surfaceContainer = Color(0xFF121316),
    surfaceContainerHigh = Color(0xFF1B1D20),
    surfaceContainerHighest = Color(0xFF26282C),
)

@Composable
fun ConstitutionTheme(
    theme: ThemeMode = ThemeMode.System,
    content: @Composable () -> Unit,
) {
    val isDark = when (theme) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light, ThemeMode.Sepia -> false
        ThemeMode.Dark, ThemeMode.Black -> true
    }
    SystemBarsAppearance(isDark = isDark, followsSystem = theme == ThemeMode.System)

    MaterialTheme(
        colorScheme = when (theme) {
            ThemeMode.System -> if (isDark) DarkColors else LightColors
            ThemeMode.Light -> LightColors
            ThemeMode.Dark -> DarkColors
            ThemeMode.Sepia -> SepiaColors
            ThemeMode.Black -> BlackColors
        },
        content = content,
    )
}
