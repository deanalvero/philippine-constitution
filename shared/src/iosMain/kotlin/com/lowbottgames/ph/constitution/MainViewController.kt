package com.lowbottgames.ph.constitution

import androidx.compose.ui.window.ComposeUIViewController
import com.lowbottgames.ph.constitution.data.UserDefaultsStore
import com.lowbottgames.ph.constitution.platform.IosShareService
import platform.Foundation.NSBundle

private val appContainer by lazy {
    AppContainer(
        keyValueStore = UserDefaultsStore(),
        shareService = IosShareService(),
        appInfo = AppInfo(
            versionName = NSBundle.mainBundle
                .objectForInfoDictionaryKey("CFBundleShortVersionString") as? String,
        ),
    )
}

fun MainViewController() = ComposeUIViewController { App(appContainer) }
