package com.lowbottgames.ph.constitution.ui.settings

import androidx.lifecycle.ViewModel
import com.lowbottgames.ph.constitution.data.LineSpacing
import com.lowbottgames.ph.constitution.data.ReadingFont
import com.lowbottgames.ph.constitution.data.ReadingPreferences
import com.lowbottgames.ph.constitution.data.ReadingPreferencesRepository
import com.lowbottgames.ph.constitution.data.ThemeMode
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(private val repository: ReadingPreferencesRepository) : ViewModel() {

    val preferences: StateFlow<ReadingPreferences> = repository.preferences

    fun onThemeChange(theme: ThemeMode) = repository.update { it.copy(theme = theme) }

    fun onFontChange(font: ReadingFont) = repository.update { it.copy(font = font) }

    fun onLineSpacingChange(lineSpacing: LineSpacing) =
        repository.update { it.copy(lineSpacing = lineSpacing) }

    fun onArticleTextSizeChange(size: Int) = repository.update { it.copy(articleTextSize = size) }

    fun onSectionTextSizeChange(size: Int) = repository.update { it.copy(sectionTextSize = size) }
}
