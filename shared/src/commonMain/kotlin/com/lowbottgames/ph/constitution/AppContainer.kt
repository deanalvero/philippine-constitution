package com.lowbottgames.ph.constitution

import com.lowbottgames.ph.constitution.data.ConstitutionRepository
import com.lowbottgames.ph.constitution.data.KeyValueStore
import com.lowbottgames.ph.constitution.data.TextSizeRepository

data class AppInfo(
    val versionName: String? = null,
    val storeUrl: String? = null,
)

class AppContainer(
    keyValueStore: KeyValueStore,
    val appInfo: AppInfo = AppInfo(),
) {
    val constitutionRepository = ConstitutionRepository()
    val textSizeRepository = TextSizeRepository(keyValueStore)
}
