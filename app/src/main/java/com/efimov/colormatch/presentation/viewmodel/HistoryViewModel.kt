package com.efimov.colormatch.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.efimov.colormatch.domain.model.HistoryEntry
import com.efimov.colormatch.domain.repository.CapturedImageRepository
import com.efimov.colormatch.domain.usercase.ClearHistoryUseCase
import com.efimov.colormatch.domain.usercase.DeleteHistoryEntryUseCase
import com.efimov.colormatch.domain.usercase.GetHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel для HistoryScreen.
 * Отвечает за:
 * - Список истории
 * - Удаление записей
 * - Очистку истории
 * - Передачу выбранной записи в ResultScreen
 */
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val getHistoryUseCase: GetHistoryUseCase,
    private val deleteHistoryEntryUseCase: DeleteHistoryEntryUseCase,
    private val clearHistoryUseCase: ClearHistoryUseCase,
    private val capturedImageRepository: CapturedImageRepository
) : ViewModel() {

    private val _history = MutableStateFlow<List<HistoryEntry>>(emptyList())
    val history: StateFlow<List<HistoryEntry>> = _history

    init {
        loadHistory()
    }

    fun loadHistory() {
        viewModelScope.launch {
            getHistoryUseCase().collectLatest { list ->
                _history.value = list
            }
        }
    }

    fun deleteEntry(entry: HistoryEntry) {
        viewModelScope.launch {
            deleteHistoryEntryUseCase(entry)
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            clearHistoryUseCase()
        }
    }
    
    /**
     * Подготовить запись для отображения в ResultScreen
     */
    fun prepareEntryForResult(entry: HistoryEntry) {
        // Сохраняем в репозиторий, ResultViewModel загрузит её
        capturedImageRepository.setResult(
            com.efimov.colormatch.domain.model.ProcessedImageResult(
                thumbnail = entry.bitmap,
                averageColor = entry.color,
                closestPaletteColor = com.efimov.colormatch.domain.utils.PaletteColor(entry.name, entry.color),
                rgbHex = entry.rgb,
                colorName = entry.name
            )
        )
    }
}