package com.lowbottgames.ph.constitution

import android.app.Application
import com.lowbottgames.ph.constitution.data.SharedPreferencesStore

class ConstitutionApplication : Application() {

    val container by lazy {
        AppContainer(
            keyValueStore = SharedPreferencesStore(this),
            appInfo = AppInfo(
                versionName = packageManager.getPackageInfo(packageName, 0).versionName,
                storeUrl = "https://play.google.com/store/apps/details?id=$packageName",
            ),
        )
    }
}
