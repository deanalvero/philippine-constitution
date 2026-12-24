package com.lowbottgames.ph.constitution

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.lowbottgames.ph.constitution.data.LocalStorageStore
import com.lowbottgames.ph.constitution.platform.BrowserShareService

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val container = AppContainer(
        keyValueStore = LocalStorageStore(),
        shareService = BrowserShareService(),
    )

    ComposeViewport {
        App(container)
    }
}
