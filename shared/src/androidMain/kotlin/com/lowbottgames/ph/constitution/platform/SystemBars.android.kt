package com.lowbottgames.ph.constitution.platform

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect

private val lightScrim = Color.argb(0xE6, 0xFF, 0xFF, 0xFF)
private val darkScrim = Color.argb(0x80, 0x1B, 0x1B, 0x1B)

@Composable
actual fun SystemBarsAppearance(isDark: Boolean, followsSystem: Boolean) {
    val activity = LocalActivity.current as? ComponentActivity ?: return
    SideEffect {
        activity.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { isDark },
            navigationBarStyle = SystemBarStyle.auto(lightScrim, darkScrim) { isDark },
        )
    }
}
