package com.lowbottgames.ph.constitution

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.lowbottgames.ph.constitution.data.JavaPreferencesStore
import com.lowbottgames.ph.constitution.platform.DesktopShareService

fun main() {
    val container = AppContainer(
        keyValueStore = JavaPreferencesStore(),
        shareService = DesktopShareService(),
        appInfo = AppInfo(versionName = System.getProperty("jpackage.app-version")),
    )

    application {
        Window(
            onCloseRequest = ::exitApplication,
            state = rememberWindowState(width = 1100.dp, height = 760.dp),
            title = "Philippine Constitution",
        ) {
            App(container)
        }
    }
}
