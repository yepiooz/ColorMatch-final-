package com.efimov.colormatch.presentation.viewmodel

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.efimov.colormatch.domain.model.HarmonyColors
import com.efimov.colormatch.domain.model.HistoryEntry
import com.efimov.colormatch.domain.model.ProcessedImageResult
import com.efimov.colormatch.domain.repository.CapturedImageRepository
import com.efimov.colormatch.domain.usercase.AddHistoryEntryUseCase
import com.efimov.colormatch.domain.usercase.ComputeHarmoniesUseCase
import com.efimov.colormatch.domain.usercase.ProcessImageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel для ResultScreen.
 * Отвечает за:
 * - Отображение результата обработки
 * - Вычисление гармоний
 * - Сохранение в историю
 */
@HiltViewModel
class ResultViewModel @Inject constructor(
    private val capturedImageRepository: CapturedImageRepository,
    private val processImageUseCase: ProcessImageUseCase,
    private val computeHarmoniesUseCase: ComputeHarmoniesUseCase,
    private val addHistoryEntryUseCase: AddHistoryEntryUseCase
) : ViewModel() {

    private val _result = MutableStateFlow<ProcessedImageResult?>(null)
    val result: StateFlow<ProcessedImageResult?> = _result

    private val _harmonies = MutableStateFlow<HarmonyColors?>(null)
    val harmonies: StateFlow<HarmonyColors?> = _harmonies

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error
    
    /**
     * Обработать захваченное изображение из репозитория
     * Или загрузить уже готовый результат (если перешли из History)
     */
    fun processCapturedImage() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                // Сначала проверяем, есть ли уже готовый результат (из History)
                val existingResult = capturedImageRepository.getAndClearResult()
                if (existingResult != null) {
                    _result.value = existingResult
                    _harmonies.value = computeHarmoniesUseCase(existingResult.averageColor)
                } else {
                    // Иначе обрабатываем bitmap из камеры
                    val (bitmap, scaleFactor) = capturedImageRepository.getAndClearBitmap()
                    if (bitmap != null) {
                        val processedResult = processImageUseCase(bitmap, scaleFactor)
                        _result.value = processedResult
                        _harmonies.value = computeHarmoniesUseCase(processedResult.averageColor)
                    } else {
                        _error.value = "Изображение не найдено"
                    }
                }
            } catch (e: Exception) {
                _error.value = "Ошибка обработки: ${e.localizedMessage ?: "неизвестная ошибка"}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Загрузить результат из HistoryEntry
     */
    fun loadFromHistory(entry: HistoryEntry) {
        val result = ProcessedImageResult(
            thumbnail = entry.bitmap,
            averageColor = entry.color,
            closestPaletteColor = com.efimov.colormatch.domain.utils.PaletteColor(entry.name, entry.color),
            rgbHex = entry.rgb,
            colorName = entry.name
        )
        _result.value = result
        _harmonies.value = computeHarmoniesUseCase(entry.color)
    }
    
    /**
     * Сохранить текущий результат в историю
     */
    fun saveToHistory() {
        val currentResult = _result.value ?: return
        viewModelScope.launch {
            val entry = HistoryEntry(
                bitmap = currentResult.thumbnail,
                color = currentResult.averageColor,
                name = currentResult.colorName,
                rgb = currentResult.rgbHex
            )
            addHistoryEntryUseCase(entry)
        }
    }
    
    /**
     * Очистить результат
     */
    fun clear() {
        _result.value = null
        _harmonies.value = null
        _error.value = null
    }
}