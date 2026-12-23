package com.lowbottgames.ph.constitution.ui.settings

import androidx.lifecycle.ViewModel
import com.lowbottgames.ph.constitution.data.TextSizeRepository
import com.lowbottgames.ph.constitution.data.TextSizes
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(private val textSizeRepository: TextSizeRepository) : ViewModel() {

    val textSizes: StateFlow<TextSizes> = textSizeRepository.textSizes

    fun onArticleTextSizeChange(size: Int) = textSizeRepository.setArticleTextSize(size)

    fun onSectionTextSizeChange(size: Int) = textSizeRepository.setSectionTextSize(size)
}
