package com.lowbottgames.ph.constitution.ui

import androidx.lifecycle.ViewModel
import com.lowbottgames.ph.constitution.data.ReadingPreferences
import com.lowbottgames.ph.constitution.data.ReadingPreferencesRepository
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.StateFlow

class MainViewModel(private val repository: ReadingPreferencesRepository) : ViewModel() {

    val preferences: StateFlow<ReadingPreferences> = repository.preferences

    private var pendingZoom = 1f

    fun onZoom(zoom: Float) {
        val range = ReadingPreferences.TextSizeRange
        val size = preferences.value.sectionTextSize
        val zoomedSize = (size * pendingZoom * zoom)
            .coerceIn(range.first.toFloat(), range.last.toFloat())
        val newSize = zoomedSize.roundToInt()
        pendingZoom = zoomedSize / newSize
        repository.update {
            it.copy(
                articleTextSize = it.articleTextSize + newSize - size,
                sectionTextSize = newSize,
            )
        }
    }
}
