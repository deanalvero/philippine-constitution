package com.lowbottgames.ph.constitution

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.lowbottgames.ph.constitution.data.LocalStorageStore

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val container = AppContainer(keyValueStore = LocalStorageStore())

    ComposeViewport {
        App(container)
    }
}
