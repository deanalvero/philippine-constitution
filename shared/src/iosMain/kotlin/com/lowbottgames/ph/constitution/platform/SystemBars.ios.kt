package com.lowbottgames.ph.constitution.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import platform.UIKit.UIUserInterfaceStyle

@Composable
actual fun SystemBarsAppearance(isDark: Boolean, followsSystem: Boolean) {
    val style = when {
        followsSystem -> UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified
        isDark -> UIUserInterfaceStyle.UIUserInterfaceStyleDark
        else -> UIUserInterfaceStyle.UIUserInterfaceStyleLight
    }
    LaunchedEffect(style) {
        appWindows.forEach { it.overrideUserInterfaceStyle = style }
    }
}
