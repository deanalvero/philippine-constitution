package com.lowbottgames.ph.constitution

import com.lowbottgames.ph.constitution.data.ConstitutionRepository
import com.lowbottgames.ph.constitution.data.KeyValueStore
import com.lowbottgames.ph.constitution.data.QuizProgressRepository
import com.lowbottgames.ph.constitution.data.QuizRepository
import com.lowbottgames.ph.constitution.data.ReadingPreferencesRepository
import com.lowbottgames.ph.constitution.data.ReadingProgressRepository
import com.lowbottgames.ph.constitution.data.RecentSearchesRepository
import com.lowbottgames.ph.constitution.data.StudyRepository
import com.lowbottgames.ph.constitution.platform.ShareService

data class AppInfo(
    val versionName: String? = null,
    val storeUrl: String? = null,
)

class AppContainer(
    keyValueStore: KeyValueStore,
    val shareService: ShareService,
    val appInfo: AppInfo = AppInfo(),
) {
    val constitutionRepository = ConstitutionRepository()
    val quizRepository = QuizRepository()
    val quizProgressRepository = QuizProgressRepository(keyValueStore)
    val readingPreferencesRepository = ReadingPreferencesRepository(keyValueStore)
    val readingProgressRepository = ReadingProgressRepository(keyValueStore)
    val recentSearchesRepository = RecentSearchesRepository(keyValueStore)
    val studyRepository = StudyRepository(keyValueStore)
}
