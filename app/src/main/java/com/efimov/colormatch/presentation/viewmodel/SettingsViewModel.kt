package com.efimov.colormatch.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.efimov.colormatch.data.repository.SettingsRepository
import com.efimov.colormatch.domain.model.CanvasSettings
import com.efimov.colormatch.domain.model.CanvasSize
import com.efimov.colormatch.domain.model.MarkerStyle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    
    /**
     * Текущие настройки канваса
     */
    val canvasSettings = settingsRepository.canvasSettings
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            CanvasSettings()
        )
    
    /**
     * Установить размер канваса
     */
    fun setSize(size: CanvasSize) {
        viewModelScope.launch {
            settingsRepository.setSize(size)
        }
    }
    
    /**
     * Установить прозрачность
     */
    fun setOpacity(opacity: Float) {
        viewModelScope.launch {
            settingsRepository.setOpacity(opacity)
        }
    }
    
    /**
     * Установить пунктирный стиль границы
     */
    fun setDashed(isDashed: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDashed(isDashed)
        }
    }
    
    /**
     * Установить стиль маркера
     */
    fun setMarkerStyle(style: MarkerStyle) {
        viewModelScope.launch {
            settingsRepository.setMarkerStyle(style)
        }
    }
    
    /**
     * Сохранить все настройки
     */
    fun saveSettings(settings: CanvasSettings) {
        viewModelScope.launch {
            settingsRepository.saveCanvasSettings(settings)
        }
    }
}