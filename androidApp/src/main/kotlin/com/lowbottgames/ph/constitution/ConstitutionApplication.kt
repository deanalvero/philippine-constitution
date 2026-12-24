package com.lowbottgames.ph.constitution

import android.app.Application
import com.lowbottgames.ph.constitution.data.SharedPreferencesStore
import com.lowbottgames.ph.constitution.platform.AndroidShareService

class ConstitutionApplication : Application() {

    val container by lazy {
        AppContainer(
            keyValueStore = SharedPreferencesStore(this),
            shareService = AndroidShareService(this),
            appInfo = AppInfo(
                versionName = packageManager.getPackageInfo(packageName, 0).versionName,
                storeUrl = "https://play.google.com/store/apps/details?id=$packageName",
            ),
        )
    }
}
