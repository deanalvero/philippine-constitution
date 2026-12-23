package com.lowbottgames.ph.constitution

import androidx.compose.ui.window.ComposeUIViewController
import com.lowbottgames.ph.constitution.data.UserDefaultsStore
import platform.Foundation.NSBundle

private val appContainer by lazy {
    AppContainer(
        keyValueStore = UserDefaultsStore(),
        appInfo = AppInfo(
            versionName = NSBundle.mainBundle
                .objectForInfoDictionaryKey("CFBundleShortVersionString") as? String,
        ),
    )
}

fun MainViewController() = ComposeUIViewController { App(appContainer) }
